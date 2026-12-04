package com.atsuishio.superbwarfare.client.flightdisplay

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.resource.vehicle.DefaultVehicleResource
import com.atsuishio.superbwarfare.resource.vehicle.VehicleResource
import com.atsuishio.superbwarfare.resource.vehicle.DefaultVehicleResource.CanopyGlassResource
import com.mojang.blaze3d.systems.RenderSystem
import com.mojang.blaze3d.vertex.BufferBuilder
import com.mojang.blaze3d.vertex.BufferUploader
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.blaze3d.vertex.Tesselator
import com.mojang.blaze3d.vertex.PoseStack.Pose
import com.mojang.blaze3d.vertex.VertexFormat.Mode
import java.util.ArrayList
import java.util.Arrays
import java.util.HashMap
import java.util.HashSet
import kotlin.internal.ProgressionUtilKt
import kotlin.jvm.functions.Function1
import kotlin.jvm.internal.Intrinsics
import net.minecraft.client.Minecraft
import net.minecraft.client.multiplayer.ClientLevel
import net.minecraft.client.renderer.GameRenderer
import net.minecraft.client.renderer.LightTexture
import net.minecraft.client.renderer.MultiBufferSource
import net.minecraft.client.renderer.ShaderInstance
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.RenderLevelStageEvent
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import org.joml.Matrix3f
import org.joml.Matrix4f
import org.joml.Vector3f
import org.joml.Vector3fc
import org.joml.Vector4f

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object CanopyGlass {
   private const val BASE_ALPHA: Float = 0.015F
   private const val EDGE_ALPHA: Float = 0.07F
   private const val MAX_ALPHA: Float = 0.1F
   private const val TINT_R: Int = 205
   private const val TINT_G: Int = 228
   private const val TINT_B: Int = 240
   private const val VERTEX_FLOATS: Int = 7
   private const val MAX_VERTICES: Int = 300000

   private final val cache: IdentityFitCache<CanopyGlassResource, com.atsuishio.superbwarfare.client.flightdisplay.CanopyGlass.Mesh> =
      IdentityFitCache(
         (
            Function1<DefaultVehicleResource.CanopyGlassResource, CanopyGlass.Mesh>(INSTANCE) {
               {
                  super(
                     1,
                     receiver,
                     CanopyGlass::class.java,
                     "buildMesh",
                     "buildMesh(Lcom/atsuishio/superbwarfare/resource/vehicle/DefaultVehicleResource$CanopyGlassResource;)Lcom/atsuishio/superbwarfare/client/flightdisplay/CanopyGlass$Mesh;",
                     0
                  )
               }

               public final CanopyGlass.Mesh invoke(DefaultVehicleResource.CanopyGlassResource p0) {
                  return CanopyGlass.access$buildMesh(this.receiver as CanopyGlass, p0)
               }
            }
         ) as Function1
      )

   private final var collecting: Boolean
   private final var batch: FloatArray = new float[28672]
   private final var vertexCount: Int

   internal fun resetResources() {
      cache.clear()
      collecting = false
      vertexCount = 0
   }

   internal fun tintOf(resource: CanopyGlassResource): IntArray {
      if (resource.tint != null && resource.tint.length == 3) {
         var var10000: Boolean
         run label33@{
            val t: IntArray
            for (int element$iv : t) {
               if (0 > `element$iv` || `element$iv` >= 256) {
                  var10000 = false
                  return@label33
               }
            }

            var10000 = true
         }

         if (var10000) {
            return resource.tint
         }
      }

      return new int[]{205, 228, 240}
   }

   private fun mesh(resource: CanopyGlassResource): com.atsuishio.superbwarfare.client.flightdisplay.CanopyGlass.Mesh? {
      return cache.get(resource)
   }

   private fun buildMesh(resource: CanopyGlassResource): com.atsuishio.superbwarfare.client.flightdisplay.CanopyGlass.Mesh? {
      if (!(resource.frame == "VEHICLE_LOCAL_BLOCKS")) {
         return null
      } else {
         var var10000: DoubleArray
         switch (resource.schema) {
            case 1:
               if (resource.triangles != null) {
                  val var6: DoubleArray = resource.triangles
                  var10000 = if (resource.triangles.length >= 9 && resource.triangles.length % 9 == 0) resource.triangles else null
               } else {
                  var10000 = null
               }
               break
            case 2:
               var10000 = this.dome(resource)
               break
            default:
               var10000 = null
         }

         if (var10000 == null) {
            return null
         } else {
            val local: DoubleArray = var10000
            val p: DoubleArray = var10000
            var var5: Int = 0
            val var17: Int = var10000.length

            while (true) {
               if (var5 >= var17) {
                  var19 = true
                  break
               }

               if (java.lang.Double.isInfinite(p[var5]) || java.lang.Double.isNaN(p[var5])) {
                  var19 = false
                  break
               }

               var5++
            }

            if (!var19) {
               return null
            } else {
               var var14: Int = 0
               var5 = var10000.length

               for (var18 = new float[var10000.length]; var14 < var5; var14++) {
                  var18[var14] = (float)(if (var14 % 3 == 1) local[var14] else -local[var14])
               }

               val var15: FloatArray = this.uniqueTriangles$superbwarfare(var18)
               return CanopyGlass.Mesh(var15, this.smoothNormals$superbwarfare(var15))
            }
         }
      }
   }

   private fun dome(r: CanopyGlassResource): DoubleArray? {
      if (r.apex != null) {
         val out: DoubleArray = r.apex
         val var10000: DoubleArray = if (r.apex.length == 3) r.apex else null
         if ((if (r.apex.length == 3) r.apex else null) != null) {
            val apex: DoubleArray = var10000
            if (r.spokes == null) {
               return null
            }

            val spokes: Array<DoubleArray> = r.spokes
            val n: Int = r.rings
            if (r.rings >= 1 && (r.spokes as Array<Any>).length >= 3) {
               run label59@{
                  for (Object element$iv : out) {
                     if ((k as DoubleArray).length != n * 3) {
                        var20 = true
                        return@label59
                     }
                  }

                  var20 = false
               }

               if (!var20) {
                  val var13: ArrayList = ArrayList((r.spokes as Array<Any>).length * (6 * n - 3) * 3)
                  var var14: Int = 0

                  for (int var16 = ((Object[])spokes).length; i < var16; i++) {
                     val var17: Int = (var14 + 1) % (spokes as Array<Any>).length
                     dome$add(var13, apex, spokes, var14, -1)
                     dome$add(var13, apex, spokes, var14, 0)
                     dome$add(var13, apex, spokes, var17, 0)
                     var var18: Int = 0

                     for (int var19 = n - 1; k < var19; k++) {
                        dome$add(var13, apex, spokes, var14, var18)
                        dome$add(var13, apex, spokes, var17, var18)
                        dome$add(var13, apex, spokes, var17, var18 + 1)
                        dome$add(var13, apex, spokes, var14, var18)
                        dome$add(var13, apex, spokes, var17, var18 + 1)
                        dome$add(var13, apex, spokes, var14, var18 + 1)
                     }
                  }

                  return CollectionsKt.toDoubleArray(var13)
               }
            }

            return null
         }
      }

      return null
   }

   private fun triangleKey(p: FloatArray, offset: Int): List<Int> {
      val `$this$map$iv`: java.lang.Iterable = (IntRange(0, 2)) as java.lang.Iterable
      val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$iv`, 10))
      val var8: java.util.Iterator = `$this$map$iv`.iterator()

      while (var8.hasNext()) {
         val corner: Int = (var8 as IntIterator).nextInt()
         val `$this$map$ivx`: java.lang.Iterable = (IntRange(0, 2)) as java.lang.Iterable
         val `destination$iv$ivx`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$ivx`, 10))
         val var17: java.util.Iterator = `$this$map$ivx`.iterator()

         while (var17.hasNext()) {
            val value: Float = p[offset + corner * 3 + (var17 as IntIterator).nextInt()]
            `destination$iv$ivx`.add(if (value == 0.0F) 0 else java.lang.Float.floatToRawIntBits(value))
         }

         `destination$iv$iv`.add(`destination$iv$ivx` as java.util.List)
      }

      return CollectionsKt.flatten(CollectionsKt.sortedWith(`destination$iv$iv` as java.util.List, CanopyGlass::triangleKey$lambda$6))
   }

   internal fun uniqueTriangles(p: FloatArray): FloatArray {
      if (p.length % 9 != 0) {
         throw IllegalArgumentException("Failed requirement.".toString())
      } else {
         val seen: HashSet = HashSet()
         val out: FloatArray = new float[p.length]
         var size: Int = 0
         val var5: Int = p.length + -1
         var offset: Int = 0
         val var7: Int = ProgressionUtilKt.getProgressionLastElement(0, var5, 9)
         if (0 <= var7) {
            while (true) {
               if (seen.add(this.triangleKey(p, offset))) {
                  ArraysKt.copyInto(p, out, size, offset, offset + 9)
                  size += 9
               }

               if (offset == var7) {
                  break
               }

               offset += 9
            }
         }

         val var10000: FloatArray = Arrays.copyOf(out, size)
         return var10000
      }
   }

   internal fun smoothNormals(p: FloatArray): FloatArray {
      val sums: HashMap = HashMap()
      val admittedFaces: HashSet = HashSet()
      val faces: Int = p.length / 9

      for (int t = 0; t < faces; t++) {
         val v: Int = out * 9
         if (admittedFaces.add(this.triangleKey(p, out * 9))) {
            val n: Vector3f = Vector3f(p[v + 3] - p[v], p[v + 4] - p[v + 1], p[v + 5] - p[v + 2])
               .cross((Vector3f(p[v + 6] - p[v], p[v + 7] - p[v + 1], p[v + 8] - p[v + 2])) as Vector3fc)

            for (int c = 0; c < 3; c++) {
               val `$this$getOrPut$iv`: java.util.Map = sums
               val `key$iv`: Any = smoothNormals$key(p, v + c * 3)
               val `value$iv`: Any = `$this$getOrPut$iv`.get(`key$iv`)
               val var10000: Any
               if (`value$iv` == null) {
                  val var20: Any = Vector3f()
                  `$this$getOrPut$iv`.put(`key$iv`, var20)
                  var10000 = var20
               } else {
                  var10000 = `value$iv`
               }

               (var10000 as Vector3f).add(n as Vector3fc)
            }
         }
      }

      val var16: FloatArray = new float[p.length]
      var var17: Int = 0

      for (int var18 = p.length / 3; v < var18; v++) {
         val var21: Vector3f = new Vector3f
         var var10002: Vector3f = sums.get(smoothNormals$key(p, var17 * 3)) as Vector3f
         if (var10002 == null) {
            var10002 = Vector3f(0.0F, 1.0F, 0.0F)
         }

         var21./* $VF: Unable to resugar constructor */<init>(var10002 as Vector3fc)
         if (var21.lengthSquared() > 1.0E-12F) {
            var21.normalize()
         } else {
            var21.set(0.0F, 1.0F, 0.0F)
         }

         var16[var17 * 3] = var21.x
         var16[var17 * 3 + 1] = var21.y
         var16[var17 * 3 + 2] = var21.z
      }

      return var16
   }

   public fun render(vehicle: VehicleEntity, poseStack: PoseStack, buffers: MultiBufferSource, packedLight: Int) {
      if (collecting) {
         val var10000: DefaultVehicleResource.CanopyGlassResource = VehicleResource.getDefault(vehicle).getCanopyGlass()
         if (var10000 != null) {
            val var26: CanopyGlass.Mesh = this.mesh(var10000)
            if (var26 != null) {
               val corners: Int = var26.getPoints().length / 3
               if (vertexCount + corners <= 300000) {
                  this.ensure(vertexCount + corners)
                  val pose: Pose = poseStack.last()
                  val matrix: Matrix4f = pose.pose()
                  val normalMatrix: Matrix3f = pose.normal()
                  val light: Float = this.brightness(packedLight)
                  val tint: IntArray = this.tintOf$superbwarfare(var10000)
                  val r: Float = tint[0] / 255.0F * light
                  val g: Float = tint[1] / 255.0F * light
                  val b: Float = tint[2] / 255.0F * light
                  val p: FloatArray = var26.getPoints()
                  val nm: FloatArray = var26.getNormals()
                  val pos: Vector4f = Vector4f()
                  val nrm: Vector3f = Vector3f()
                  var o: Int = vertexCount * 7

                  for (int v = 0; v < corners; v++) {
                     pos.set(p[v * 3], p[v * 3 + 1], p[v * 3 + 2], 1.0F)
                     matrix.transform(pos)
                     normalMatrix.transform(nrm.set(nm[v * 3], nm[v * 3 + 1], nm[v * 3 + 2]))
                     val alpha: Float = RangesKt.coerceIn(
                        0.015F
                           + 0.07F
                              * Math.pow.toFloat()(
                                 (double)(
                                    1.0F
                                       - Math.abs(
                                          (pos.x * nrm.x + pos.y * nrm.y + pos.z * nrm.z)
                                             / (
                                                RangesKt.coerceAtLeast(Math.sqrt.toFloat()((pos.x * pos.x + pos.y * pos.y + pos.z * pos.z).toDouble()), 1.0E-4F)
                                                   * RangesKt.coerceAtLeast(nrm.length(), 1.0E-4F)
                                             )
                                       )
                                 ),
                                 3.toDouble()
                              ),
                        0.0F,
                        0.1F
                     )
                     batch[o] = pos.x
                     batch[o + 1] = pos.y
                     batch[o + 2] = pos.z
                     batch[o + 3] = r
                     batch[o + 4] = g
                     batch[o + 5] = b
                     batch[o + 6] = alpha
                     o += 7
                  }

                  vertexCount += corners
               }
            }
         }
      }
   }

   private fun brightness(packedLight: Int): Float {
      val level: ClientLevel = Minecraft.getInstance().level
      return 0.3F
         + 0.7F
            * RangesKt.coerceIn(
               Math.max(
                     LightTexture.sky(packedLight).toFloat() * (if (level == null) 1.0F else 1.0F - level.getSkyDarken().toFloat() / 11.0F),
                     LightTexture.block(packedLight).toFloat()
                  )
                  / 15.0F,
               0.0F,
               1.0F
            )
   }

   private fun ensure(vertices: Int) {
      if (vertices * 7 > batch.length) {
         val var10000: FloatArray = Arrays.copyOf(batch, Math.max(vertices * 7, batch.length * 2))
         batch = var10000
      }
   }

   @SubscribeEvent
   public fun onStage(event: RenderLevelStageEvent) {
      val var2: Stage = event.getStage()
      if (var2 == Stage.AFTER_SKY) {
         collecting = true
         vertexCount = 0
      } else if (var2 == Stage.AFTER_PARTICLES) {
         collecting = false
         if (vertexCount > 0) {
            this.draw()
         }

         vertexCount = 0
      }
   }

   private fun draw() {
      val modelView: PoseStack = RenderSystem.getModelViewStack()
      modelView.pushPose()
      modelView.setIdentity()
      RenderSystem.applyModelViewMatrix()
      RenderSystem.setShader(CanopyGlass::draw$lambda$8)
      RenderSystem.enableBlend()
      RenderSystem.defaultBlendFunc()
      RenderSystem.enableDepthTest()
      RenderSystem.depthMask(false)
      RenderSystem.disableCull()
      val builder: BufferBuilder = Tesselator.getInstance().getBuilder()
      builder.begin(Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR)
      val q: FloatArray = batch
      var v: Int = 0

      for (int var5 = vertexCount; v < var5; v++) {
         builder.vertex(q.toDouble()[v * 7], q.toDouble()[v * 7 + 1], q.toDouble()[v * 7 + 2]).color(q[v * 7 + 3], q[v * 7 + 4], q[v * 7 + 5], q[v * 7 + 6]).endVertex()
      }

      BufferUploader.drawWithShader(builder.end())
      RenderSystem.enableCull()
      RenderSystem.depthMask(true)
      RenderSystem.disableBlend()
      modelView.popPose()
      RenderSystem.applyModelViewMatrix()
   }

   @JvmStatic
   fun `dome$add`(out: ArrayList<java.lang.Double>, apex: DoubleArray, spokes: Array<DoubleArray>, s: Int, k: Int) {
      if (k < 0) {
         out.add(apex[0])
         out.add(apex[1])
         out.add(apex[2])
      } else {
         val a: DoubleArray = spokes[s]
         out.add(spokes[s][k * 3])
         out.add(a[k * 3 + 1])
         out.add(a[k * 3 + 2])
      }
   }

   @JvmStatic
   fun `triangleKey$lambda$6`(a: java.util.List, b: java.util.List): Int {
      var result: Int = 0

      for (int axis = 0; axis < 3; axis++) {
         result = Intrinsics.compare((a.get(axis) as java.lang.Number).toInt(), (b.get(axis) as java.lang.Number).toInt())
         if (result != 0) {
            break
         }
      }

      return result
   }

   @JvmStatic
   fun `smoothNormals$key`(`$p`: FloatArray, i: Int): Long {
      return Math.round((double)`$p`[i] * 2048.0) and 2097151L or (Math.round((double)`$p`[i + 1] * 2048.0) and 2097151L) shl 21 or (
         Math.round((double)`$p`[i + 2] * 2048.0) and 2097151L
      ) shl 42
   }

   @JvmStatic
   fun `draw$lambda$8`(): ShaderInstance {
      return GameRenderer.getPositionColorShader()
   }

   private class Mesh(points: FloatArray, normals: FloatArray) {
      public final val points: FloatArray
      public final val normals: FloatArray

      init {
         this.points = points
         this.normals = normals
      }
   }
}
