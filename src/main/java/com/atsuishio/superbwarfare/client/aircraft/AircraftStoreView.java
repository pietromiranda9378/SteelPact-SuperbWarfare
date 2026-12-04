package com.atsuishio.superbwarfare.client.aircraft;

import com.atsuishio.superbwarfare.api.aircraft.AircraftStoreAttachment;
import com.atsuishio.superbwarfare.api.aircraft.AircraftStoreModelForward;
import com.atsuishio.superbwarfare.api.aircraft.AircraftStorePerformance;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftStoreView {
   @NotNull
   private final String id;
   @NotNull
   private final String name;
   @NotNull
   private final String category;
   @Nullable
   private final ResourceLocation item;
   @Nullable
   private final ResourceLocation model;
   @Nullable
   private final ResourceLocation texture;
   private final double scale;
   @Nullable
   private final Integer capacity;
   private final boolean guidedAirToAir;
   private final double massKg;
   private final int maxPerPylon;
   @NotNull
   private final Vec3 rackSpacing;
   @Nullable
   private final Integer fixedRackCount;
   @NotNull
   private final String guidanceMode;
   @Nullable
   private final ResourceLocation ammoItem;
   @Nullable
   private final Integer rackColumns;
   private final double rackMassKg;
   @NotNull
   private final String modelForward;
   @NotNull
   private final Vec3 mountAnchor;
   @NotNull
   private final AircraftStoreAttachment.Anchors anchors;
   @Nullable
   private final AircraftStoreAttachment.RackAdapter rackAdapter;
   private final boolean preferRackAdapter;
   @Nullable
   private final Double selectionMassKg;
   private final boolean nativePayloadModel;
   private final boolean oneSided;
   @Nullable
   private final AircraftStoreAttachment.SideModel rightModel;
   @Nullable
   private final String releaseAmmoId;
   @Nullable
   private final Double helmetLimitDegrees;
   @Nullable
   private final AircraftStorePerformance.Stats performanceStats;

   public AircraftStoreView(
      @NotNull String id,
      @NotNull String name,
      @NotNull String category,
      @Nullable ResourceLocation item,
      @Nullable ResourceLocation model,
      @Nullable ResourceLocation texture,
      double scale,
      @Nullable Integer capacity,
      boolean guidedAirToAir,
      double massKg,
      int maxPerPylon,
      @NotNull Vec3 rackSpacing,
      @Nullable Integer fixedRackCount,
      @NotNull String guidanceMode,
      @Nullable ResourceLocation ammoItem,
      @Nullable Integer rackColumns,
      double rackMassKg,
      @NotNull String modelForward,
      @NotNull Vec3 mountAnchor,
      @NotNull AircraftStoreAttachment.Anchors anchors,
      @Nullable AircraftStoreAttachment.RackAdapter rackAdapter,
      boolean preferRackAdapter,
      @Nullable Double selectionMassKg,
      boolean nativePayloadModel,
      boolean oneSided,
      @Nullable AircraftStoreAttachment.SideModel rightModel,
      @Nullable String releaseAmmoId,
      @Nullable Double helmetLimitDegrees,
      @Nullable AircraftStorePerformance.Stats performanceStats
   ) {
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(name, "name");
      Intrinsics.checkNotNullParameter(category, "category");
      Intrinsics.checkNotNullParameter(rackSpacing, "rackSpacing");
      Intrinsics.checkNotNullParameter(guidanceMode, "guidanceMode");
      Intrinsics.checkNotNullParameter(modelForward, "modelForward");
      Intrinsics.checkNotNullParameter(mountAnchor, "mountAnchor");
      Intrinsics.checkNotNullParameter(anchors, "anchors");
      super();
      this.id = id;
      this.name = name;
      this.category = category;
      this.item = item;
      this.model = model;
      this.texture = texture;
      this.scale = scale;
      this.capacity = capacity;
      this.guidedAirToAir = guidedAirToAir;
      this.massKg = massKg;
      this.maxPerPylon = maxPerPylon;
      this.rackSpacing = rackSpacing;
      this.fixedRackCount = fixedRackCount;
      this.guidanceMode = guidanceMode;
      this.ammoItem = ammoItem;
      this.rackColumns = rackColumns;
      this.rackMassKg = rackMassKg;
      this.modelForward = modelForward;
      this.mountAnchor = mountAnchor;
      this.anchors = anchors;
      this.rackAdapter = rackAdapter;
      this.preferRackAdapter = preferRackAdapter;
      this.selectionMassKg = selectionMassKg;
      this.nativePayloadModel = nativePayloadModel;
      this.oneSided = oneSided;
      this.rightModel = rightModel;
      this.releaseAmmoId = releaseAmmoId;
      this.helmetLimitDegrees = helmetLimitDegrees;
      this.performanceStats = performanceStats;
   }

   // $VF: synthetic method
   public AircraftStoreView(
      String var1,
      String var2,
      String var3,
      ResourceLocation var4,
      ResourceLocation var5,
      ResourceLocation var6,
      double var7,
      Integer var9,
      boolean var10,
      double var11,
      int var13,
      Vec3 var14,
      Integer var15,
      String var16,
      ResourceLocation var17,
      Integer var18,
      double var19,
      String var21,
      Vec3 var22,
      AircraftStoreAttachment.Anchors var23,
      AircraftStoreAttachment.RackAdapter var24,
      boolean var25,
      Double var26,
      boolean var27,
      boolean var28,
      AircraftStoreAttachment.SideModel var29,
      String var30,
      Double var31,
      AircraftStorePerformance.Stats var32,
      int var33,
      DefaultConstructorMarker var34
   ) {
      if ((var33 & 256) != 0) {
         var10 = false;
      }

      if ((var33 & 512) != 0) {
         var11 = 0.0;
      }

      if ((var33 & 1024) != 0) {
         var13 = 1;
      }

      if ((var33 & 2048) != 0) {
         var14 = new Vec3(0.6, 0.4, 0.0);
      }

      if ((var33 & 4096) != 0) {
         var15 = null;
      }

      if ((var33 & 8192) != 0) {
         var16 = "";
      }

      if ((var33 & 16384) != 0) {
         var17 = null;
      }

      if ((var33 & 32768) != 0) {
         var18 = null;
      }

      if ((var33 & 65536) != 0) {
         var19 = 0.0;
      }

      if ((var33 & 131072) != 0) {
         var21 = "-Z";
      }

      if ((var33 & 262144) != 0) {
         var22 = Vec3.ZERO;
      }

      if ((var33 & 524288) != 0) {
         var23 = new AircraftStoreAttachment.Anchors(var22, null, null, null, var21, var7, null, false, 206, null);
      }

      if ((var33 & 1048576) != 0) {
         var24 = null;
      }

      if ((var33 & 2097152) != 0) {
         var25 = false;
      }

      if ((var33 & 4194304) != 0) {
         var26 = null;
      }

      if ((var33 & 8388608) != 0) {
         var27 = false;
      }

      if ((var33 & 16777216) != 0) {
         var28 = false;
      }

      if ((var33 & 33554432) != 0) {
         var29 = null;
      }

      if ((var33 & 67108864) != 0) {
         var30 = null;
      }

      if ((var33 & 134217728) != 0) {
         var31 = null;
      }

      if ((var33 & 268435456) != 0) {
         var32 = null;
      }

      this(
         var1,
         var2,
         var3,
         var4,
         var5,
         var6,
         var7,
         var9,
         var10,
         var11,
         var13,
         var14,
         var15,
         var16,
         var17,
         var18,
         var19,
         var21,
         var22,
         var23,
         var24,
         var25,
         var26,
         var27,
         var28,
         var29,
         var30,
         var31,
         var32
      );
   }

   @NotNull
   public final String getId() {
      return this.id;
   }

   @NotNull
   public final String getName() {
      return this.name;
   }

   @NotNull
   public final String getCategory() {
      return this.category;
   }

   @Nullable
   public final ResourceLocation getItem() {
      return this.item;
   }

   @Nullable
   public final ResourceLocation getModel() {
      return this.model;
   }

   @Nullable
   public final ResourceLocation getTexture() {
      return this.texture;
   }

   public final double getScale() {
      return this.scale;
   }

   @Nullable
   public final Integer getCapacity() {
      return this.capacity;
   }

   public final boolean getGuidedAirToAir() {
      return this.guidedAirToAir;
   }

   public final double getMassKg() {
      return this.massKg;
   }

   public final int getMaxPerPylon() {
      return this.maxPerPylon;
   }

   @NotNull
   public final Vec3 getRackSpacing() {
      return this.rackSpacing;
   }

   @Nullable
   public final Integer getFixedRackCount() {
      return this.fixedRackCount;
   }

   @NotNull
   public final String getGuidanceMode() {
      return this.guidanceMode;
   }

   @Nullable
   public final ResourceLocation getAmmoItem() {
      return this.ammoItem;
   }

   @Nullable
   public final Integer getRackColumns() {
      return this.rackColumns;
   }

   public final double getRackMassKg() {
      return this.rackMassKg;
   }

   @NotNull
   public final String getModelForward() {
      return this.modelForward;
   }

   @NotNull
   public final Vec3 getMountAnchor() {
      return this.mountAnchor;
   }

   @NotNull
   public final AircraftStoreAttachment.Anchors getAnchors() {
      return this.anchors;
   }

   @Nullable
   public final AircraftStoreAttachment.RackAdapter getRackAdapter() {
      return this.rackAdapter;
   }

   public final boolean getPreferRackAdapter() {
      return this.preferRackAdapter;
   }

   @Nullable
   public final Double getSelectionMassKg() {
      return this.selectionMassKg;
   }

   public final boolean getNativePayloadModel() {
      return this.nativePayloadModel;
   }

   public final boolean getOneSided() {
      return this.oneSided;
   }

   @Nullable
   public final AircraftStoreAttachment.SideModel getRightModel() {
      return this.rightModel;
   }

   @Nullable
   public final String getReleaseAmmoId() {
      return this.releaseAmmoId;
   }

   @Nullable
   public final Double getHelmetLimitDegrees() {
      return this.helmetLimitDegrees;
   }

   @Nullable
   public final AircraftStorePerformance.Stats getPerformanceStats() {
      return this.performanceStats;
   }

   @Nullable
   public final ResourceLocation modelAt(@NotNull Vec3 point) {
      Intrinsics.checkNotNullParameter(point, "point");
      return point.x < 0.0 && this.rightModel != null ? this.rightModel.getModel() : this.model;
   }

   @Nullable
   public final ResourceLocation textureAt(@NotNull Vec3 point) {
      Intrinsics.checkNotNullParameter(point, "point");
      return point.x < 0.0 && this.rightModel != null ? this.rightModel.getTexture() : this.texture;
   }

   public final float getMountYawDegrees() {
      return AircraftStoreModelForward.INSTANCE.mountYawDegrees(this.modelForward);
   }

   public final boolean getVisualOnly() {
      String[] var1 = new String[]{"AIR_TO_AIR", "AIR_TO_GROUND", "ANTI_RADIATION"};
      return SetsKt.setOf(var1).contains(this.category) && !this.guidedAirToAir || Intrinsics.areEqual(this.category, "VISUAL_ONLY");
   }

   @NotNull
   public final String getCategoryLabel() {
      String var1 = this.category;
      switch (var1.hashCode()) {
         case -1499952900:
            if (var1.equals("LASER_GUIDED")) {
               return "Guided air-to-ground munition";
            }
            break;
         case -1194581675:
            if (var1.equals("ECM_POD")) {
               return "ECM pod";
            }
            break;
         case -1150626692:
            if (var1.equals("COMMAND_GUIDED")) {
               return "Guided air-to-ground munition";
            }
            break;
         case -912900581:
            if (var1.equals("AIR_TO_AIR")) {
               return this.guidedAirToAir ? "Air-to-air guided missile" : "Air-to-air · visual only";
            }
            break;
         case -778408493:
            if (var1.equals("FUEL_TANK")) {
               return "External fuel tank";
            }
            break;
         case -682735377:
            if (var1.equals("GUN_TURRET")) {
               return "Gun turret fit · free swap";
            }
            break;
         case -308208906:
            if (var1.equals("AIR_TO_GROUND")) {
               return "Guided air-to-ground munition";
            }
            break;
         case 327883716:
            if (var1.equals("ANTI_RADIATION")) {
               return "Anti-radiation missile";
            }
            break;
         case 626485945:
            if (var1.equals("MISSILE_LAUNCHER")) {
               return "Guided missile launcher";
            }
            break;
         case 714151482:
            if (var1.equals("ROCKET_POD")) {
               return "Unguided rocket pod";
            }
            break;
         case 859725131:
            if (var1.equals("VISUAL_ONLY")) {
               return "Visual only";
            }
            break;
         case 1046754540:
            if (var1.equals("ELECTRONIC_SUPPORT")) {
               return "Electronic support pod";
            }
            break;
         case 1096673926:
            if (var1.equals("GUN_POD")) {
               return "Gun pod";
            }
            break;
         case 1407399287:
            if (var1.equals("TARGETING_POD")) {
               return "Targeting pod";
            }
            break;
         case 1996486869:
            if (var1.equals("CRUISE")) {
               return "Cruise missile";
            }
      }

      return "Bomb";
   }

   @NotNull
   public final String component1() {
      return this.id;
   }

   @NotNull
   public final String component2() {
      return this.name;
   }

   @NotNull
   public final String component3() {
      return this.category;
   }

   @Nullable
   public final ResourceLocation component4() {
      return this.item;
   }

   @Nullable
   public final ResourceLocation component5() {
      return this.model;
   }

   @Nullable
   public final ResourceLocation component6() {
      return this.texture;
   }

   public final double component7() {
      return this.scale;
   }

   @Nullable
   public final Integer component8() {
      return this.capacity;
   }

   public final boolean component9() {
      return this.guidedAirToAir;
   }

   public final double component10() {
      return this.massKg;
   }

   public final int component11() {
      return this.maxPerPylon;
   }

   @NotNull
   public final Vec3 component12() {
      return this.rackSpacing;
   }

   @Nullable
   public final Integer component13() {
      return this.fixedRackCount;
   }

   @NotNull
   public final String component14() {
      return this.guidanceMode;
   }

   @Nullable
   public final ResourceLocation component15() {
      return this.ammoItem;
   }

   @Nullable
   public final Integer component16() {
      return this.rackColumns;
   }

   public final double component17() {
      return this.rackMassKg;
   }

   @NotNull
   public final String component18() {
      return this.modelForward;
   }

   @NotNull
   public final Vec3 component19() {
      return this.mountAnchor;
   }

   @NotNull
   public final AircraftStoreAttachment.Anchors component20() {
      return this.anchors;
   }

   @Nullable
   public final AircraftStoreAttachment.RackAdapter component21() {
      return this.rackAdapter;
   }

   public final boolean component22() {
      return this.preferRackAdapter;
   }

   @Nullable
   public final Double component23() {
      return this.selectionMassKg;
   }

   public final boolean component24() {
      return this.nativePayloadModel;
   }

   public final boolean component25() {
      return this.oneSided;
   }

   @Nullable
   public final AircraftStoreAttachment.SideModel component26() {
      return this.rightModel;
   }

   @Nullable
   public final String component27() {
      return this.releaseAmmoId;
   }

   @Nullable
   public final Double component28() {
      return this.helmetLimitDegrees;
   }

   @Nullable
   public final AircraftStorePerformance.Stats component29() {
      return this.performanceStats;
   }

   @NotNull
   public final AircraftStoreView copy(
      @NotNull String id,
      @NotNull String name,
      @NotNull String category,
      @Nullable ResourceLocation item,
      @Nullable ResourceLocation model,
      @Nullable ResourceLocation texture,
      double scale,
      @Nullable Integer capacity,
      boolean guidedAirToAir,
      double massKg,
      int maxPerPylon,
      @NotNull Vec3 rackSpacing,
      @Nullable Integer fixedRackCount,
      @NotNull String guidanceMode,
      @Nullable ResourceLocation ammoItem,
      @Nullable Integer rackColumns,
      double rackMassKg,
      @NotNull String modelForward,
      @NotNull Vec3 mountAnchor,
      @NotNull AircraftStoreAttachment.Anchors anchors,
      @Nullable AircraftStoreAttachment.RackAdapter rackAdapter,
      boolean preferRackAdapter,
      @Nullable Double selectionMassKg,
      boolean nativePayloadModel,
      boolean oneSided,
      @Nullable AircraftStoreAttachment.SideModel rightModel,
      @Nullable String releaseAmmoId,
      @Nullable Double helmetLimitDegrees,
      @Nullable AircraftStorePerformance.Stats performanceStats
   ) {
      Intrinsics.checkNotNullParameter(id, "id");
      Intrinsics.checkNotNullParameter(name, "name");
      Intrinsics.checkNotNullParameter(category, "category");
      Intrinsics.checkNotNullParameter(rackSpacing, "rackSpacing");
      Intrinsics.checkNotNullParameter(guidanceMode, "guidanceMode");
      Intrinsics.checkNotNullParameter(modelForward, "modelForward");
      Intrinsics.checkNotNullParameter(mountAnchor, "mountAnchor");
      Intrinsics.checkNotNullParameter(anchors, "anchors");
      return new AircraftStoreView(
         id,
         name,
         category,
         item,
         model,
         texture,
         scale,
         capacity,
         guidedAirToAir,
         massKg,
         maxPerPylon,
         rackSpacing,
         fixedRackCount,
         guidanceMode,
         ammoItem,
         rackColumns,
         rackMassKg,
         modelForward,
         mountAnchor,
         anchors,
         rackAdapter,
         preferRackAdapter,
         selectionMassKg,
         nativePayloadModel,
         oneSided,
         rightModel,
         releaseAmmoId,
         helmetLimitDegrees,
         performanceStats
      );
   }

   // $VF: synthetic method
   public static AircraftStoreView copy$default(
      AircraftStoreView var0,
      String var1,
      String var2,
      String var3,
      ResourceLocation var4,
      ResourceLocation var5,
      ResourceLocation var6,
      double var7,
      Integer var9,
      boolean var10,
      double var11,
      int var13,
      Vec3 var14,
      Integer var15,
      String var16,
      ResourceLocation var17,
      Integer var18,
      double var19,
      String var21,
      Vec3 var22,
      AircraftStoreAttachment.Anchors var23,
      AircraftStoreAttachment.RackAdapter var24,
      boolean var25,
      Double var26,
      boolean var27,
      boolean var28,
      AircraftStoreAttachment.SideModel var29,
      String var30,
      Double var31,
      AircraftStorePerformance.Stats var32,
      int var33,
      Object var34
   ) {
      if ((var33 & 1) != 0) {
         var1 = var0.id;
      }

      if ((var33 & 2) != 0) {
         var2 = var0.name;
      }

      if ((var33 & 4) != 0) {
         var3 = var0.category;
      }

      if ((var33 & 8) != 0) {
         var4 = var0.item;
      }

      if ((var33 & 16) != 0) {
         var5 = var0.model;
      }

      if ((var33 & 32) != 0) {
         var6 = var0.texture;
      }

      if ((var33 & 64) != 0) {
         var7 = var0.scale;
      }

      if ((var33 & 128) != 0) {
         var9 = var0.capacity;
      }

      if ((var33 & 256) != 0) {
         var10 = var0.guidedAirToAir;
      }

      if ((var33 & 512) != 0) {
         var11 = var0.massKg;
      }

      if ((var33 & 1024) != 0) {
         var13 = var0.maxPerPylon;
      }

      if ((var33 & 2048) != 0) {
         var14 = var0.rackSpacing;
      }

      if ((var33 & 4096) != 0) {
         var15 = var0.fixedRackCount;
      }

      if ((var33 & 8192) != 0) {
         var16 = var0.guidanceMode;
      }

      if ((var33 & 16384) != 0) {
         var17 = var0.ammoItem;
      }

      if ((var33 & 32768) != 0) {
         var18 = var0.rackColumns;
      }

      if ((var33 & 65536) != 0) {
         var19 = var0.rackMassKg;
      }

      if ((var33 & 131072) != 0) {
         var21 = var0.modelForward;
      }

      if ((var33 & 262144) != 0) {
         var22 = var0.mountAnchor;
      }

      if ((var33 & 524288) != 0) {
         var23 = var0.anchors;
      }

      if ((var33 & 1048576) != 0) {
         var24 = var0.rackAdapter;
      }

      if ((var33 & 2097152) != 0) {
         var25 = var0.preferRackAdapter;
      }

      if ((var33 & 4194304) != 0) {
         var26 = var0.selectionMassKg;
      }

      if ((var33 & 8388608) != 0) {
         var27 = var0.nativePayloadModel;
      }

      if ((var33 & 16777216) != 0) {
         var28 = var0.oneSided;
      }

      if ((var33 & 33554432) != 0) {
         var29 = var0.rightModel;
      }

      if ((var33 & 67108864) != 0) {
         var30 = var0.releaseAmmoId;
      }

      if ((var33 & 134217728) != 0) {
         var31 = var0.helmetLimitDegrees;
      }

      if ((var33 & 268435456) != 0) {
         var32 = var0.performanceStats;
      }

      return var0.copy(
         var1,
         var2,
         var3,
         var4,
         var5,
         var6,
         var7,
         var9,
         var10,
         var11,
         var13,
         var14,
         var15,
         var16,
         var17,
         var18,
         var19,
         var21,
         var22,
         var23,
         var24,
         var25,
         var26,
         var27,
         var28,
         var29,
         var30,
         var31,
         var32
      );
   }

   @NotNull
   @Override
   public String toString() {
      return "AircraftStoreView(id="
         + this.id
         + ", name="
         + this.name
         + ", category="
         + this.category
         + ", item="
         + this.item
         + ", model="
         + this.model
         + ", texture="
         + this.texture
         + ", scale="
         + this.scale
         + ", capacity="
         + this.capacity
         + ", guidedAirToAir="
         + this.guidedAirToAir
         + ", massKg="
         + this.massKg
         + ", maxPerPylon="
         + this.maxPerPylon
         + ", rackSpacing="
         + this.rackSpacing
         + ", fixedRackCount="
         + this.fixedRackCount
         + ", guidanceMode="
         + this.guidanceMode
         + ", ammoItem="
         + this.ammoItem
         + ", rackColumns="
         + this.rackColumns
         + ", rackMassKg="
         + this.rackMassKg
         + ", modelForward="
         + this.modelForward
         + ", mountAnchor="
         + this.mountAnchor
         + ", anchors="
         + this.anchors
         + ", rackAdapter="
         + this.rackAdapter
         + ", preferRackAdapter="
         + this.preferRackAdapter
         + ", selectionMassKg="
         + this.selectionMassKg
         + ", nativePayloadModel="
         + this.nativePayloadModel
         + ", oneSided="
         + this.oneSided
         + ", rightModel="
         + this.rightModel
         + ", releaseAmmoId="
         + this.releaseAmmoId
         + ", helmetLimitDegrees="
         + this.helmetLimitDegrees
         + ", performanceStats="
         + this.performanceStats
         + ")";
   }

   @Override
   public int hashCode() {
      int result = this.id.hashCode();
      result = result * 31 + this.name.hashCode();
      result = result * 31 + this.category.hashCode();
      result = result * 31 + (this.item == null ? 0 : this.item.hashCode());
      result = result * 31 + (this.model == null ? 0 : this.model.hashCode());
      result = result * 31 + (this.texture == null ? 0 : this.texture.hashCode());
      result = result * 31 + Double.hashCode(this.scale);
      result = result * 31 + (this.capacity == null ? 0 : this.capacity.hashCode());
      result = result * 31 + Boolean.hashCode(this.guidedAirToAir);
      result = result * 31 + Double.hashCode(this.massKg);
      result = result * 31 + Integer.hashCode(this.maxPerPylon);
      result = result * 31 + this.rackSpacing.hashCode();
      result = result * 31 + (this.fixedRackCount == null ? 0 : this.fixedRackCount.hashCode());
      result = result * 31 + this.guidanceMode.hashCode();
      result = result * 31 + (this.ammoItem == null ? 0 : this.ammoItem.hashCode());
      result = result * 31 + (this.rackColumns == null ? 0 : this.rackColumns.hashCode());
      result = result * 31 + Double.hashCode(this.rackMassKg);
      result = result * 31 + this.modelForward.hashCode();
      result = result * 31 + this.mountAnchor.hashCode();
      result = result * 31 + this.anchors.hashCode();
      result = result * 31 + (this.rackAdapter == null ? 0 : this.rackAdapter.hashCode());
      result = result * 31 + Boolean.hashCode(this.preferRackAdapter);
      result = result * 31 + (this.selectionMassKg == null ? 0 : this.selectionMassKg.hashCode());
      result = result * 31 + Boolean.hashCode(this.nativePayloadModel);
      result = result * 31 + Boolean.hashCode(this.oneSided);
      result = result * 31 + (this.rightModel == null ? 0 : this.rightModel.hashCode());
      result = result * 31 + (this.releaseAmmoId == null ? 0 : this.releaseAmmoId.hashCode());
      result = result * 31 + (this.helmetLimitDegrees == null ? 0 : this.helmetLimitDegrees.hashCode());
      return result * 31 + (this.performanceStats == null ? 0 : this.performanceStats.hashCode());
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof AircraftStoreView var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.id, var2.id)) {
         return false;
      } else if (!Intrinsics.areEqual(this.name, var2.name)) {
         return false;
      } else if (!Intrinsics.areEqual(this.category, var2.category)) {
         return false;
      } else if (!Intrinsics.areEqual(this.item, var2.item)) {
         return false;
      } else if (!Intrinsics.areEqual(this.model, var2.model)) {
         return false;
      } else if (!Intrinsics.areEqual(this.texture, var2.texture)) {
         return false;
      } else if (Double.compare(this.scale, var2.scale) != 0) {
         return false;
      } else if (!Intrinsics.areEqual(this.capacity, var2.capacity)) {
         return false;
      } else if (this.guidedAirToAir != var2.guidedAirToAir) {
         return false;
      } else if (Double.compare(this.massKg, var2.massKg) != 0) {
         return false;
      } else if (this.maxPerPylon != var2.maxPerPylon) {
         return false;
      } else if (!Intrinsics.areEqual(this.rackSpacing, var2.rackSpacing)) {
         return false;
      } else if (!Intrinsics.areEqual(this.fixedRackCount, var2.fixedRackCount)) {
         return false;
      } else if (!Intrinsics.areEqual(this.guidanceMode, var2.guidanceMode)) {
         return false;
      } else if (!Intrinsics.areEqual(this.ammoItem, var2.ammoItem)) {
         return false;
      } else if (!Intrinsics.areEqual(this.rackColumns, var2.rackColumns)) {
         return false;
      } else if (Double.compare(this.rackMassKg, var2.rackMassKg) != 0) {
         return false;
      } else if (!Intrinsics.areEqual(this.modelForward, var2.modelForward)) {
         return false;
      } else if (!Intrinsics.areEqual(this.mountAnchor, var2.mountAnchor)) {
         return false;
      } else if (!Intrinsics.areEqual(this.anchors, var2.anchors)) {
         return false;
      } else if (!Intrinsics.areEqual(this.rackAdapter, var2.rackAdapter)) {
         return false;
      } else if (this.preferRackAdapter != var2.preferRackAdapter) {
         return false;
      } else if (!Intrinsics.areEqual(this.selectionMassKg, var2.selectionMassKg)) {
         return false;
      } else if (this.nativePayloadModel != var2.nativePayloadModel) {
         return false;
      } else if (this.oneSided != var2.oneSided) {
         return false;
      } else if (!Intrinsics.areEqual(this.rightModel, var2.rightModel)) {
         return false;
      } else if (!Intrinsics.areEqual(this.releaseAmmoId, var2.releaseAmmoId)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.helmetLimitDegrees, var2.helmetLimitDegrees)
            ? false
            : Intrinsics.areEqual(this.performanceStats, var2.performanceStats);
      }
   }
}
