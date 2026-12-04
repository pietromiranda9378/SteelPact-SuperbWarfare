package com.atsuishio.superbwarfare.client.particle;

import com.atsuishio.superbwarfare.init.ModParticleTypes;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.kinds.Applicative;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder.Instance;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.IdMap;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleOptions.Deserializer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

public final class ImpactDebrisOption implements ParticleOptions {
   @NotNull
   public static final ImpactDebrisOption.Companion Companion = new ImpactDebrisOption.Companion(null);
   @NotNull
   private final BlockState state;
   private final float nx;
   private final float ny;
   private final float nz;
   private final float speed;
   @NotNull
   private static final Codec<ImpactDebrisOption> CODEC;
   @NotNull
   private static final Deserializer<ImpactDebrisOption> DESERIALIZER = new Deserializer<ImpactDebrisOption>() {
      public ImpactDebrisOption fromCommand(ParticleType<ImpactDebrisOption> type, StringReader reader) throws CommandSyntaxException {
         Intrinsics.checkNotNullParameter(type, "type");
         Intrinsics.checkNotNullParameter(reader, "reader");
         reader.expect(' ');
         BlockState state = BlockStateParser.parseForBlock((HolderLookup)BuiltInRegistries.BLOCK.asLookup(), reader, false).blockState();
         reader.expect(' ');
         float nx = reader.readFloat();
         reader.expect(' ');
         float ny = reader.readFloat();
         reader.expect(' ');
         float nz = reader.readFloat();
         reader.expect(' ');
         Intrinsics.checkNotNull(state);
         return new ImpactDebrisOption(state, nx, ny, nz, reader.readFloat());
      }

      public ImpactDebrisOption fromNetwork(ParticleType<ImpactDebrisOption> type, FriendlyByteBuf buffer) {
         Intrinsics.checkNotNullParameter(type, "type");
         Intrinsics.checkNotNullParameter(buffer, "buffer");
         ImpactDebrisOption var10000 = new ImpactDebrisOption;
         BlockState var10002 = (BlockState)buffer.readById((IdMap)Block.BLOCK_STATE_REGISTRY);
         if (var10002 == null) {
            var10002 = Blocks.AIR.defaultBlockState();
         }

         BlockState var3 = var10002;
         Intrinsics.checkNotNull(var3);
         var10000./* $VF: Unable to resugar constructor */<init>(var3, buffer.readFloat(), buffer.readFloat(), buffer.readFloat(), buffer.readFloat());
         return var10000;
      }

      // $VF: synthetic method
      // $VF: bridge method
      public ParticleOptions fromCommand(ParticleType p0, StringReader p1) {
         return this.fromCommand(p0, p1);
      }

      // $VF: synthetic method
      // $VF: bridge method
      public ParticleOptions fromNetwork(ParticleType p0, FriendlyByteBuf p1) {
         return this.fromNetwork(p0, p1);
      }
   };

   public ImpactDebrisOption(@NotNull BlockState state, float nx, float ny, float nz, float speed) {
      Intrinsics.checkNotNullParameter(state, "state");
      super();
      this.state = state;
      this.nx = nx;
      this.ny = ny;
      this.nz = nz;
      this.speed = speed;
   }

   @NotNull
   public final BlockState getState() {
      return this.state;
   }

   public final float getNx() {
      return this.nx;
   }

   public final float getNy() {
      return this.ny;
   }

   public final float getNz() {
      return this.nz;
   }

   public final float getSpeed() {
      return this.speed;
   }

   public ImpactDebrisOption(@NotNull BlockState state, @NotNull Vec3 normal, double speed) {
      Intrinsics.checkNotNullParameter(state, "state");
      Intrinsics.checkNotNullParameter(normal, "normal");
      this(state, (float)normal.x, (float)normal.y, (float)normal.z, (float)speed);
   }

   @NotNull
   public ParticleType<?> getType() {
      Object var10000 = ModParticleTypes.IMPACT_DEBRIS.get();
      Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
      return (ParticleType<?>)var10000;
   }

   public void writeToNetwork(@NotNull FriendlyByteBuf buffer) {
      Intrinsics.checkNotNullParameter(buffer, "buffer");
      buffer.writeId((IdMap)Block.BLOCK_STATE_REGISTRY, this.state);
      buffer.writeFloat(this.nx);
      buffer.writeFloat(this.ny);
      buffer.writeFloat(this.nz);
      buffer.writeFloat(this.speed);
   }

   @NotNull
   public String writeToString() {
      return ForgeRegistries.PARTICLE_TYPES.getKey(this.getType())
         + " "
         + BlockStateParser.serialize(this.state)
         + " "
         + this.nx
         + " "
         + this.ny
         + " "
         + this.nz
         + " "
         + this.speed;
   }

   private static final BlockState CODEC$lambda$5$lambda$0(ImpactDebrisOption it) {
      return it.state;
   }

   private static final Float CODEC$lambda$5$lambda$1(ImpactDebrisOption it) {
      return it.nx;
   }

   private static final Float CODEC$lambda$5$lambda$2(ImpactDebrisOption it) {
      return it.ny;
   }

   private static final Float CODEC$lambda$5$lambda$3(ImpactDebrisOption it) {
      return it.nz;
   }

   private static final Float CODEC$lambda$5$lambda$4(ImpactDebrisOption it) {
      return it.speed;
   }

   private static final App CODEC$lambda$5(Instance builder) {
      return builder.group(
            (App)BlockState.CODEC.fieldOf("state").forGetter(ImpactDebrisOption::CODEC$lambda$5$lambda$0),
            (App)Codec.FLOAT.fieldOf("nx").forGetter(ImpactDebrisOption::CODEC$lambda$5$lambda$1),
            (App)Codec.FLOAT.fieldOf("ny").forGetter(ImpactDebrisOption::CODEC$lambda$5$lambda$2),
            (App)Codec.FLOAT.fieldOf("nz").forGetter(ImpactDebrisOption::CODEC$lambda$5$lambda$3),
            (App)Codec.FLOAT.fieldOf("speed").forGetter(ImpactDebrisOption::CODEC$lambda$5$lambda$4)
         )
         .apply((Applicative)builder, ImpactDebrisOption::new);
   }

   static {
      Codec var10000 = RecordCodecBuilder.create(ImpactDebrisOption::CODEC$lambda$5);
      Intrinsics.checkNotNullExpressionValue(var10000, "create(...)");
      CODEC = var10000;
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final Codec<ImpactDebrisOption> getCODEC() {
         return ImpactDebrisOption.CODEC;
      }

      @NotNull
      public final Deserializer<ImpactDebrisOption> getDESERIALIZER() {
         return ImpactDebrisOption.DESERIALIZER;
      }

      /** @deprecated */
      // $VF: synthetic method
      public static void getDESERIALIZER$annotations() {
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
