package com.atsuishio.superbwarfare.client.weapon;

import com.atsuishio.superbwarfare.api.projectile.ProjectileCombatDescriptor;
import com.atsuishio.superbwarfare.api.projectile.ProjectileHullDamageClass;
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles;
import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile;
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.NominalBallisticsDescriptor;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleSelectedRoundSnapshot {
   @NotNull
   public static final VehicleSelectedRoundSnapshot.Companion Companion = new VehicleSelectedRoundSnapshot.Companion(null);
   private final int ammoIndex;
   @Nullable
   private final ResourceLocation roundId;
   @Nullable
   private final ProjectileHullDamageClass type;
   @Nullable
   private final Component designation;

   public VehicleSelectedRoundSnapshot(
      int ammoIndex, @Nullable ResourceLocation roundId, @Nullable ProjectileHullDamageClass type, @Nullable Component designation
   ) {
      this.ammoIndex = ammoIndex;
      this.roundId = roundId;
      this.type = type;
      this.designation = designation;
   }

   public final int getAmmoIndex() {
      return this.ammoIndex;
   }

   @Nullable
   public final ResourceLocation getRoundId() {
      return this.roundId;
   }

   @Nullable
   public final ProjectileHullDamageClass getType() {
      return this.type;
   }

   @Nullable
   public final Component getDesignation() {
      return this.designation;
   }

   public final int component1() {
      return this.ammoIndex;
   }

   @Nullable
   public final ResourceLocation component2() {
      return this.roundId;
   }

   @Nullable
   public final ProjectileHullDamageClass component3() {
      return this.type;
   }

   @Nullable
   public final Component component4() {
      return this.designation;
   }

   @NotNull
   public final VehicleSelectedRoundSnapshot copy(
      int ammoIndex, @Nullable ResourceLocation roundId, @Nullable ProjectileHullDamageClass type, @Nullable Component designation
   ) {
      return new VehicleSelectedRoundSnapshot(ammoIndex, roundId, type, designation);
   }

   // $VF: synthetic method
   public static VehicleSelectedRoundSnapshot copy$default(
      VehicleSelectedRoundSnapshot var0, int var1, ResourceLocation var2, ProjectileHullDamageClass var3, Component var4, int var5, Object var6
   ) {
      if ((var5 & 1) != 0) {
         var1 = var0.ammoIndex;
      }

      if ((var5 & 2) != 0) {
         var2 = var0.roundId;
      }

      if ((var5 & 4) != 0) {
         var3 = var0.type;
      }

      if ((var5 & 8) != 0) {
         var4 = var0.designation;
      }

      return var0.copy(var1, var2, var3, var4);
   }

   @NotNull
   @Override
   public String toString() {
      return "VehicleSelectedRoundSnapshot(ammoIndex="
         + this.ammoIndex
         + ", roundId="
         + this.roundId
         + ", type="
         + this.type
         + ", designation="
         + this.designation
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.ammoIndex);
      result = result * 31 + (this.roundId == null ? 0 : this.roundId.hashCode());
      result = result * 31 + (this.type == null ? 0 : this.type.hashCode());
      return result * 31 + (this.designation == null ? 0 : this.designation.hashCode());
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof VehicleSelectedRoundSnapshot var2)) {
         return false;
      } else if (this.ammoIndex != var2.ammoIndex) {
         return false;
      } else if (!Intrinsics.areEqual(this.roundId, var2.roundId)) {
         return false;
      } else {
         return this.type != var2.type ? false : Intrinsics.areEqual(this.designation, var2.designation);
      }
   }

   @JvmStatic
   @Nullable
   public static final VehicleSelectedRoundSnapshot capture(@NotNull GunData data) {
      return Companion.capture(data);
   }

         public static final class Companion {
      private Companion() {
      }

      @JvmStatic
      @Nullable
      public final VehicleSelectedRoundSnapshot capture(@NotNull GunData data) {
         Intrinsics.checkNotNullParameter(data, "data");
         List consumers = data.get(GunProp.AMMO_CONSUMER);
         int index = data.selectedAmmoType.get();
         AmmoConsumer var10000 = (AmmoConsumer)CollectionsKt.getOrNull(consumers, index);
         if (var10000 == null) {
            return null;
         } else {
            ResourceLocation var22 = null;
            String name;
            label35: {
               AmmoConsumer selected = var10000;
               name = VehicleSelectedRoundMetadata.INSTANCE.designationKey(selected.getOverride(), data.getDefault().getName());
               NominalBallisticsDescriptor combat = data.get(GunProp.NOMINAL_BALLISTICS);
               if (combat != null) {
                  String var8 = combat.getProjectileProfile();
                  if (var8 != null) {
                     int $i$a$_let_VehicleSelectedRoundSnapshot$Companion$capture$profileId$1 = 0;
                     var22 = ResourceLocation.tryParse(var8);
                     break label35;
                  }
               }

               var22 = null;
            }

            ResourceLocation profileId = var22;
            ResolvedProjectileProfile var23 = ProjectileProfiles.resolve(profileId);
            ProjectileCombatDescriptor combat = var23 != null ? var23.getCombat() : null;
            int var24 = index;
            ResourceLocation var10001 = combat != null ? combat.getRoundId() : null;
            ProjectileHullDamageClass var10002 = combat != null ? combat.getHullDamageClass() : null;
            MutableComponent var10003;
            if (name != null) {
               ProjectileHullDamageClass var14 = var10002;
               ResourceLocation var13 = var10001;
               int $i$a$_let_VehicleSelectedRoundSnapshot$Companion$capture$1 = 0;
               Object[] var21 = new Object[]{""};
               MutableComponent var15 = Component.translatable(name, var21);
               var24 = index;
               var10001 = var13;
               var10002 = var14;
               var10003 = var15;
            } else {
               var10003 = null;
            }

            Component var16 = (Component)var10003;
            ProjectileHullDamageClass var17 = var10002;
            ResourceLocation var18 = var10001;
            int var19 = var24;
            return new VehicleSelectedRoundSnapshot(var19, var18, var17, var16);
         }
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
