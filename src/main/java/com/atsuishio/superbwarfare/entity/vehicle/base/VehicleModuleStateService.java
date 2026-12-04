package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleAdapter;
import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleDefinition;
import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleIds;
import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleState;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;
import java.util.Map.Entry;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleModuleStateService {
   @NotNull
   public static final VehicleModuleStateService.Companion Companion = new VehicleModuleStateService.Companion(null);
   @NotNull
   private final VehicleModuleStateAccess access;
   @NotNull
   private final LinkedHashMap<ResourceLocation, VehicleModuleStateService.StoredState> states;
   @Nullable
   private String snapshotCache;
   @NotNull
   public static final String MODULE_STATES_TAG = "SBWModuleStates";
   @NotNull
   public static final String MODULE_MAX_HEALTH_TAG = "MaxHealth";
   @NotNull
   public static final String MODULE_HEALTH_TAG = "Health";
   @NotNull
   public static final String MODULE_DESTROYED_TAG = "Destroyed";
   @NotNull
   private static final LinkedHashMap<ResourceLocation, VehicleModuleAdapter> LEGACY_MODULES;

   public VehicleModuleStateService(@NotNull VehicleModuleStateAccess access) {
      super();
      Intrinsics.checkNotNullParameter(access, "access");
      this.access = access;
      this.states = new LinkedHashMap<>();
   }

   @Nullable
   public final VehicleModuleDefinition getDefinition(@NotNull ResourceLocation id) {
      Intrinsics.checkNotNullParameter(id, "id");
      VehicleModuleDefinition var10000 = this.access.providedDefinition(id);
      if (var10000 != null) {
         VehicleModuleDefinition it = var10000;
         int $i$a$_let_VehicleModuleStateService$getDefinition$1 = 0;
         return it;
      } else {
         VehicleModuleAdapter adapter = LEGACY_MODULES.get(id);
         if (adapter != null) {
            return new VehicleModuleDefinition(id, this.maximum(this.access.legacyMaximum(adapter)), adapter);
         } else {
            VehicleModuleStateService.StoredState var7 = this.states.get(id);
            if (var7 != null) {
               VehicleModuleStateService.StoredState it = var7;
               int $i$a$_let_VehicleModuleStateService$getDefinition$2 = 0;
               var10000 = new VehicleModuleDefinition(id, this.maximum(it.getMaxHealth()), null, 4, null);
            } else {
               var10000 = null;
            }

            return var10000;
         }
      }
   }

   @Nullable
   public final VehicleModuleState getState(@NotNull ResourceLocation id) {
      Intrinsics.checkNotNullParameter(id, "id");
      this.ensureClientSnapshot();
      VehicleModuleDefinition var10000 = this.access.definition(id);
      if (var10000 == null) {
         return null;
      } else {
         VehicleModuleDefinition definition = var10000;
         if (definition.getAdapter() != VehicleModuleAdapter.GENERIC) {
            return this.legacyState(definition);
         } else {
            VehicleModuleStateService.StoredState stored = this.states.get(id);
            VehicleModuleState var5;
            if (stored == null) {
               float maxHealth = definition.getMaxHealth();
               var5 = new VehicleModuleState(id, maxHealth, maxHealth, false);
            } else {
               var5 = new VehicleModuleState(
                  id,
                  stored.getMaxHealth(),
                  RangesKt.coerceIn(stored.getHealth(), 0.0F, stored.getMaxHealth()),
                  stored.getDestroyed() || stored.getHealth() <= 0.0F
               );
            }

            return var5;
         }
      }
   }

   @NotNull
   public final List<VehicleModuleState> getStates() {
      this.ensureClientSnapshot();
      ArrayList result = new ArrayList(this.states.size() + LEGACY_MODULES.size());
      Set var10000 = LEGACY_MODULES.keySet();
      Intrinsics.checkNotNullExpressionValue(var10000, "<get-keys>(...)");
      Iterable $this$mapNotNullTo$iv = var10000;
      VehicleModuleStateAccess var3 = this.access;
      int $i$f$mapNotNullTo = 0;
      int $i$f$forEach = 0;

      for (Object element$iv$iv : $this$mapNotNullTo$iv) {
         int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv = 0;
         ResourceLocation p0 = (ResourceLocation)element$iv$iv;
         int $i$a$_mapNotNullTo_VehicleModuleStateService$getStates$1 = 0;
         VehicleModuleState var26 = var3.state(p0);
         if (var26 != null) {
            Object it$iv = var26;
            int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv = 0;
            result.add(it$iv);
         }
      }

      var10000 = this.states.keySet();
      Intrinsics.checkNotNullExpressionValue(var10000, "<get-keys>(...)");
      $this$mapNotNullTo$iv = var10000;
      var3 = this.access;
      $i$f$mapNotNullTo = 0;
      $i$f$forEach = 0;

      for (Object element$iv$ivx : $this$mapNotNullTo$iv) {
         int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv = 0;
         ResourceLocation p0 = (ResourceLocation)element$iv$ivx;
         int $i$a$_mapNotNullTo_VehicleModuleStateService$getStates$2 = 0;
         VehicleModuleState var28 = var3.state(p0);
         if (var28 != null) {
            Object it$iv = var28;
            int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv = 0;
            result.add(it$iv);
         }
      }

      return CollectionsKt.toList(result);
   }

   @Nullable
   public final VehicleModuleState damage(@NotNull ResourceLocation id, double damage) {
      Intrinsics.checkNotNullParameter(id, "id");
      VehicleModuleState var10000 = this.access.state(id);
      if (var10000 == null) {
         return null;
      } else {
         VehicleModuleState previous = var10000;
         if (!this.access.isClientSide() && !previous.getDestroyed()) {
            double boundedDamage = !Double.isInfinite(damage) && !Double.isNaN(damage) ? RangesKt.coerceAtLeast(damage, 0.0) : Double.MAX_VALUE;
            float nextHealth = (float)RangesKt.coerceAtLeast(previous.getHealth() - boundedDamage, 0.0);
            return this.access.setState(id, nextHealth, previous.getDestroyed() || nextHealth <= 0.0F);
         } else {
            return previous;
         }
      }
   }

   @Nullable
   public final VehicleModuleState setHealth(@NotNull ResourceLocation id, double health) {
      Intrinsics.checkNotNullParameter(id, "id");
      VehicleModuleState var10000 = this.access.state(id);
      if (var10000 == null) {
         return null;
      } else {
         VehicleModuleState previous = var10000;
         Float var7 = previous.getMaxHealth();
         float it = var7.floatValue();
         int $i$a$_takeIf_VehicleModuleStateService$setHealth$boundedHealth$1 = 0;
         boolean var14 = !Float.isInfinite(it) && !Float.isNaN(it) && it >= 0.0F;
         float boundedHealth = this.boundedHealth(health, (var14 ? var7 : null) != null ? var14 ? var7 : null : 1.0F);
         boolean destroyed = boundedHealth >= previous.getMaxHealth() ? false : previous.getDestroyed() || boundedHealth <= 0.0F;
         return this.access.setState(id, boundedHealth, destroyed);
      }
   }

   @Nullable
   public final VehicleModuleState setState(@NotNull ResourceLocation id, double health, boolean destroyed) {
      Intrinsics.checkNotNullParameter(id, "id");
      VehicleModuleDefinition var10000 = this.access.definition(id);
      if (var10000 == null) {
         return null;
      } else {
         VehicleModuleDefinition definition = var10000;
         VehicleModuleState var12 = this.access.state(id);
         if (var12 == null) {
            return null;
         } else {
            VehicleModuleState previous = var12;
            if (this.access.isClientSide()) {
               return previous;
            } else {
               float maxHealth = this.maximum(previous.getMaxHealth());
               float healthValue = this.boundedHealth(health, maxHealth);
               boolean effectiveDestroyed = healthValue <= 0.0F || destroyed && healthValue < maxHealth;
               if (definition.getAdapter() == VehicleModuleAdapter.GENERIC) {
                  this.states.put(id, new VehicleModuleStateService.StoredState(maxHealth, healthValue, effectiveDestroyed));
                  this.syncGenericStates();
               } else {
                  float rawMaximum = this.maximum(this.access.legacyMaximum(definition.getAdapter()));
                  float rawHealth = RangesKt.coerceIn(healthValue / this.maximum(definition.getMaxHealth()) * rawMaximum, 0.0F, rawMaximum);
                  this.access.writeLegacyState(definition.getAdapter(), rawHealth, effectiveDestroyed);
               }

               return this.access.state(id);
            }
         }
      }
   }

   public final void invalidateClientSnapshot() {
      this.snapshotCache = null;
   }

   public final void readAdditionalSaveData(@NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      this.states.clear();
      if (compound.contains("SBWModuleStates")) {
         CompoundTag savedStates = compound.getCompound("SBWModuleStates");

         for (String rawId : savedStates.getAllKeys()) {
            ResourceLocation var10000 = ResourceLocation.tryParse(rawId);
            if (var10000 != null) {
               float var28 = 0.0F;
               ResourceLocation id = var10000;
               CompoundTag tag = savedStates.getCompound(rawId);
               Float healthValue = tag.getFloat("MaxHealth");
               float it = healthValue.floatValue();
               int $i$a$_takeIf_VehicleModuleStateService$readAdditionalSaveData$maxHealth$1 = 0;
               Float var21 = !Float.isInfinite(it) && !Float.isNaN(it) && it > 0.0F ? healthValue : null;
               float var22;
               if (var21 != null) {
                  var22 = var21;
               } else {
                  VehicleModuleDefinition var23 = this.access.definition(id);
                  Float var24 = var23 != null ? var23.getMaxHealth() : null;
                  var22 = var24 != null ? var24 : 1.0F;
               }

               float maxHealth;
               float storedHealth;
               label104: {
                  Float current = var22;
                  float itx = current.floatValue();
                  int $i$a$_takeIf_VehicleModuleStateService$readAdditionalSaveData$maxHealth$2 = 0;
                  Float var25 = !Float.isInfinite(itx) && !Float.isNaN(itx) && itx > 0.0F ? current : null;
                  maxHealth = var25 != null ? var25 : 1.0F;
                  storedHealth = this.boundedHealth(tag.getFloat("Health"), maxHealth);
                  VehicleModuleDefinition var26 = this.access.definition(id);
                  if (var26 != null) {
                     Float var13 = var26.getMaxHealth();
                     float itxx = var13.floatValue();
                     int $i$a$_takeIf_VehicleModuleStateService$readAdditionalSaveData$current$1 = 0;
                     Float var27 = !Float.isInfinite(itxx) && !Float.isNaN(itxx) && itxx > 0.0F ? var13 : null;
                     if (var27 != null) {
                        var28 = var27;
                        break label104;
                     }
                  }

                  var28 = maxHealth;
               }

               float current = var28;
               float healthValuex = current != maxHealth ? storedHealth / maxHealth * current : storedHealth;
               this.states.put(id, new VehicleModuleStateService.StoredState(current, healthValuex, tag.getBoolean("Destroyed") || healthValuex <= 0.0F));
            }
         }
      }

      this.syncGenericStates();
   }

   public final void writeAdditionalSaveData(@NotNull CompoundTag compound) {
      Intrinsics.checkNotNullParameter(compound, "compound");
      if (!this.states.isEmpty()) {
         CompoundTag savedStates = new CompoundTag();

         for (Entry var4 : (java.util.Set<Entry>)(java.util.Set)this.states.entrySet()) {
            ResourceLocation id = (ResourceLocation)var4.getKey();
            VehicleModuleStateService.StoredState state = (VehicleModuleStateService.StoredState)var4.getValue();
            if (!(state.getHealth() >= state.getMaxHealth()) || state.getDestroyed()) {
               CompoundTag tag = new CompoundTag();
               tag.putFloat("MaxHealth", state.getMaxHealth());
               tag.putFloat("Health", state.getHealth());
               tag.putBoolean("Destroyed", state.getDestroyed());
               savedStates.put(id.toString(), (Tag)tag);
            }
         }

         if (!savedStates.isEmpty()) {
            compound.put("SBWModuleStates", (Tag)savedStates);
         }
      }
   }

   private final VehicleModuleState legacyState(VehicleModuleDefinition definition) {
      LegacyVehicleModuleState raw = this.access.legacyState(definition.getAdapter());
      float rawMaximum = this.maximum(this.access.legacyMaximum(definition.getAdapter()));
      float logicalMaximum = definition.getMaxHealth();
      float logicalHealth = RangesKt.coerceIn(this.boundedHealth(raw.getHealth(), rawMaximum) / rawMaximum * logicalMaximum, 0.0F, logicalMaximum);
      return new VehicleModuleState(definition.getId(), logicalMaximum, logicalHealth, raw.getDestroyed() || logicalHealth <= 0.0F);
   }

   private final void ensureClientSnapshot() {
      if (this.access.isClientSide()) {
         String payload = this.access.snapshot();
         if (!Intrinsics.areEqual(this.snapshotCache, payload)) {
            this.states.clear();
            if (!StringsKt.isBlank(payload)) {
               CharSequence var10000 = payload;
               char[] encoded = new char[]{';'};

               for (String encodedx : StringsKt.split$default(var10000, encoded, false, 0, 6, null)) {
                  var10000 = encodedx;
                  char[] id = new char[]{','};
                  List fields = StringsKt.split$default(var10000, id, false, 4, 2, null);
                  if (fields.size() == 4) {
                     ResourceLocation var19 = ResourceLocation.tryParse((String)fields.get(0));
                     if (var19 != null) {
                        ResourceLocation idx = var19;
                        Float var20 = StringsKt.toFloatOrNull((String)fields.get(1));
                        if (var20 != null) {
                           Float var9 = var20;
                           float it = var9.floatValue();
                           int $i$a$_takeIf_VehicleModuleStateService$ensureClientSnapshot$maxHealth$1 = 0;
                           Float var21 = !Float.isInfinite(it) && !Float.isNaN(it) && it > 0.0F ? var9 : null;
                           if (var21 != null) {
                              float maxHealth = var21;
                              Float var8 = StringsKt.toFloatOrNull((String)fields.get(2));
                              if (var8 != null) {
                                 float itx = var8.floatValue();
                                 int $i$a$_takeIf_VehicleModuleStateService$ensureClientSnapshot$healthValue$1 = 0;
                                 var9 = !Float.isInfinite(itx) && !Float.isNaN(itx) ? var8 : null;
                                 if (var9 != null) {
                                    float healthValue = RangesKt.coerceIn(var9, 0.0F, maxHealth);
                                    this.states
                                       .put(
                                          idx,
                                          new VehicleModuleStateService.StoredState(
                                             maxHealth, healthValue, Intrinsics.areEqual(fields.get(3), "1") || healthValue <= 0.0F
                                          )
                                       );
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }

            this.snapshotCache = payload;
         }
      }
   }

   private final void syncGenericStates() {
      if (!this.access.isClientSide()) {
         Set var10000 = this.states.entrySet();
         Intrinsics.checkNotNullExpressionValue(var10000, "<get-entries>(...)");
         Iterable $this$sortedBy$iv = var10000;
         int $i$f$sortedBy = 0;
         String payload = CollectionsKt.joinToString$default(
            CollectionsKt.sortedWith($this$sortedBy$iv, new VehicleModuleStateService$syncGenericStates$$inlined$sortedBy$1()),
            ";",
            null,
            null,
            0,
            null,
            VehicleModuleStateService::syncGenericStates$lambda$10,
            30,
            null
         );
         this.snapshotCache = payload;
         this.access.publishSnapshot(payload);
      }
   }

   private final float maximum(float value) {
      return !Float.isInfinite(value) && !Float.isNaN(value) ? RangesKt.coerceAtLeast(value, 1.0F) : 1.0F;
   }

   private final float boundedHealth(double value, float maximum) {
      return !Double.isInfinite(value) && !Double.isNaN(value) ? (float)RangesKt.coerceIn(value, 0.0, maximum) : 0.0F;
   }

   private static final CharSequence syncGenericStates$lambda$10(Entry var0) {
      Intrinsics.checkNotNullParameter(var0, "<destruct>");
      Object var10000 = var0.getKey();
      Intrinsics.checkNotNullExpressionValue(var10000, "component1(...)");
      ResourceLocation id = (ResourceLocation)var10000;
      var10000 = var0.getValue();
      Intrinsics.checkNotNullExpressionValue(var10000, "component2(...)");
      VehicleModuleStateService.StoredState state = (VehicleModuleStateService.StoredState)var10000;
      return id + "," + state.getMaxHealth() + "," + state.getHealth() + "," + (state.getDestroyed() ? 1 : 0);
   }

   static {
      Pair[] var0 = new Pair[]{
         TuplesKt.to(VehicleModuleIds.TURRET, VehicleModuleAdapter.LEGACY_TURRET),
         TuplesKt.to(VehicleModuleIds.RUNNING_GEAR_LEFT, VehicleModuleAdapter.LEGACY_RUNNING_GEAR_LEFT),
         TuplesKt.to(VehicleModuleIds.RUNNING_GEAR_RIGHT, VehicleModuleAdapter.LEGACY_RUNNING_GEAR_RIGHT),
         TuplesKt.to(VehicleModuleIds.ENGINE_MAIN, VehicleModuleAdapter.LEGACY_ENGINE_MAIN),
         TuplesKt.to(VehicleModuleIds.ENGINE_SUB, VehicleModuleAdapter.LEGACY_ENGINE_SUB)
      };
      LEGACY_MODULES = MapsKt.linkedMapOf(var0);
   }

      public static final class Companion {
      private Companion() {
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      private static final class StoredState {
      private final float maxHealth;
      private final float health;
      private final boolean destroyed;

      public StoredState(float maxHealth, float health, boolean destroyed) {
         this.maxHealth = maxHealth;
         this.health = health;
         this.destroyed = destroyed;
      }

      public final float getMaxHealth() {
         return this.maxHealth;
      }

      public final float getHealth() {
         return this.health;
      }

      public final boolean getDestroyed() {
         return this.destroyed;
      }

      public final float component1() {
         return this.maxHealth;
      }

      public final float component2() {
         return this.health;
      }

      public final boolean component3() {
         return this.destroyed;
      }

      @NotNull
      public final VehicleModuleStateService.StoredState copy(float maxHealth, float health, boolean destroyed) {
         return new VehicleModuleStateService.StoredState(maxHealth, health, destroyed);
      }

      // $VF: synthetic method
      public static VehicleModuleStateService.StoredState copy$default(
         VehicleModuleStateService.StoredState var0, float var1, float var2, boolean var3, int var4, Object var5
      ) {
         if ((var4 & 1) != 0) {
            var1 = var0.maxHealth;
         }

         if ((var4 & 2) != 0) {
            var2 = var0.health;
         }

         if ((var4 & 4) != 0) {
            var3 = var0.destroyed;
         }

         return var0.copy(var1, var2, var3);
      }

      @NotNull
      @Override
      public String toString() {
         return "StoredState(maxHealth=" + this.maxHealth + ", health=" + this.health + ", destroyed=" + this.destroyed + ")";
      }

      @Override
      public int hashCode() {
         int result = Float.hashCode(this.maxHealth);
         result = result * 31 + Float.hashCode(this.health);
         return result * 31 + Boolean.hashCode(this.destroyed);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof VehicleModuleStateService.StoredState var2)) {
            return false;
         } else if (Float.compare(this.maxHealth, var2.maxHealth) != 0) {
            return false;
         } else {
            return Float.compare(this.health, var2.health) != 0 ? false : this.destroyed == var2.destroyed;
         }
      }
   }
}
