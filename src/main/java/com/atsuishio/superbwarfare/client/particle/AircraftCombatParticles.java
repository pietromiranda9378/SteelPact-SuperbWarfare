package com.atsuishio.superbwarfare.client.particle;

import com.atsuishio.superbwarfare.client.FarEffectsClient;
import com.atsuishio.superbwarfare.init.ModParticleTypes;
import com.atsuishio.superbwarfare.network.message.receive.ExplosionBurstMessage;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import kotlin.jvm.internal.Intrinsics;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftCombatParticles {
   @NotNull
   public static final AircraftCombatParticles INSTANCE = new AircraftCombatParticles();
   @NotNull
   private static final HashMap<Class<?>, Method> diameterMethods = new HashMap<>();
   @NotNull
   private static final Random random = new Random();

   private AircraftCombatParticles() {
   }

   private final SimpleParticleType packParticle(String name) {
      Object var2 = ForgeRegistries.PARTICLE_TYPES.getValue(new ResourceLocation("berts_vehicle_pack", name));
      return var2 instanceof SimpleParticleType ? (SimpleParticleType)var2 : null;
   }

   public final void emit(@NotNull ParticleOptions options, @NotNull Vec3 point, @NotNull Vec3 motion, @Nullable Float diameter) {
      Intrinsics.checkNotNullParameter(options, "options");
      Intrinsics.checkNotNullParameter(point, "point");
      Intrinsics.checkNotNullParameter(motion, "motion");
      Particle var10000 = Minecraft.getInstance().particleEngine.createParticle(options, point.x, point.y, point.z, motion.x, motion.y, motion.z);
      if (var10000 != null) {
         Particle particle = var10000;
         if (diameter != null) {
            Map $this$getOrPut$iv = diameterMethods;
            Object key$iv = particle.getClass();
            int $i$f$getOrPut = 0;
            Object value$iv = $this$getOrPut$iv.get(key$iv);
            if (value$iv == null) {
               int $i$a$_getOrPut_AircraftCombatParticles$emit$method$1 = 0;

               Method var12;
               try {
                  Class var18 = particle.getClass();
                  Class[] var17 = new Class[]{float.class};
                  var12 = var18.getMethod("setDiameter", var17);
               } catch (NoSuchMethodException var15) {
                  var12 = null;
               }

               $this$getOrPut$iv.put(key$iv, var12);
               var10000 = var12;
            } else {
               var10000 = (Particle)value$iv;
            }

            Method method = (Method)var10000;
            if (method != null) {
               try {
                  Object[] var16 = new Object[]{diameter};
                  method.invoke(particle, var16);
               } catch (ReflectiveOperationException var14) {
               }
            }
         }

         FarEffectsClient.retainParticle$default(FarEffectsClient.INSTANCE, particle, false, 2, null);
      }
   }

   // $VF: synthetic method
   public static void emit$default(AircraftCombatParticles var0, ParticleOptions var1, Vec3 var2, Vec3 var3, Float var4, int var5, Object var6) {
      if ((var5 & 4) != 0) {
         var3 = Vec3.ZERO;
      }

      if ((var5 & 8) != 0) {
         var4 = null;
      }

      var0.emit(var1, var2, var3, var4);
   }

   public final void fire(@NotNull Vec3 point, float diameter, boolean smoke) {
      Intrinsics.checkNotNullParameter(point, "point");
      SimpleParticleType var10000 = this.packParticle(smoke ? "wreck_smoke" : "tap_exhaust_flame");
      ParticleOptions options = var10000 != null
         ? (ParticleOptions)var10000
         : new CustomCloudOption(smoke ? 0.16F : 1.0F, smoke ? 0.14F : 0.35F, smoke ? 0.12F : 0.03F, smoke ? 35 : 8, diameter, 0.0F, !smoke, true);
      this.emit(options, point, new Vec3(0.0, smoke ? 0.045 : 0.015, 0.0), diameter);
   }

   public final void grindingSmoke(@NotNull Vec3 point, double speed) {
      Intrinsics.checkNotNullParameter(point, "point");
      float intensity = (float)RangesKt.coerceIn(speed / 0.8, 0.0, 1.0);
      SimpleParticleType var10000 = this.packParticle("impact_smoke");
      ParticleOptions options = var10000 != null ? (ParticleOptions)var10000 : new CustomCloudOption(0.4F, 0.38F, 0.35F, 18, 1.2F, 0.0F, false, false);
      this.emit(options, point, new Vec3(0.0, 0.015, 0.0), 0.6F + intensity * 1.8F);
   }

   public final int scrape(@Nullable Vec3 previous, @NotNull Vec3 contact, @NotNull Vec3 velocity, double spread, int budget, long tick) {
      Intrinsics.checkNotNullParameter(contact, "contact");
      Intrinsics.checkNotNullParameter(velocity, "velocity");
      if (budget <= 0) {
         return 0;
      } else {
         double speed;
         double intensity;
         Vec3 var10000;
         label59: {
            speed = velocity.horizontalDistance();
            intensity = RangesKt.coerceIn((speed - 0.02) / 0.8, 0.0, 1.0);
            if (previous != null) {
               int $i$a$_takeIf_AircraftCombatParticles$scrape$start$1 = 0;
               var10000 = previous.distanceToSqr(contact) < 64.0 ? previous : null;
               if (var10000 != null) {
                  break label59;
               }
            }

            var10000 = contact;
         }

         Vec3 start = var10000;
         Vec3 backward = speed > 1.0E-6 ? new Vec3(-velocity.x / speed, 0.0, -velocity.z / speed) : Vec3.ZERO;
         Vec3 lateral = new Vec3(-backward.z, 0.0, backward.x);
         double width = RangesKt.coerceIn(spread, 0.0, 3.0);
         int used = 0;
         int segments = RangesKt.coerceAtMost(1 + MathKt.roundToInt(intensity * 3), budget);
         int segment = 1;
         if (segment <= segments) {
            while (true) {
               Vec3 across = lateral.scale((random.nextDouble() - 0.5) * width);
               Vec3 var10001 = start.lerp(contact, (double)segment / segments).add(across);
               Intrinsics.checkNotNullExpressionValue(var10001, "add(...)");
               this.fire(var10001, (float)(0.6 + 1.2 * intensity), false);
               used++;
               if (segment == segments) {
                  break;
               }

               segment++;
            }
         }

         segment = RangesKt.coerceAtMost(intensity > 0.15 ? 2 : 1, budget - used);

         for (int var26 = 0; var26 < segment; var26++) {
            int $i$a$_repeat_AircraftCombatParticles$scrape$1 = 0;
            Vec3 thrown = backward.scale(0.1 + (0.08 + 0.3 * intensity) * random.nextDouble())
               .add(lateral.scale((random.nextDouble() - 0.5) * 0.16))
               .add(0.0, 0.08 + (0.1 + 0.2 * intensity) * random.nextDouble(), 0.0);
            AircraftCombatParticles var27 = INSTANCE;
            Object var28 = ModParticleTypes.FIRE_STAR.get();
            Intrinsics.checkNotNullExpressionValue(var28, "get(...)");
            var28 = (ParticleOptions)var28;
            Vec3 var10002 = contact.add(lateral.scale((random.nextDouble() - 0.5) * width)).add(0.0, 0.05, 0.0);
            Intrinsics.checkNotNullExpressionValue(var10002, "add(...)");
            Intrinsics.checkNotNull(thrown);
            emit$default(var27, (ParticleOptions)var28, var10002, thrown, null, 8, null);
            used++;
         }

         if (used < budget && tick % 2L == 0L) {
            Vec3 var30 = contact.add(0.0, 0.1, 0.0);
            Intrinsics.checkNotNullExpressionValue(var30, "add(...)");
            this.grindingSmoke(var30, speed);
            used++;
         }

         return used;
      }
   }

   public final void wreckSmoke(@NotNull Vec3 point, float diameter) {
      Intrinsics.checkNotNullParameter(point, "point");
      SimpleParticleType var10000 = this.packParticle("wreck_smoke");
      ParticleOptions options = var10000 != null ? (ParticleOptions)var10000 : new CustomCloudOption(0.23F, 0.23F, 0.23F, 64, diameter, 0.0F, false, true);
      this.emit(options, point, new Vec3(0.0, 0.14, 0.0), diameter);
   }

   public final void wreckFlame(@NotNull Vec3 point, float strength) {
      Intrinsics.checkNotNullParameter(point, "point");
      if (!(strength <= 0.01F)) {
         this.fire(point, 1.1F * RangesKt.coerceIn(strength, 0.0F, 1.0F), false);
      }
   }

   public final void burst(@NotNull ExplosionBurstMessage message) {
      Intrinsics.checkNotNullParameter(message, "message");
      Minecraft mc = Minecraft.getInstance();
      if (mc.level != null) {
         ClientLevel level = mc.level;
         boolean breakup = message.getRecipe() == ExplosionBurstMessage.Recipe.AIRCRAFT_BREAKUP;
         Random random = new Random(message.getSeed());
         double radius = breakup ? 2.8 : 1.3;
         SimpleParticleType var10000 = this.packParticle("explosion");
         ParticleOptions sprite = var10000 != null ? (ParticleOptions)var10000 : new CustomCloudOption(1.0F, 0.4F, 0.04F, 16, 3.0F, 0.0F, true, true);
         int var9 = breakup ? 16 : 8;

         for (int var10 = 0; var10 < var9; var10++) {
            int $i$a$_repeat_AircraftCombatParticles$burst$1 = 0;
            Vec3 offset = new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()).scale(radius * 0.55);
            AircraftCombatParticles var18 = INSTANCE;
            Vec3 var10002 = message.getPosition().add(offset);
            Intrinsics.checkNotNullExpressionValue(var10002, "add(...)");
            emit$default(var18, sprite, var10002, null, null, 12, null);
            AircraftCombatParticles var19 = INSTANCE;
            Vec3 var10001 = message.getPosition().add(offset);
            Intrinsics.checkNotNullExpressionValue(var10001, "add(...)");
            var19.fire(var10001, breakup ? 3.6F : 2.0F, false);
         }

         var9 = breakup ? 20 : 12;

         for (int var15 = 0; var15 < var9; var15++) {
            int $i$a$_repeat_AircraftCombatParticles$burst$2 = 0;
            Vec3 offset = new Vec3(random.nextGaussian(), random.nextGaussian(), random.nextGaussian()).scale(radius);
            AircraftCombatParticles var20 = INSTANCE;
            Vec3 var21 = message.getPosition().add(offset);
            Intrinsics.checkNotNullExpressionValue(var21, "add(...)");
            var20.fire(var21, breakup ? 4.5F : 2.5F, true);
         }

         level.playLocalSound(
            message.getPosition().x,
            message.getPosition().y,
            message.getPosition().z,
            SoundEvents.GENERIC_EXPLODE,
            SoundSource.HOSTILE,
            breakup ? 4.0F : 3.0F,
            breakup ? 0.75F : 1.3F,
            false
         );
      }
   }
}
