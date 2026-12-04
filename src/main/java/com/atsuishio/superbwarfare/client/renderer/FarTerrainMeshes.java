package com.atsuishio.superbwarfare.client.renderer;

import com.atsuishio.superbwarfare.api.vehicle.render.FarTerrainVisibility;
import com.atsuishio.superbwarfare.client.FarTerrainClient;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.BufferBuilder.RenderedBuffer;
import com.mojang.blaze3d.vertex.VertexBuffer.Usage;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import it.unimi.dsi.fastutil.longs.Long2ObjectLinkedOpenHashMap;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.model.data.ModelData;
import org.joml.Matrix4f;
import org.slf4j.LoggerFactory;

public final class FarTerrainMeshes {
   private static final long MAX_BYTES = 201326592L;
   private static long bytes;
   private static final Map<Long, FarTerrainMeshes.ChunkMesh> meshes = new Long2ObjectLinkedOpenHashMap();
   private static final ArrayDeque<BufferBuilder> builderPool = new ArrayDeque<>();
   private static int allocatedBuilders;
   private static int pendingSections;
   private static int budgetBlocked;
   private static Set<FarTerrainVisibility.Section> required = Set.of();
   private static final List<RenderType> renderLayers = RenderType.chunkBufferLayers();
   private static final List<ArrayList<FarTerrainMeshes.DrawEntry>> drawLayers = renderLayers.stream().map(ignored -> new ArrayList<>()).toList();

   public static void refresh(long key, int sectionY) {
      FarTerrainMeshes.ChunkMesh mesh = meshes.get(key);
      if (mesh != null && mesh.sections.containsKey(sectionY)) {
         mesh.dirty.add(sectionY);
      }
   }

   private static boolean needsBuild(FarTerrainVisibility.Section section) {
      FarTerrainMeshes.ChunkMesh mesh = meshes.get(section.getChunk());
      return !ready(section) || mesh != null && mesh.dirty.contains(section.getY());
   }

   private static void replace(long key, FarTerrainMeshes.ChunkMesh mesh, int y, FarTerrainMeshes.SectionMesh replacement) {
      FarTerrainMeshes.SectionMesh previous = mesh.sections.put(y, replacement);
      bytes = bytes + replacement.bytes;
      if (previous != null) {
         previous.close();
         bytes = bytes - previous.bytes;
      }

      replacement.register(key);
      mesh.dirty.remove(y);
      mesh.retryAfter.remove(y);
   }

   public static void invalidate(long key) {
      FarTerrainMeshes.ChunkMesh old = meshes.remove(key);
      if (old != null) {
         for (FarTerrainMeshes.SectionMesh section : old.sections.values()) {
            section.close();
            bytes = bytes - section.bytes;
         }
      }
   }

   public static void clear() {
      for (long key : List.copyOf(meshes.keySet())) {
         invalidate(key);
      }

      bytes = 0L;
      required = Set.of();
      pendingSections = 0;
      budgetBlocked = 0;
   }

   public static boolean ready(long key) {
      FarTerrainClient.Terrain data = FarTerrainClient.terrain(key);
      return data != null && required.stream().filter(s -> s.getChunk() == key).allMatch(s -> ready(s));
   }

   public static boolean ready(FarTerrainVisibility.Section section) {
      FarTerrainClient.Terrain data = FarTerrainClient.terrain(section.getChunk());
      if (data == null) {
         return false;
      } else {
         int index = section.getY() - data.getChunk().getMinSection();
         if (index >= 0 && index < data.getChunk().getSectionsCount()) {
            if (data.getChunk().getSection(index).hasOnlyAir()) {
               return true;
            } else {
               FarTerrainMeshes.ChunkMesh mesh = meshes.get(section.getChunk());
               return mesh != null && mesh.sections.containsKey(section.getY());
            }
         } else {
            return false;
         }
      }
   }

   public static long allocatedBytes() {
      return bytes;
   }

   public static int pendingSections() {
      return pendingSections;
   }

   public static int budgetBlockedSections() {
      return budgetBlocked;
   }

   public static int failedSections() {
      return meshes.values().stream().mapToInt(m -> m.retryAfter.size()).sum();
   }

   public static void prepare() {
      prepare(required);
   }

   public static void prepare(Set<FarTerrainVisibility.Section> needed) {
      required = needed;
      budgetBlocked = 0;
      pendingSections = (int)needed.stream().filter(FarTerrainMeshes::needsBuild).count();
      long deadline = System.nanoTime() + 2000000L;
      int compiled = 0;

      for (FarTerrainVisibility.Section requested : needed) {
         if (needsBuild(requested)) {
            FarTerrainClient.Terrain data = FarTerrainClient.terrain(requested.getChunk());
            if (data != null) {
               LevelChunk chunk = data.getChunk();
               FarTerrainMeshes.ChunkMesh mesh = meshes.computeIfAbsent(chunk.getPos().toLong(), ignored -> new FarTerrainMeshes.ChunkMesh());
               int y = requested.getY();
               if (mesh.retryAfter.getOrDefault(y, 0L) <= System.nanoTime()) {
                  int index = y - chunk.getMinSection();
                  if (index >= 0 && index < chunk.getSectionsCount()) {
                     if (!chunk.getSection(index).hasOnlyAir()) {
                        if (compiled >= 1 || System.nanoTime() > deadline) {
                           return;
                        }

                        try {
                           FarTerrainMeshes.SectionMesh section = compile(chunk, index);
                           compiled++;
                           FarTerrainMeshes.SectionMesh previous = mesh.sections.get(y);
                           int additionalBytes = section.bytes - (previous == null ? 0 : previous.bytes);
                           if (bytes + additionalBytes > 201326592L) {
                              evictUnused(additionalBytes);
                           }

                           if (bytes + additionalBytes > 201326592L) {
                              section.close();
                              budgetBlocked++;
                           } else {
                              replace(requested.getChunk(), mesh, y, section);
                              pendingSections--;
                           }
                        } catch (RuntimeException var14) {
                           mesh.retryAfter.put(y, System.nanoTime() + 3000000000L);
                           LoggerFactory.getLogger(FarTerrainMeshes.class)
                              .warn("Far terrain section rebuild failed; retaining previous cover and retrying", var14);
                        }
                     } else {
                        replace(requested.getChunk(), mesh, y, new FarTerrainMeshes.SectionMesh(y << 4, Map.of(), 0));
                        pendingSections--;
                     }
                  }
               }
            }
         }
      }
   }

   private static void evictUnused(int incomingBytes) {
      for (Entry<Long, FarTerrainMeshes.ChunkMesh> chunk : meshes.entrySet()) {
         Iterator<Entry<Integer, FarTerrainMeshes.SectionMesh>> iterator = chunk.getValue().sections.entrySet().iterator();

         while (iterator.hasNext()) {
            Entry<Integer, FarTerrainMeshes.SectionMesh> entry = iterator.next();
            if (!required.contains(new FarTerrainVisibility.Section(chunk.getKey(), entry.getKey()))) {
               entry.getValue().close();
               bytes = bytes - entry.getValue().bytes;
               iterator.remove();
               if (bytes + incomingBytes <= 201326592L) {
                  return;
               }
            }
         }
      }
   }

   private static FarTerrainMeshes.SectionMesh compile(LevelChunk chunk, int sectionIndex) {
      int y0 = chunk.getSectionYFromSectionIndex(sectionIndex) << 4;
      int x0 = chunk.getPos().getMinBlockX();
      int z0 = chunk.getPos().getMinBlockZ();
      BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
      FarTerrainClient view = FarTerrainClient.INSTANCE;
      HashMap<RenderType, BufferBuilder> builders = new HashMap<>();
      HashMap<RenderType, VertexBuffer> buffers = new HashMap<>();
      PoseStack pose = new PoseStack();
      RandomSource random = RandomSource.create();
      MutableBlockPos pos = new MutableBlockPos();
      int size = 0;

      FarTerrainMeshes.SectionMesh var31;
      try {
         for (int y = 0; y < 16; y++) {
            for (int z = 0; z < 16; z++) {
               for (int x = 0; x < 16; x++) {
                  pos.set(x0 + x, y0 + y, z0 + z);
                  BlockState state = chunk.getBlockState(pos);
                  if (!state.isAir()) {
                     if (state.getRenderShape() == RenderShape.MODEL) {
                        BakedModel model = dispatcher.getBlockModel(state);
                        BlockEntity blockEntity = (BlockEntity)chunk.getBlockEntities().get(pos);
                        ModelData modelData = model.getModelData(view, pos, state, blockEntity == null ? ModelData.EMPTY : blockEntity.getModelData());

                        for (RenderType layer : model.getRenderTypes(state, random, modelData)) {
                           BufferBuilder builder = builder(builders, layer);
                           pose.pushPose();
                           pose.translate(x, y, z);
                           dispatcher.renderBatched(state, pos, view, pose, builder, true, random, modelData, layer);
                           pose.popPose();
                        }
                     }

                     FluidState fluid = state.getFluidState();
                     if (!fluid.isEmpty()) {
                        dispatcher.renderLiquid(pos, view, builder(builders, ItemBlockRenderTypes.getRenderLayer(fluid)), state, fluid);
                     }
                  }
               }
            }
         }

         for (Entry<RenderType, BufferBuilder> entry : builders.entrySet()) {
            RenderedBuffer rendered = entry.getValue().end();
            size += rendered.vertexBuffer().remaining() + rendered.indexBuffer().remaining();
            VertexBuffer buffer = new VertexBuffer(Usage.STATIC);
            buffers.put(entry.getKey(), buffer);
            buffer.bind();
            buffer.upload(rendered);
         }

         var31 = new FarTerrainMeshes.SectionMesh(y0, buffers, size);
      } catch (RuntimeException var28) {
         buffers.values().forEach(VertexBuffer::close);
         throw var28;
      } finally {
         VertexBuffer.unbind();
         Iterator var24 = builders.values().iterator();

         while (true) {
            if (!var24.hasNext()) {
               ;
            } else {
               BufferBuilder builder = (BufferBuilder)var24.next();
               if (builder.building()) {
                  builder.end().release();
               }

               builder.clear();
               builderPool.addLast(builder);
            }
         }
      }

      return var31;
   }

   private static BufferBuilder builder(Map<RenderType, BufferBuilder> builders, RenderType layer) {
      return builders.computeIfAbsent(layer, ignored -> {
         if (builderPool.isEmpty() && allocatedBuilders >= 16) {
            throw new IllegalStateException("Too many far terrain render layers");
         } else {
            BufferBuilder builder;
            if (builderPool.isEmpty()) {
               builder = new BufferBuilder(65536);
               allocatedBuilders++;
            } else {
               builder = builderPool.removeFirst();
            }

            builder.clear();
            builder.begin(Mode.QUADS, DefaultVertexFormat.BLOCK);
            return builder;
         }
      });
   }

   public static boolean draw(PoseStack pose, Matrix4f projection, Vec3 camera, Frustum frustum, float partialTick) {
      Matrix4f modelView = new Matrix4f();

      for (int layerIndex = 0; layerIndex < renderLayers.size(); layerIndex++) {
         ArrayList<FarTerrainMeshes.DrawEntry> draws = drawLayers.get(layerIndex);
         if (!draws.isEmpty()) {
            RenderType layer = renderLayers.get(layerIndex);
            layer.setupRenderState();

            try {
               ShaderInstance shader = RenderSystem.getShader();
               if (shader == null) {
                  return false;
               }

               if (shader.CHUNK_OFFSET != null) {
                  shader.CHUNK_OFFSET.set(0.0F, 0.0F, 0.0F);
               }

               for (int index = 0; index < draws.size(); index++) {
                  FarTerrainMeshes.DrawEntry draw = draws.get(index);
                  if (required.contains(draw.section) && frustum.isVisible(draw.bounds)) {
                     modelView.set(pose.last().pose())
                        .translate((float)(draw.bounds.minX - camera.x), (float)(draw.bounds.minY - camera.y), (float)(draw.bounds.minZ - camera.z));
                     draw.buffer.bind();
                     draw.buffer.drawWithShader(modelView, projection, shader);
                  }
               }
            } finally {
               VertexBuffer.unbind();
               layer.clearRenderState();
            }
         }
      }

      Minecraft mc = Minecraft.getInstance();
      BlockEntityRenderDispatcher dispatcher = mc.getBlockEntityRenderDispatcher();
      BufferSource source = mc.renderBuffers().bufferSource();

      for (FarTerrainClient.Terrain data : FarTerrainClient.chunks()) {
         for (BlockEntity entity : data.getChunk().getBlockEntities().values()) {
            BlockPos pos = entity.getBlockPos();
            if (frustum.isVisible(new AABB(pos).inflate(1.0)) && (mc.level == null || !mc.level.hasChunkAt(pos))) {
               pose.pushPose();

               boolean var15;
               try {
                  pose.translate(pos.getX() - camera.x, pos.getY() - camera.y, pos.getZ() - camera.z);
                  BlockEntityRenderer<BlockEntity> renderer = dispatcher.getRenderer(entity);
                  if (renderer != null) {
                     renderer.render(entity, partialTick, pose, source, LevelRenderer.getLightColor(FarTerrainClient.INSTANCE, pos), OverlayTexture.NO_OVERLAY);
                  }
                  continue;
               } catch (RuntimeException var23) {
                  LoggerFactory.getLogger(FarTerrainMeshes.class).warn("Far terrain block entity failed; hiding vehicles", var23);
                  var15 = false;
               } finally {
                  pose.popPose();
               }

               return var15;
            }
         }
      }

      source.endBatch();
      return true;
   }

   private static final class ChunkMesh {
      final Map<Integer, FarTerrainMeshes.SectionMesh> sections = new LinkedHashMap<>();
      final Map<Integer, Long> retryAfter = new HashMap<>();
      final Set<Integer> dirty = new HashSet<>();
   }

   private record DrawEntry(int layer, VertexBuffer buffer, AABB bounds, FarTerrainVisibility.Section section) {
   }

   private static final class SectionMesh implements AutoCloseable {
      final int y;
      final Map<RenderType, VertexBuffer> layers;
      final int bytes;
      final List<FarTerrainMeshes.DrawEntry> draws = new ArrayList<>();

      SectionMesh(int y, Map<RenderType, VertexBuffer> layers, int bytes) {
         this.y = y;
         this.layers = layers;
         this.bytes = bytes;
      }

      void register(long key) {
         int x = ChunkPos.getX(key) << 4;
         int z = ChunkPos.getZ(key) << 4;
         AABB bounds = new AABB(x, this.y, z, x + 16, this.y + 16, z + 16);
         FarTerrainVisibility.Section section = new FarTerrainVisibility.Section(key, this.y >> 4);

         for (Entry<RenderType, VertexBuffer> entry : this.layers.entrySet()) {
            int layer = FarTerrainMeshes.renderLayers.indexOf(entry.getKey());
            if (layer >= 0) {
               FarTerrainMeshes.DrawEntry draw = new FarTerrainMeshes.DrawEntry(layer, entry.getValue(), bounds, section);
               this.draws.add(draw);
               FarTerrainMeshes.drawLayers.get(layer).add(draw);
            }
         }
      }

      @Override
      public void close() {
         for (FarTerrainMeshes.DrawEntry draw : this.draws) {
            FarTerrainMeshes.drawLayers.get(draw.layer).remove(draw);
         }

         this.draws.clear();
         this.layers.values().forEach(VertexBuffer::close);
      }
   }
}
