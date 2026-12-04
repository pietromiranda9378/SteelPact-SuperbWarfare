package com.atsuishio.superbwarfare.client.weapon;

import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleWeaponHudSystem {
   private final int slotIndex;
   @NotNull
   private final String weaponId;
   @NotNull
   private final Component displayName;
   @NotNull
   private final VehicleWeaponHudKind kind;
   @Nullable
   private final Integer loadedAmmo;
   @Nullable
   private final Integer reserveAmmo;
   private final boolean infiniteAmmo;
   private final boolean primary;
   private final boolean secondary;
   private final boolean supportsAmmoCycle;
   private final int reloadRemainingTicks;
   @Nullable
   private final String categoryLabel;
   private final int displayNumber;
   @NotNull
   private final String guidance;
   private final int multiplier;

   public VehicleWeaponHudSystem(
      int slotIndex,
      @NotNull String weaponId,
      @NotNull Component displayName,
      @NotNull VehicleWeaponHudKind kind,
      @Nullable Integer loadedAmmo,
      @Nullable Integer reserveAmmo,
      boolean infiniteAmmo,
      boolean primary,
      boolean secondary,
      boolean supportsAmmoCycle,
      int reloadRemainingTicks,
      @Nullable String categoryLabel,
      int displayNumber,
      @NotNull String guidance,
      int multiplier
   ) {
      Intrinsics.checkNotNullParameter(weaponId, "weaponId");
      Intrinsics.checkNotNullParameter(displayName, "displayName");
      Intrinsics.checkNotNullParameter(kind, "kind");
      Intrinsics.checkNotNullParameter(guidance, "guidance");
      super();
      this.slotIndex = slotIndex;
      this.weaponId = weaponId;
      this.displayName = displayName;
      this.kind = kind;
      this.loadedAmmo = loadedAmmo;
      this.reserveAmmo = reserveAmmo;
      this.infiniteAmmo = infiniteAmmo;
      this.primary = primary;
      this.secondary = secondary;
      this.supportsAmmoCycle = supportsAmmoCycle;
      this.reloadRemainingTicks = reloadRemainingTicks;
      this.categoryLabel = categoryLabel;
      this.displayNumber = displayNumber;
      this.guidance = guidance;
      this.multiplier = multiplier;
   }

   // $VF: synthetic method
   public VehicleWeaponHudSystem(
      int var1,
      String var2,
      Component var3,
      VehicleWeaponHudKind var4,
      Integer var5,
      Integer var6,
      boolean var7,
      boolean var8,
      boolean var9,
      boolean var10,
      int var11,
      String var12,
      int var13,
      String var14,
      int var15,
      int var16,
      DefaultConstructorMarker var17
   ) {
      if ((var16 & 1024) != 0) {
         var11 = 0;
      }

      if ((var16 & 2048) != 0) {
         var12 = null;
      }

      if ((var16 & 4096) != 0) {
         var13 = var1 + 1;
      }

      if ((var16 & 8192) != 0) {
         var14 = "";
      }

      if ((var16 & 16384) != 0) {
         var15 = 1;
      }

      this(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var13, var14, var15);
   }

   public final int getSlotIndex() {
      return this.slotIndex;
   }

   @NotNull
   public final String getWeaponId() {
      return this.weaponId;
   }

   @NotNull
   public final Component getDisplayName() {
      return this.displayName;
   }

   @NotNull
   public final VehicleWeaponHudKind getKind() {
      return this.kind;
   }

   @Nullable
   public final Integer getLoadedAmmo() {
      return this.loadedAmmo;
   }

   @Nullable
   public final Integer getReserveAmmo() {
      return this.reserveAmmo;
   }

   public final boolean getInfiniteAmmo() {
      return this.infiniteAmmo;
   }

   public final boolean getPrimary() {
      return this.primary;
   }

   public final boolean getSecondary() {
      return this.secondary;
   }

   public final boolean getSupportsAmmoCycle() {
      return this.supportsAmmoCycle;
   }

   public final int getReloadRemainingTicks() {
      return this.reloadRemainingTicks;
   }

   @Nullable
   public final String getCategoryLabel() {
      return this.categoryLabel;
   }

   public final int getDisplayNumber() {
      return this.displayNumber;
   }

   @NotNull
   public final String getGuidance() {
      return this.guidance;
   }

   public final int getMultiplier() {
      return this.multiplier;
   }

   public final int component1() {
      return this.slotIndex;
   }

   @NotNull
   public final String component2() {
      return this.weaponId;
   }

   @NotNull
   public final Component component3() {
      return this.displayName;
   }

   @NotNull
   public final VehicleWeaponHudKind component4() {
      return this.kind;
   }

   @Nullable
   public final Integer component5() {
      return this.loadedAmmo;
   }

   @Nullable
   public final Integer component6() {
      return this.reserveAmmo;
   }

   public final boolean component7() {
      return this.infiniteAmmo;
   }

   public final boolean component8() {
      return this.primary;
   }

   public final boolean component9() {
      return this.secondary;
   }

   public final boolean component10() {
      return this.supportsAmmoCycle;
   }

   public final int component11() {
      return this.reloadRemainingTicks;
   }

   @Nullable
   public final String component12() {
      return this.categoryLabel;
   }

   public final int component13() {
      return this.displayNumber;
   }

   @NotNull
   public final String component14() {
      return this.guidance;
   }

   public final int component15() {
      return this.multiplier;
   }

   @NotNull
   public final VehicleWeaponHudSystem copy(
      int slotIndex,
      @NotNull String weaponId,
      @NotNull Component displayName,
      @NotNull VehicleWeaponHudKind kind,
      @Nullable Integer loadedAmmo,
      @Nullable Integer reserveAmmo,
      boolean infiniteAmmo,
      boolean primary,
      boolean secondary,
      boolean supportsAmmoCycle,
      int reloadRemainingTicks,
      @Nullable String categoryLabel,
      int displayNumber,
      @NotNull String guidance,
      int multiplier
   ) {
      Intrinsics.checkNotNullParameter(weaponId, "weaponId");
      Intrinsics.checkNotNullParameter(displayName, "displayName");
      Intrinsics.checkNotNullParameter(kind, "kind");
      Intrinsics.checkNotNullParameter(guidance, "guidance");
      return new VehicleWeaponHudSystem(
         slotIndex,
         weaponId,
         displayName,
         kind,
         loadedAmmo,
         reserveAmmo,
         infiniteAmmo,
         primary,
         secondary,
         supportsAmmoCycle,
         reloadRemainingTicks,
         categoryLabel,
         displayNumber,
         guidance,
         multiplier
      );
   }

   // $VF: synthetic method
   public static VehicleWeaponHudSystem copy$default(
      VehicleWeaponHudSystem var0,
      int var1,
      String var2,
      Component var3,
      VehicleWeaponHudKind var4,
      Integer var5,
      Integer var6,
      boolean var7,
      boolean var8,
      boolean var9,
      boolean var10,
      int var11,
      String var12,
      int var13,
      String var14,
      int var15,
      int var16,
      Object var17
   ) {
      if ((var16 & 1) != 0) {
         var1 = var0.slotIndex;
      }

      if ((var16 & 2) != 0) {
         var2 = var0.weaponId;
      }

      if ((var16 & 4) != 0) {
         var3 = var0.displayName;
      }

      if ((var16 & 8) != 0) {
         var4 = var0.kind;
      }

      if ((var16 & 16) != 0) {
         var5 = var0.loadedAmmo;
      }

      if ((var16 & 32) != 0) {
         var6 = var0.reserveAmmo;
      }

      if ((var16 & 64) != 0) {
         var7 = var0.infiniteAmmo;
      }

      if ((var16 & 128) != 0) {
         var8 = var0.primary;
      }

      if ((var16 & 256) != 0) {
         var9 = var0.secondary;
      }

      if ((var16 & 512) != 0) {
         var10 = var0.supportsAmmoCycle;
      }

      if ((var16 & 1024) != 0) {
         var11 = var0.reloadRemainingTicks;
      }

      if ((var16 & 2048) != 0) {
         var12 = var0.categoryLabel;
      }

      if ((var16 & 4096) != 0) {
         var13 = var0.displayNumber;
      }

      if ((var16 & 8192) != 0) {
         var14 = var0.guidance;
      }

      if ((var16 & 16384) != 0) {
         var15 = var0.multiplier;
      }

      return var0.copy(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11, var12, var13, var14, var15);
   }

   @NotNull
   @Override
   public String toString() {
      return "VehicleWeaponHudSystem(slotIndex="
         + this.slotIndex
         + ", weaponId="
         + this.weaponId
         + ", displayName="
         + this.displayName
         + ", kind="
         + this.kind
         + ", loadedAmmo="
         + this.loadedAmmo
         + ", reserveAmmo="
         + this.reserveAmmo
         + ", infiniteAmmo="
         + this.infiniteAmmo
         + ", primary="
         + this.primary
         + ", secondary="
         + this.secondary
         + ", supportsAmmoCycle="
         + this.supportsAmmoCycle
         + ", reloadRemainingTicks="
         + this.reloadRemainingTicks
         + ", categoryLabel="
         + this.categoryLabel
         + ", displayNumber="
         + this.displayNumber
         + ", guidance="
         + this.guidance
         + ", multiplier="
         + this.multiplier
         + ")";
   }

   @Override
   public int hashCode() {
      int result = Integer.hashCode(this.slotIndex);
      result = result * 31 + this.weaponId.hashCode();
      result = result * 31 + this.displayName.hashCode();
      result = result * 31 + this.kind.hashCode();
      result = result * 31 + (this.loadedAmmo == null ? 0 : this.loadedAmmo.hashCode());
      result = result * 31 + (this.reserveAmmo == null ? 0 : this.reserveAmmo.hashCode());
      result = result * 31 + Boolean.hashCode(this.infiniteAmmo);
      result = result * 31 + Boolean.hashCode(this.primary);
      result = result * 31 + Boolean.hashCode(this.secondary);
      result = result * 31 + Boolean.hashCode(this.supportsAmmoCycle);
      result = result * 31 + Integer.hashCode(this.reloadRemainingTicks);
      result = result * 31 + (this.categoryLabel == null ? 0 : this.categoryLabel.hashCode());
      result = result * 31 + Integer.hashCode(this.displayNumber);
      result = result * 31 + this.guidance.hashCode();
      return result * 31 + Integer.hashCode(this.multiplier);
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof VehicleWeaponHudSystem var2)) {
         return false;
      } else if (this.slotIndex != var2.slotIndex) {
         return false;
      } else if (!Intrinsics.areEqual(this.weaponId, var2.weaponId)) {
         return false;
      } else if (!Intrinsics.areEqual(this.displayName, var2.displayName)) {
         return false;
      } else if (this.kind != var2.kind) {
         return false;
      } else if (!Intrinsics.areEqual(this.loadedAmmo, var2.loadedAmmo)) {
         return false;
      } else if (!Intrinsics.areEqual(this.reserveAmmo, var2.reserveAmmo)) {
         return false;
      } else if (this.infiniteAmmo != var2.infiniteAmmo) {
         return false;
      } else if (this.primary != var2.primary) {
         return false;
      } else if (this.secondary != var2.secondary) {
         return false;
      } else if (this.supportsAmmoCycle != var2.supportsAmmoCycle) {
         return false;
      } else if (this.reloadRemainingTicks != var2.reloadRemainingTicks) {
         return false;
      } else if (!Intrinsics.areEqual(this.categoryLabel, var2.categoryLabel)) {
         return false;
      } else if (this.displayNumber != var2.displayNumber) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.guidance, var2.guidance) ? false : this.multiplier == var2.multiplier;
      }
   }
}
