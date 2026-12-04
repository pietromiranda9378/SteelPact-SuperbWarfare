package com.atsuishio.superbwarfare.api.projectile;

import com.atsuishio.superbwarfare.api.aircraft.AircraftBombPenetrator;
import com.atsuishio.superbwarfare.api.aircraft.AircraftClusterBomb;
import com.atsuishio.superbwarfare.entity.projectile.AerialBombEntity;
import com.atsuishio.superbwarfare.entity.projectile.CannonShellEntity;
import com.atsuishio.superbwarfare.entity.projectile.FastThrowableProjectile;
import com.atsuishio.superbwarfare.entity.projectile.MortarShellEntity;
import com.atsuishio.superbwarfare.entity.projectile.ProjectileEntity;
import com.atsuishio.superbwarfare.entity.projectile.SmallCannonShellEntity;
import com.atsuishio.superbwarfare.tools.blast.TntEquivalents;
import kotlin.Unit;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ProjectileTerrainPayload {
   @NotNull
   public static final ProjectileTerrainPayload.Companion Companion = new ProjectileTerrainPayload.Companion(null);
   private final double tntKg;
   private final float blastRadius;
   private final boolean shell;
   @JvmField
   @NotNull
   public static final ProjectileTerrainPayload EMPTY = new ProjectileTerrainPayload(0.0, 0.0F, false);
   @NotNull
   private static final String REPLAY_KEY = "SbwTerrainPayload";

   public ProjectileTerrainPayload(double tntKg, float blastRadius, boolean shell) {
      boolean var10000;
      label33: {
         super();
         this.tntKg = tntKg;
         this.blastRadius = blastRadius;
         this.shell = shell;
         double var5 = this.tntKg;
         if (!Double.isInfinite(var5) && !Double.isNaN(var5) && this.tntKg >= 0.0) {
            float var7 = this.blastRadius;
            if (!Float.isInfinite(var7) && !Float.isNaN(var7) && this.blastRadius >= 0.0F) {
               var10000 = true;
               break label33;
            }
         }

         var10000 = false;
      }

      if (!var10000) {
         int $i$a$_require_ProjectileTerrainPayload$1 = 0;
         String var8 = "Invalid projectile terrain payload (TNT kg=" + this.tntKg + ", radius=" + this.blastRadius + ")";
         throw new IllegalArgumentException(var8.toString());
      }
   }

   public final double getTntKg() {
      return this.tntKg;
   }

   public final float getBlastRadius() {
      return this.blastRadius;
   }

   public final boolean getShell() {
      return this.shell;
   }

   public final void writeSpawn$superbwarfare(@NotNull FriendlyByteBuf buffer) {
      Intrinsics.checkNotNullParameter(buffer, "buffer");
      int flags = (this.tntKg > 0.0 ? 1 : 0) | (this.blastRadius > 0.0F ? 2 : 0) | (this.shell ? 4 : 0);
      buffer.writeByte(flags);
      if (this.tntKg > 0.0) {
         buffer.writeDouble(this.tntKg);
      }

      if (this.blastRadius > 0.0F) {
         buffer.writeFloat(this.blastRadius);
      }
   }

   public final void stampReplay$superbwarfare(@NotNull CompoundTag snapshot) {
      Intrinsics.checkNotNullParameter(snapshot, "snapshot");
      if (Intrinsics.areEqual(this, EMPTY)) {
         snapshot.remove("SbwTerrainPayload");
      } else {
         CompoundTag var2 = new CompoundTag();
         String var6 = "SbwTerrainPayload";
         int $i$a$_apply_ProjectileTerrainPayload$stampReplay$1 = 0;
         var2.putDouble("TntKg", this.tntKg);
         var2.putFloat("BlastRadius", this.blastRadius);
         var2.putBoolean("Shell", this.shell);
         Unit var7 = Unit.INSTANCE;
         snapshot.put(var6, (Tag)var2);
      }
   }

   public final double component1() {
      return this.tntKg;
   }

   public final float component2() {
      return this.blastRadius;
   }

   public final boolean component3() {
      return this.shell;
   }

   @NotNull
   public final ProjectileTerrainPayload copy(double tntKg, float blastRadius, boolean shell) {
      return new ProjectileTerrainPayload(tntKg, blastRadius, shell);
   }

   // $VF: synthetic method
   public static ProjectileTerrainPayload copy$default(ProjectileTerrainPayload var0, double var1, float var3, boolean var4, int var5, Object var6) {
      if ((var5 & 1) != 0) {
         var1 = var0.tntKg;
      }

      if ((var5 & 2) != 0) {
         var3 = var0.blastRadius;
      }

      if ((var5 & 4) != 0) {
         var4 = var0.shell;
      }

      return var0.copy(var1, var3, var4);
   }

   @NotNull
   @Override
   public String toString() {
      return "ProjectileTerrainPayload(tntKg=" + this.tntKg + ", blastRadius=" + this.blastRadius + ", shell=" + this.shell + ")";
   }

   @Override
   public int hashCode() {
      int result = Double.hashCode(this.tntKg);
      result = result * 31 + Float.hashCode(this.blastRadius);
      return result * 31 + Boolean.hashCode(this.shell);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof ProjectileTerrainPayload var2)) {
         return false;
      } else if (Double.compare(this.tntKg, var2.tntKg) != 0) {
         return false;
      } else {
         return Float.compare(this.blastRadius, var2.blastRadius) != 0 ? false : this.shell == var2.shell;
      }
   }

   @JvmStatic
   @NotNull
   public static final ProjectileTerrainPayload from(@NotNull Entity entity) {
      return Companion.from(entity);
   }

   @JvmStatic
   @NotNull
   public static final ProjectileTerrainPayload readReplay(@NotNull CompoundTag snapshot) {
      return Companion.readReplay(snapshot);
   }

         public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      @NotNull
      public final ProjectileTerrainPayload from(@NotNull Entity entity) {
         Intrinsics.checkNotNullParameter(entity, "entity");
         float var10000;
         if (entity instanceof ProjectileEntity) {
            if (entity.level().isClientSide) {
               return ((ProjectileEntity)entity).getClientTerrainPayload$superbwarfare();
            }

            var10000 = ((ProjectileEntity)entity).terrainBlastRadius$superbwarfare();
         } else {
            if (!(entity instanceof FastThrowableProjectile)) {
               return ProjectileTerrainPayload.EMPTY;
            }

            if (entity.level().isClientSide) {
               return ((FastThrowableProjectile)entity).getClientTerrainPayload$superbwarfare();
            }

            if (entity instanceof AerialBombEntity
               && (
                  AircraftClusterBomb.INSTANCE.configured((AerialBombEntity)entity)
                     || AircraftClusterBomb.INSTANCE.isTypedChild((AerialBombEntity)entity)
                     || AircraftClusterBomb.INSTANCE.isSensorDispenser((AerialBombEntity)entity)
                     || AircraftBombPenetrator.INSTANCE.direction((AerialBombEntity)entity) != null
               )) {
               return ProjectileTerrainPayload.EMPTY;
            }

            var10000 = ((FastThrowableProjectile)entity).getExplosionRadiusValue();
         }

         float radius = var10000;
         boolean shell = entity instanceof SmallCannonShellEntity || entity instanceof CannonShellEntity || entity instanceof MortarShellEntity;
         if (Float.isInfinite(radius) || Float.isNaN(radius) || !(radius >= 0.0F)) {
            int $i$a$_require_ProjectileTerrainPayload$Companion$from$1 = 0;
            String var6 = "Invalid terrain blast radius " + radius + " on projectile " + entity.getStringUUID();
            throw new IllegalArgumentException(var6.toString());
         } else {
            double kg = TntEquivalents.resolve(entity);
            return !shell && kg == 0.0 && radius == 0.0F ? ProjectileTerrainPayload.EMPTY : new ProjectileTerrainPayload(kg, radius, shell);
         }
      }

      @NotNull
      public final ProjectileTerrainPayload readSpawn$superbwarfare(@NotNull FriendlyByteBuf buffer) {
         Intrinsics.checkNotNullParameter(buffer, "buffer");
         int flags = buffer.readUnsignedByte();
         if (flags == 0) {
            return ProjectileTerrainPayload.EMPTY;
         } else if (1 <= flags ? flags >= 8 : true) {
            int $i$a$_require_ProjectileTerrainPayload$Companion$readSpawn$1 = 0;
            String var4 = "Invalid projectile terrain payload flags " + flags;
            throw new IllegalArgumentException(var4.toString());
         } else {
            return new ProjectileTerrainPayload((flags & 1) != 0 ? buffer.readDouble() : 0.0, (flags & 2) != 0 ? buffer.readFloat() : 0.0F, (flags & 4) != 0);
         }
      }

      @JvmStatic
      @NotNull
      public final ProjectileTerrainPayload readReplay(@NotNull CompoundTag snapshot) {
         Intrinsics.checkNotNullParameter(snapshot, "snapshot");
         if (!snapshot.contains("SbwTerrainPayload")) {
            return ProjectileTerrainPayload.EMPTY;
         } else {
            CompoundTag tag = snapshot.getCompound("SbwTerrainPayload");
            if (!tag.contains("TntKg", 6) || !tag.contains("BlastRadius", 5) || !tag.contains("Shell", 1)) {
               int $i$a$_require_ProjectileTerrainPayload$Companion$readReplay$1 = 0;
               String var4 = "Invalid replay projectile terrain payload in SbwTerrainPayload";
               throw new IllegalArgumentException(var4.toString());
            } else {
               return new ProjectileTerrainPayload(tag.getDouble("TntKg"), tag.getFloat("BlastRadius"), tag.getBoolean("Shell"));
            }
         }
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
