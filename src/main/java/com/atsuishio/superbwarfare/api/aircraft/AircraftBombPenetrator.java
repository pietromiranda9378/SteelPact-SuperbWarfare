package com.atsuishio.superbwarfare.api.aircraft;

import com.atsuishio.superbwarfare.config.server.ExplosionConfig;
import com.atsuishio.superbwarfare.entity.projectile.AerialBombEntity;
import com.google.gson.JsonObject;
import java.lang.reflect.Method;
import java.util.ArrayList;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Explosion.BlockInteraction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.level.ExplosionEvent.Detonate;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.fml.ModList;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftBombPenetrator {
   @NotNull
   public static final AircraftBombPenetrator INSTANCE = new AircraftBombPenetrator();
   @NotNull
   private static final String KEY = "BvpBombPenetrator";
   @NotNull
   private static final String FUZING_KEY = "BvpBombFuzing";
   @NotNull
   private static final String DIRECTION_X = "DirX";
   @NotNull
   private static final String DIRECTION_Y = "DirY";
   @NotNull
   private static final String DIRECTION_Z = "DirZ";
   @NotNull
   private static final Lazy factionsLoaded$delegate = LazyKt.lazy(AircraftBombPenetrator::factionsLoaded_delegate$lambda$1);
   @NotNull
   private static final Lazy protectedAtMethod$delegate = LazyKt.lazy(AircraftBombPenetrator::protectedAtMethod_delegate$lambda$3);

   private AircraftBombPenetrator() {
   }

   @Nullable
   public final Vec3 direction(@NotNull AerialBombEntity bomb) {
      Intrinsics.checkNotNullParameter(bomb, "bomb");
      CompoundTag data = bomb.getPersistentData();
      if (!data.contains("BvpBombPenetrator")) {
         return null;
      } else {
         CompoundTag tag = data.getCompound("BvpBombPenetrator");
         if (tag.contains("DirX")) {
            Vec3 stored = new Vec3(tag.getDouble("DirX"), tag.getDouble("DirY"), tag.getDouble("DirZ"));
            if (stored.lengthSqr() > 1.0E-6) {
               return stored.normalize();
            }
         }

         Vec3 velocity = bomb.getDeltaMovement();
         return velocity.lengthSqr() > 1.0E-6 ? velocity.normalize() : new Vec3(0.0, -1.0, 0.0);
      }
   }

   public final boolean isFuzing(@NotNull AerialBombEntity bomb) {
      Intrinsics.checkNotNullParameter(bomb, "bomb");
      return bomb.getPersistentData().contains("BvpBombFuzing");
   }

   private final boolean getFactionsLoaded() {
      Lazy var1 = factionsLoaded$delegate;
      return (Boolean)var1.getValue();
   }

   private final Method getProtectedAtMethod() {
      Lazy var1 = protectedAtMethod$delegate;
      return (Method)var1.getValue();
   }

   @JvmStatic
   public static final boolean resolveProtected$superbwarfare(boolean factionsPresent, @Nullable Boolean queryResult) {
      return !factionsPresent ? false : (queryResult != null ? queryResult : true);
   }

   private final boolean protectedAt(ServerLevel level, BlockPos pos) {
      Method method = this.getProtectedAtMethod();
      boolean present = this.getFactionsLoaded() || method != null;
      if (!present) {
         return false;
      } else {
         AircraftBombPenetrator var6 = this;

         AircraftBombPenetrator $this$protectedAt_u24lambda_u244;
         try {
            $this$protectedAt_u24lambda_u244 = var6;
            int $i$a$_runCatching_AircraftBombPenetrator$protectedAt$queried$1 = 0;
            Object var10000;
            if (method != null) {
               Object[] var9 = new Object[]{level, pos};
               var10000 = method.invoke(null, var9);
            } else {
               var10000 = null;
            }

            Object var10 = var10000;
            $this$protectedAt_u24lambda_u244 = (AircraftBombPenetrator)Result.constructor-impl(var10 instanceof Boolean ? (Boolean)var10 : null);
         } catch (Throwable var11) {
            $this$protectedAt_u24lambda_u244 = (AircraftBombPenetrator)Result.constructor-impl(ResultKt.createFailure(var11));
         }

         Boolean queried = (Boolean)(Result.isFailure-impl($this$protectedAt_u24lambda_u244) ? null : $this$protectedAt_u24lambda_u244);
         return resolveProtected$superbwarfare(true, queried);
      }
   }

   private final boolean permittedToBreak(ServerLevel level, AerialBombEntity bomb, BlockPos pos) {
      if (this.protectedAt(level, pos)) {
         return false;
      } else {
         Explosion explosion = new Explosion(
            (Level)level, (Entity)bomb, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, 0.0F, false, BlockInteraction.DESTROY
         );
         if (ForgeEventFactory.onExplosionStart((Level)level, explosion)) {
            return false;
         } else {
            explosion.getToBlow().add(pos);
            MinecraftForge.EVENT_BUS.post((Event)(new Detonate((Level)level, explosion, new ArrayList())));
            return explosion.getToBlow().contains(pos) && !this.protectedAt(level, pos);
         }
      }
   }

   public final void configure(@NotNull AerialBombEntity bomb, @NotNull JsonObject json) {
      Intrinsics.checkNotNullParameter(bomb, "bomb");
      Intrinsics.checkNotNullParameter(json, "json");
      if (bomb.level().isClientSide) {
         String var10 = "Failed requirement.";
         throw new IllegalArgumentException(var10.toString());
      } else {
         AircraftBombPenetrator.Configuration config = new AircraftBombPenetrator.Configuration(
            json.get("MaxDepthBlocks").getAsInt(), json.get("MaxBlockHardness").getAsDouble(), json.get("FuzeDelayTicks").getAsInt()
         );
         CompoundTag var10000 = bomb.getPersistentData();
         CompoundTag var4 = new CompoundTag();
         String var8 = "BvpBombPenetrator";
         CompoundTag var7 = var10000;
         int $i$a$_apply_AircraftBombPenetrator$configure$1 = 0;
         var4.putInt("Depth", config.getMaxDepthBlocks());
         var4.putDouble("Hardness", config.getMaxBlockHardness());
         var4.putInt("Delay", config.getFuzeDelayTicks());
         Unit var9 = Unit.INSTANCE;
         var7.put(var8, (Tag)var4);
      }
   }

   public final boolean begin(@NotNull AerialBombEntity bomb, @NotNull BlockHitResult hit) {
      Intrinsics.checkNotNullParameter(bomb, "bomb");
      Intrinsics.checkNotNullParameter(hit, "hit");
      Level config = bomb.level();
      ServerLevel var10000 = config instanceof ServerLevel ? (ServerLevel)config : null;
      if ((config instanceof ServerLevel ? (ServerLevel)config : null) == null) {
         return false;
      } else {
         ServerLevel level = var10000;
         CompoundTag tag = bomb.getPersistentData().getCompound("BvpBombPenetrator");
         if (bomb.getPersistentData().contains("BvpBombPenetrator") && !bomb.getPersistentData().contains("BvpBombFuzing")) {
            AircraftBombPenetrator.Configuration velocity;
            try {
               velocity = new AircraftBombPenetrator.Configuration(tag.getInt("Depth"), tag.getDouble("Hardness"), tag.getInt("Delay"));
            } catch (IllegalArgumentException var20) {
               return false;
            }

            AircraftBombPenetrator.Configuration configx = velocity;
            Vec3 velocityx = bomb.getDeltaMovement();
            Vec3 direction = velocityx.lengthSqr() > 1.0E-6
               ? velocityx.normalize()
               : Vec3.atLowerCornerOf(hit.getDirection().getOpposite().getNormal()).normalize();
            Vec3 detonation = hit.getLocation();
            BlockPos previous = null;
            int crossed = 0;
            int step = 1;
            int var12 = velocity.getMaxDepthBlocks() * 4;
            if (step <= var12) {
               while (true) {
                  Vec3 point = hit.getLocation().add(direction.scale(step * 0.25));
                  BlockPos pos = BlockPos.containing((Position)point);
                  if (!Intrinsics.areEqual(pos, previous)) {
                     previous = pos;
                     if (level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) == null) {
                        break;
                     }

                     BlockState state = level.getBlockState(pos);
                     if (state.isAir()) {
                        if (crossed > 0) {
                           detonation = point;
                           break;
                        }
                     } else {
                        double hardness = state.getDestroySpeed((BlockGetter)level, pos);
                        if (Double.isInfinite(hardness)
                           || Double.isNaN(hardness)
                           || hardness < 0.0
                           || hardness > configx.getMaxBlockHardness()
                           || !ExplosionConfig.explosionsBreakBlocks()) {
                           break;
                        }

                        Intrinsics.checkNotNull(pos);
                        if (!this.permittedToBreak(level, bomb, pos) || !level.destroyBlock(pos, false)) {
                           break;
                        }

                        crossed++;
                        detonation = point;
                        if (crossed >= configx.getMaxDepthBlocks()) {
                           break;
                        }
                     }
                  }

                  if (step == var12) {
                     break;
                  }

                  step++;
               }
            }

            tag.putDouble("DirX", direction.x);
            tag.putDouble("DirY", direction.y);
            tag.putDouble("DirZ", direction.z);
            bomb.getPersistentData().putInt("BvpBombFuzing", configx.getFuzeDelayTicks());
            bomb.noPhysics = true;
            bomb.setGravity(0.0F);
            bomb.setDeltaMovement(Vec3.ZERO);
            bomb.setPos(detonation.x, detonation.y, detonation.z);
            AircraftMunitionDebug.log((Entity)bomb, "penetrator embedded blocks=" + crossed + " fuzeTicks=" + configx.getFuzeDelayTicks());
            return true;
         } else {
            return false;
         }
      }
   }

   public final boolean tick(@NotNull AerialBombEntity bomb) {
      Intrinsics.checkNotNullParameter(bomb, "bomb");
      if (!bomb.level().isClientSide && bomb.getPersistentData().contains("BvpBombFuzing")) {
         bomb.setDeltaMovement(Vec3.ZERO);
         bomb.noPhysics = true;
         int remaining = bomb.getPersistentData().getInt("BvpBombFuzing") - 1;
         if (remaining > 0) {
            bomb.getPersistentData().putInt("BvpBombFuzing", remaining);
         } else {
            bomb.getPersistentData().remove("BvpBombFuzing");
            Vec3 var10001 = bomb.position();
            Intrinsics.checkNotNullExpressionValue(var10001, "position(...)");
            bomb.causeExplode(var10001);
            bomb.discard();
         }

         return true;
      } else {
         return false;
      }
   }

   private static final boolean factionsLoaded_delegate$lambda$1() {
      AircraftBombPenetrator var0 = INSTANCE;

      Object $this$factionsLoaded_delegate_u24lambda_u241_u24lambda_u240;
      try {
         int $i$a$_runCatching_AircraftBombPenetrator$factionsLoaded$2$1 = 0;
         ModList var10000 = ModList.get();
         $this$factionsLoaded_delegate_u24lambda_u241_u24lambda_u240 = Result.constructor-impl(var10000 != null ? var10000.isLoaded("ffafactions") : false);
      } catch (Throwable var3) {
         $this$factionsLoaded_delegate_u24lambda_u241_u24lambda_u240 = Result.constructor-impl(ResultKt.createFailure(var3));
      }

      Boolean var5 = false;
      return (Boolean)(
         Result.isFailure-impl($this$factionsLoaded_delegate_u24lambda_u241_u24lambda_u240)
            ? var5
            : $this$factionsLoaded_delegate_u24lambda_u241_u24lambda_u240
      );
   }

   private static final Method protectedAtMethod_delegate$lambda$3() {
      AircraftBombPenetrator var0 = INSTANCE;

      Object $this$protectedAtMethod_delegate_u24lambda_u243_u24lambda_u242;
      try {
         int $i$a$_runCatching_AircraftBombPenetrator$protectedAtMethod$2$1 = 0;
         Class var10000 = Class.forName("dev.ffafactions.FactionsApi");
         Class[] var3 = new Class[]{ServerLevel.class, BlockPos.class};
         $this$protectedAtMethod_delegate_u24lambda_u243_u24lambda_u242 = Result.constructor-impl(var10000.getMethod("protectedAt", var3));
      } catch (Throwable var4) {
         $this$protectedAtMethod_delegate_u24lambda_u243_u24lambda_u242 = Result.constructor-impl(ResultKt.createFailure(var4));
      }

      return (Method)(
         Result.isFailure-impl($this$protectedAtMethod_delegate_u24lambda_u243_u24lambda_u242)
            ? null
            : $this$protectedAtMethod_delegate_u24lambda_u243_u24lambda_u242
      );
   }

      public static final class Configuration {
      private final int maxDepthBlocks;
      private final double maxBlockHardness;
      private final int fuzeDelayTicks;

      public Configuration(int maxDepthBlocks, double maxBlockHardness, int fuzeDelayTicks) {
         this.maxDepthBlocks = maxDepthBlocks;
         this.maxBlockHardness = maxBlockHardness;
         this.fuzeDelayTicks = fuzeDelayTicks;
         int var5 = this.maxDepthBlocks;
         if (1 <= var5 ? var5 >= 9 : true) {
            String var11 = "Failed requirement.";
            throw new IllegalArgumentException(var11.toString());
         } else {
            boolean var10000;
            label51: {
               double var7 = this.maxBlockHardness;
               if (!Double.isInfinite(var7) && !Double.isNaN(var7)) {
                  double var8 = this.maxBlockHardness;
                  if (0.1 <= var8 ? var8 <= 50.0 : false) {
                     var10000 = true;
                     break label51;
                  }
               }

               var10000 = false;
            }

            if (!var10000) {
               String var10 = "Failed requirement.";
               throw new IllegalArgumentException(var10.toString());
            } else {
               var5 = this.fuzeDelayTicks;
               if (1 <= var5 ? var5 >= 21 : true) {
                  String var6 = "Failed requirement.";
                  throw new IllegalArgumentException(var6.toString());
               }
            }
         }
      }

      public final int getMaxDepthBlocks() {
         return this.maxDepthBlocks;
      }

      public final double getMaxBlockHardness() {
         return this.maxBlockHardness;
      }

      public final int getFuzeDelayTicks() {
         return this.fuzeDelayTicks;
      }

      public final int component1() {
         return this.maxDepthBlocks;
      }

      public final double component2() {
         return this.maxBlockHardness;
      }

      public final int component3() {
         return this.fuzeDelayTicks;
      }

      @NotNull
      public final AircraftBombPenetrator.Configuration copy(int maxDepthBlocks, double maxBlockHardness, int fuzeDelayTicks) {
         return new AircraftBombPenetrator.Configuration(maxDepthBlocks, maxBlockHardness, fuzeDelayTicks);
      }

      // $VF: synthetic method
      public static AircraftBombPenetrator.Configuration copy$default(
         AircraftBombPenetrator.Configuration var0, int var1, double var2, int var4, int var5, Object var6
      ) {
         if ((var5 & 1) != 0) {
            var1 = var0.maxDepthBlocks;
         }

         if ((var5 & 2) != 0) {
            var2 = var0.maxBlockHardness;
         }

         if ((var5 & 4) != 0) {
            var4 = var0.fuzeDelayTicks;
         }

         return var0.copy(var1, var2, var4);
      }

      @NotNull
      @Override
      public String toString() {
         return "Configuration(maxDepthBlocks="
            + this.maxDepthBlocks
            + ", maxBlockHardness="
            + this.maxBlockHardness
            + ", fuzeDelayTicks="
            + this.fuzeDelayTicks
            + ")";
      }

      @Override
      public int hashCode() {
         int result = Integer.hashCode(this.maxDepthBlocks);
         result = result * 31 + Double.hashCode(this.maxBlockHardness);
         return result * 31 + Integer.hashCode(this.fuzeDelayTicks);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftBombPenetrator.Configuration var2)) {
            return false;
         } else if (this.maxDepthBlocks != var2.maxDepthBlocks) {
            return false;
         } else {
            return Double.compare(this.maxBlockHardness, var2.maxBlockHardness) != 0 ? false : this.fuzeDelayTicks == var2.fuzeDelayTicks;
         }
      }
   }
}
