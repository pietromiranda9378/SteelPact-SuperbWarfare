package com.atsuishio.superbwarfare.data.gun;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.data.DeserializeFromString;
import com.atsuishio.superbwarfare.data.ModColor;
import com.atsuishio.superbwarfare.data.ObjectToList;
import com.atsuishio.superbwarfare.data.PMC;
import com.atsuishio.superbwarfare.data.Prop;
import com.atsuishio.superbwarfare.data.StringToObject;
import com.atsuishio.superbwarfare.init.ModPerks;
import com.atsuishio.superbwarfare.perk.Perk;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.Map.Entry;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KMutableProperty1;
import kotlin.text.StringsKt;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.RegistryManager;
import org.jetbrains.annotations.NotNull;

public final class GunProp<T, R> extends Prop<GunData, DefaultGunData, T, R, GunProp<T, R>> {
   @NotNull
   public static final GunProp.Companion Companion = new GunProp.Companion(null);
   @NotNull
   private static final List<GunProp<?, ?>> entries = new ArrayList<>();
   @JvmField
   @NotNull
   public static final GunProp<Integer, Integer> MAX_DURABILITY;
   @JvmField
   @NotNull
   public static final GunProp<Integer, Integer> DURABILITY_PER_SHOOT;
   @JvmField
   @NotNull
   public static final GunProp<Integer, Integer> MAX_ENERGY;
   @JvmField
   @NotNull
   public static final GunProp<Integer, Integer> MAX_RECEIVE_ENERGY;
   @JvmField
   @NotNull
   public static final GunProp<Integer, Integer> MAX_EXTRACT_ENERGY;
   @JvmField
   @NotNull
   public static final GunProp<Double, Double> RECOIL_X;
   @JvmField
   @NotNull
   public static final GunProp<Double, Double> RECOIL_Y;
   @JvmField
   @NotNull
   public static final GunProp<Double, Double> RECOIL;
   @JvmField
   @NotNull
   public static final GunProp<Integer, Integer> RECOIL_TIME;
   @JvmField
   @NotNull
   public static final GunProp<Float, Float> RECOIL_FORCE;
   @JvmField
   @NotNull
   public static final GunProp<Vec3, Vec3> SHOOT_SHAKE;
   @JvmField
   @NotNull
   public static final GunProp<Double, Double> SPREAD;
   @JvmField
   @NotNull
   public static final GunProp<String, String> SIMULTANEOUS_FIRE_GROUP;
   @JvmField
   @NotNull
   public static final GunProp<Double, Double> SIMULTANEOUS_FIRE_SPREAD_MULTIPLIER;
   @JvmField
   @NotNull
   public static final GunProp<Double, Double> DAMAGE;
   @JvmField
   @NotNull
   public static final GunProp<Double, Double> HEADSHOT;
   @JvmField
   @NotNull
   public static final GunProp<Double, Double> VELOCITY;
   @JvmField
   @NotNull
   public static final GunProp<Double, Double> MELEE_DAMAGE;
   @JvmField
   @NotNull
   public static final GunProp<Integer, Integer> MELEE_DURATION;
   @JvmField
   @NotNull
   public static final GunProp<Double, Double> MELEE_RANGE;
   @JvmField
   @NotNull
   public static final GunProp<Integer, Integer> MELEE_ANGLE;
   @JvmField
   @NotNull
   public static final GunProp<Double, Double> ZOOM_SPREAD_RATE;
   @JvmField
   @NotNull
   public static final GunProp<Integer, Integer> SEEK_TIME;
   @JvmField
   @NotNull
   public static final GunProp<Double, Double> SEEK_ANGLE;
   @JvmField
   @NotNull
   public static final GunProp<Double, Double> SEEK_RANGE;
   @JvmField
   @NotNull
   public static final GunProp<Double, Double> MAX_GUIDED_RANGE;
   @JvmField
   @NotNull
   public static final GunProp<Boolean, Boolean> CAN_GUIDED_BY_RADAR;
   @JvmField
   @NotNull
   public static final GunProp<Boolean, Boolean> AFFECTED_BY_STEALTH_TARGET;
   @JvmField
   @NotNull
   public static final GunProp<Double, Double> MIN_TARGET_HEIGHT;
   @JvmField
   @NotNull
   public static final GunProp<Double, Double> MAX_TARGET_HEIGHT;
   @JvmField
   @NotNull
   public static final GunProp<Integer, Integer> RANGE;
   @JvmField
   @NotNull
   public static final GunProp<Integer, Integer> MELEE_DAMAGE_TIME;
   @JvmField
   @NotNull
   public static final GunProp<StringToObject<ProjectileInfo>, ProjectileInfo> PROJECTILE;
   @JvmField
   @NotNull
   public static final GunProp<ProjectileBeltProfile, ProjectileBeltProfile> PROJECTILE_BELT;
   @JvmField
   @NotNull
   public static final GunProp<ObjectToList<StringToObject<AmmoConsumer>>, List<AmmoConsumer>> PROJECTILE_BELT_AMMO_TYPE;
   @JvmField
   @NotNull
   public static final GunProp<Boolean, Boolean> REQUIRES_RETRACTED_LANDING_GEAR;
   @JvmField
   @NotNull
   public static final GunProp<NominalBallisticsDescriptor, NominalBallisticsDescriptor> NOMINAL_BALLISTICS;
   @JvmField
   @NotNull
   public static final GunProp<Integer, Integer> AMMO_COST_PER_SHOOT;
   @JvmField
   @NotNull
   public static final GunProp<Integer, Integer> PROJECTILE_AMOUNT;
   @JvmField
   @NotNull
   public static final GunProp<Double, Double> WEIGHT;
   @JvmField
   @NotNull
   public static final GunProp<String, String> DEFAULT_FIRE_MODE;
   @JvmField
   @NotNull
   public static final GunProp<ObjectToList<StringToObject<FireModeInfo>>, List<FireModeInfo>> AVAILABLE_FIRE_MODES;
   @JvmField
   @NotNull
   public static final GunProp<Integer, Integer> MAGAZINE;
   @JvmField
   @NotNull
   public static final GunProp<Set<ReloadType>, Set<ReloadType>> RELOAD_TYPES;
   @JvmField
   @NotNull
   public static final GunProp<SeekType, SeekType> SEEK_TYPE;
   @JvmField
   @NotNull
   public static final GunProp<GunType, GunType> GUN_TYPE;
   @JvmField
   @NotNull
   public static final GunProp<Boolean, Boolean> AUTO_RELOAD;
   @JvmField
   @NotNull
   public static final GunProp<Boolean, Boolean> WITHDRAW_AMMO_WHEN_CHANGE_SLOT;
   @JvmField
   @NotNull
   public static final GunProp<Boolean, Boolean> ZOOM_RELOAD;
   @JvmField
   @NotNull
   public static final GunProp<Boolean, Boolean> CLEAR_HOLD_PROGRESS_AFTER_SHOOT;
   @JvmField
   @NotNull
   public static final GunProp<Double, Double> DEFAULT_ZOOM;
   @JvmField
   @NotNull
   public static final GunProp<Integer, Integer> BURST_AMOUNT;
   @JvmField
   @NotNull
   public static final GunProp<Double, Double> BYPASSES_ARMOR;
   @JvmField
   @NotNull
   public static final GunProp<ObjectToList<StringToObject<AmmoConsumer>>, List<AmmoConsumer>> AMMO_CONSUMER;
   @JvmField
   @NotNull
   public static final GunProp<Boolean, Boolean> BELT_FED;
   @JvmField
   @NotNull
   public static final GunProp<Integer, Integer> NORMAL_RELOAD_TIME;
   @JvmField
   @NotNull
   public static final GunProp<Integer, Integer> EMPTY_RELOAD_TIME;
   @JvmField
   @NotNull
   public static final GunProp<Integer, Integer> BOLT_ACTION_TIME;
   @JvmField
   @NotNull
   public static final GunProp<Integer, Integer> PREPARE_TIME;
   @JvmField
   @NotNull
   public static final GunProp<Integer, Integer> PREPARE_LOAD_TIME;
   @JvmField
   @NotNull
   public static final GunProp<Integer, Integer> PREPARE_AMMO_LOAD_TIME;
   @JvmField
   @NotNull
   public static final GunProp<Integer, Integer> PREPARE_EMPTY_TIME;
   @JvmField
   @NotNull
   public static final GunProp<Integer, Integer> ITERATIVE_TIME;
   @JvmField
   @NotNull
   public static final GunProp<Integer, Integer> ITERATIVE_AMMO_LOAD_TIME;
   @JvmField
   @NotNull
   public static final GunProp<Integer, Integer> ITERATIVE_LOAD_AMOUNT;
   @JvmField
   @NotNull
   public static final GunProp<Integer, Integer> FINISH_TIME;
   @JvmField
   @NotNull
   public static final GunProp<Integer, Integer> BURST_COOLDOWN;
   @JvmField
   @NotNull
   public static final GunProp<Double, Double> SOUND_RADIUS;
   @JvmField
   @NotNull
   public static final GunProp<Integer, Integer> RPM;
   @JvmField
   @NotNull
   public static final GunProp<Double, Double> EXPLOSION_DAMAGE;
   @JvmField
   @NotNull
   public static final GunProp<Double, Double> EXPLOSION_RADIUS;
   @JvmField
   @NotNull
   public static final GunProp<Double, Double> TNT_EQUIVALENT_KG;
   @JvmField
   @NotNull
   public static final GunProp<Double, Double> GRAVITY;
   @JvmField
   @NotNull
   public static final GunProp<Integer, Integer> SHOOT_DELAY;
   @JvmField
   @NotNull
   public static final GunProp<Boolean, Boolean> OVERHEAT_ENABLED;
   @JvmField
   @NotNull
   public static final GunProp<Double, Double> VEHICLE_DIRECT_DAMAGE_SCALE;
   @JvmField
   @NotNull
   public static final GunProp<Double, Double> HEAT_PER_SHOOT;
   @JvmField
   @NotNull
   public static final GunProp<Double, Double> NATURAL_COOLDOWN;
   @JvmField
   @NotNull
   public static final GunProp<Double, Double> IN_WATER_COOLDOWN_RATE;
   @JvmField
   @NotNull
   public static final GunProp<Double, Double> IN_SNOW_COOLDOWN_RATE;
   @JvmField
   @NotNull
   public static final GunProp<Double, Double> IN_FIRE_COOLDOWN_RATE;
   @JvmField
   @NotNull
   public static final GunProp<Double, Double> IN_LAVA_COOLDOWN_RATE;
   @JvmField
   @NotNull
   public static final GunProp<ObjectToList<String>, List<Perk>> AVAILABLE_PERKS;
   @JvmField
   @NotNull
   public static final GunProp<ResourceLocation, ResourceLocation> ICON;
   @JvmField
   @NotNull
   public static final GunProp<String, String> CROSSHAIR;
   @JvmField
   @NotNull
   public static final GunProp<String, String> CROSSHAIR_ZOOMING;
   @JvmField
   @NotNull
   public static final GunProp<ModColor, ModColor> CROSSHAIR_COLOR;
   @JvmField
   @NotNull
   public static final GunProp<String, String> NAME;
   @JvmField
   @NotNull
   public static final GunProp<ShootPos, ShootPos> SHOOT_POS;
   @JvmField
   @NotNull
   public static final GunProp<SeekWeaponInfo, SeekWeaponInfo> SEEK_WEAPON_INFO;
   @JvmField
   @NotNull
   public static final GunProp<SoundInfo, SoundInfo> SOUND_INFO;
   @JvmField
   @NotNull
   public static final GunProp<Integer, Integer> SHOOT_ANIMATION_TIME;
   @JvmField
   @NotNull
   public static final GunProp<Integer, Integer> SPREAD_AMOUNT;
   @JvmField
   @NotNull
   public static final GunProp<Integer, Integer> SPREAD_ANGLE;
   @JvmField
   @NotNull
   public static final GunProp<Boolean, Boolean> ADD_SHOOTER_DELTA_MOVEMENT;
   @JvmField
   @NotNull
   public static final GunProp<String, String> SHELL_TYPE;
   @JvmField
   @NotNull
   public static final GunProp<Integer, Integer> PROJECTILE_LIFE;
   @JvmField
   @NotNull
   public static final GunProp<Double, Double> PROXIMITY_FUZE_RADIUS;
   @JvmField
   @NotNull
   public static final GunProp<Double, Double> PROXIMITY_ARM_DISTANCE;
   @JvmField
   @NotNull
   public static final GunProp<Integer, Integer> AP_DURABILITY;

   public GunProp(@NotNull KMutableProperty1<DefaultGunData, T> prop, @NotNull Function1<? super T, ? extends R> transform) {
      Intrinsics.checkNotNullParameter(prop, "prop");
      Intrinsics.checkNotNullParameter(transform, "transform");
      super(prop, transform);
   }

   @NotNull
   @Override
   public String toString() {
      return "GunProp[" + this.getSerializationName() + "]";
   }

   private static final ProjectileInfo PROJECTILE$lambda$0(StringToObject it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return (ProjectileInfo)it.value;
   }

   private static final List PROJECTILE_BELT_AMMO_TYPE$lambda$3(ObjectToList it) {
      Intrinsics.checkNotNullParameter(it, "it");
      Iterable $this$map$iv = it.list;
      int $i$f$map = 0;
      var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
      int $i$f$mapTo = 0;

      for (Object item$iv$iv : $this$map$iv) {
         StringToObject l = (StringToObject)item$iv$iv;
         int $i$a$-map-GunProp$Companion$PROJECTILE_BELT_AMMO_TYPE$2$1 = 0;
         DeserializeFromString var10 = l.value;
         AmmoConsumer consumer = (AmmoConsumer)var10;
         int $i$a$-also-GunProp$Companion$PROJECTILE_BELT_AMMO_TYPE$2$1$1 = 0;
         consumer.init();
         destination$iv$iv.add((AmmoConsumer)var10);
      }

      return (List)destination$iv$iv;
   }

   private static final String DEFAULT_FIRE_MODE$lambda$5(String it) {
      Intrinsics.checkNotNullParameter(it, "it");
      CharSequence var1 = it;
      Object var10000;
      if (var1.length() == 0) {
         int $i$a$-ifEmpty-GunProp$Companion$DEFAULT_FIRE_MODE$2$1 = 0;
         var10000 = FireMode.SEMI.getTypeName();
      } else {
         var10000 = var1;
      }

      return (String)var10000;
   }

   private static final List AVAILABLE_FIRE_MODES$lambda$7(ObjectToList it) {
      Intrinsics.checkNotNullParameter(it, "it");
      Iterable $this$map$iv = it.list;
      int $i$f$map = 0;
      var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
      int $i$f$mapTo = 0;

      for (Object item$iv$iv : $this$map$iv) {
         StringToObject l = (StringToObject)item$iv$iv;
         int $i$a$-map-GunProp$Companion$AVAILABLE_FIRE_MODES$2$1 = 0;
         destination$iv$iv.add((T)((FireModeInfo)l.value));
      }

      return (List)destination$iv$iv;
   }

   private static final Set RELOAD_TYPES$lambda$8(Set it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return it;
   }

   private static final SeekType SEEK_TYPE$lambda$9(SeekType it) {
      SeekType var10000 = it;
      if (it == null) {
         var10000 = SeekType.NONE;
      }

      return var10000;
   }

   private static final GunType GUN_TYPE$lambda$10(GunType it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return it;
   }

   private static final List AMMO_CONSUMER$lambda$13(ObjectToList it) {
      Intrinsics.checkNotNullParameter(it, "it");
      Iterable $this$map$iv = it.list;
      int $i$f$map = 0;
      var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
      int $i$f$mapTo = 0;

      for (Object item$iv$iv : $this$map$iv) {
         StringToObject l = (StringToObject)item$iv$iv;
         int $i$a$-map-GunProp$Companion$AMMO_CONSUMER$2$1 = 0;
         DeserializeFromString var10 = l.value;
         AmmoConsumer consumer = (AmmoConsumer)var10;
         int $i$a$-also-GunProp$Companion$AMMO_CONSUMER$2$1$1 = 0;
         consumer.init();
         destination$iv$iv.add((AmmoConsumer)var10);
      }

      return (List)destination$iv$iv;
   }

   private static final int AVAILABLE_PERKS$lambda$21$lambda$15(String s1, String s2) {
      GunData.Companion var10000 = GunData.Companion;
      Intrinsics.checkNotNull(s1);
      int p1 = var10000.getPerkPriority(s1);
      var10000 = GunData.Companion;
      Intrinsics.checkNotNull(s2);
      int p2 = var10000.getPerkPriority(s2);
      return p1 != p2 ? Intrinsics.compare(p1, p2) : s1.compareTo(s2);
   }

   private static final int AVAILABLE_PERKS$lambda$21$lambda$16(Function2 $tmp0, Object p0, Object p1) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return ((Number)$tmp0.invoke(p0, p1)).intValue();
   }

   private static final List AVAILABLE_PERKS$lambda$21(ObjectToList it) {
      Intrinsics.checkNotNullParameter(it, "it");
      List availablePerks = new ArrayList();
      var sortedNames = it.list;
      if (sortedNames.isEmpty()) {
         int $i$a$-ifEmpty-GunProp$Companion$AVAILABLE_PERKS$2$perkNames$1 = 0;
         return availablePerks;
      } else {
         List perkNames = (List)sortedNames;
         List sortedNamesx = CollectionsKt.sortedWith(CollectionsKt.distinct(perkNames), GunProp::AVAILABLE_PERKS$lambda$21$lambda$16);
         Set var10000 = RegistryManager.ACTIVE.getRegistry(ModPerks.PERK_KEY).getEntries();
         Intrinsics.checkNotNullExpressionValue(var10000, "getEntries(...)");
         Set perks = var10000;
         Iterable $this$mapNotNull$iv = perks;
         int $i$f$mapNotNull = 0;
         var destination$iv$iv = new ArrayList();
         int $i$f$mapNotNullTo = 0;
         int $i$f$forEach = 0;

         for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
            int $i$a$-forEach-CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
            Entry obj = (Entry)element$iv$iv$iv;
            int $i$a$-mapNotNull-GunProp$Companion$AVAILABLE_PERKS$2$perkValues$1 = 0;
            Perk var50 = obj != null ? (Perk)obj.getValue() : null;
            if (var50 != null) {
               Object it$iv$iv = var50;
               int $i$a$-let-CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
               destination$iv$iv.add(it$iv$iv);
            }
         }

         List perkValues = (List)destination$iv$iv;
         Iterable $this$mapNotNull$ivx = perks;
         int $i$f$mapNotNullx = 0;
         var destination$iv$ivx = new ArrayList();
         int $i$f$mapNotNullTox = 0;
         int $i$f$forEachx = 0;

         for (Object element$iv$iv$ivx : $this$mapNotNull$ivx) {
            label103: {
               int $i$a$-forEach-CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
               Entry perk = (Entry)element$iv$iv$ivx;
               int $i$a$-mapNotNull-GunProp$Companion$AVAILABLE_PERKS$2$perkKeys$1 = 0;
               if (perk != null) {
                  ResourceKey var51 = (ResourceKey)perk.getKey();
                  if (var51 != null) {
                     var52 = var51.location();
                     break label103;
                  }
               }

               var52 = null;
            }

            String var53 = String.valueOf(var52);
            if (var53 != null) {
               Object it$iv$iv = var53;
               int $i$a$-let-CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
               destination$iv$ivx.add(it$iv$iv);
            }
         }

         List perkKeys = (List)destination$iv$ivx;

         for (String name : sortedNamesx) {
            if (StringsKt.startsWith$default(name, "@", false, 2, null)) {
               label83: {
                  String var55 = name.substring(1);
                  Intrinsics.checkNotNullExpressionValue(var55, "substring(...)");
                  String var34 = var55;
                  switch (var34.hashCode()) {
                     case 2044654:
                        if (var34.equals("Ammo")) {
                           var56 = Perk.Type.AMMO;
                           break label83;
                        }
                        break;
                     case 1930675747:
                        if (var34.equals("Functional")) {
                           var56 = Perk.Type.FUNCTIONAL;
                           break label83;
                        }
                        break;
                     case 2039707535:
                        if (var34.equals("Damage")) {
                           var56 = Perk.Type.DAMAGE;
                           break label83;
                        }
                  }

                  var56 = null;
               }

               Perk.Type var31 = var56;
               if (var31 != null) {
                  Perk.Type type = var31;
                  $i$f$forEach = 0;
                  Iterable var38 = perkValues;
                  int $i$f$filter = 0;
                  var destination$iv$ivxx = new ArrayList();
                  int $i$f$filterTo = 0;

                  for (Object element$iv$iv : var38) {
                     Perk perk = (Perk)element$iv$iv;
                     int $i$a$-filter-GunProp$Companion$AVAILABLE_PERKS$2$1$1 = 0;
                     if (perk.getType() == type) {
                        destination$iv$ivxx.add(element$iv$iv);
                     }
                  }

                  availablePerks.addAll((Collection & List)destination$iv$ivxx);
               }
            } else if (StringsKt.startsWith$default(name, "!", false, 2, null)) {
               String var54 = name.substring(1);
               Intrinsics.checkNotNullExpressionValue(var54, "substring(...)");
               String n = var54;
               $i$f$mapNotNullTo = perkKeys.indexOf(n);
               if ($i$f$mapNotNullTo != -1) {
                  availablePerks.remove(perkValues.get($i$f$mapNotNullTo));
               } else {
                  Mod.LOGGER.info("Perk {} not found", n);
               }
            } else {
               int index = perkKeys.indexOf(name);
               if (index != -1) {
                  availablePerks.add(perkValues.get(index));
               } else {
                  Mod.LOGGER.info("Perk {} not found", name);
               }
            }
         }

         return CollectionsKt.toList(availablePerks);
      }
   }

   private static final ResourceLocation ICON$lambda$22(ResourceLocation it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return it;
   }

   private static final String CROSSHAIR$lambda$24(String it) {
      Intrinsics.checkNotNullParameter(it, "it");
      CharSequence var1 = it;
      Object var10000;
      if (var1.length() == 0) {
         int $i$a$-ifEmpty-GunProp$Companion$CROSSHAIR$2$1 = 0;
         var10000 = "@GunDefault";
      } else {
         var10000 = var1;
      }

      return (String)var10000;
   }

   private static final String CROSSHAIR_ZOOMING$lambda$26(String it) {
      Intrinsics.checkNotNullParameter(it, "it");
      CharSequence var1 = it;
      Object var10000;
      if (var1.length() == 0) {
         int $i$a$-ifEmpty-GunProp$Companion$CROSSHAIR_ZOOMING$2$1 = 0;
         var10000 = "@Empty";
      } else {
         var10000 = var1;
      }

      return (String)var10000;
   }

   private static final ModColor CROSSHAIR_COLOR$lambda$27(ModColor it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return it;
   }

   private static final ShootPos SHOOT_POS$lambda$28(ShootPos it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return it;
   }

   private static final SoundInfo SOUND_INFO$lambda$29(SoundInfo it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return it;
   }

   static {
      GunProp.Companion this_$iv = Companion;
      KMutableProperty1 prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      int $i$f$plainProp = 0;
      GunProp $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$1.INSTANCE);
      int $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      MAX_DURABILITY = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$2.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      DURABILITY_PER_SHOOT = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$3.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      MAX_ENERGY = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$4.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      MAX_RECEIVE_ENERGY = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$5.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      MAX_EXTRACT_ENERGY = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$6.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      RECOIL_X = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$7.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      RECOIL_Y = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$8.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      RECOIL = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$9.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      RECOIL_TIME = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$10.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      RECOIL_FORCE = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$11.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      SHOOT_SHAKE = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$12.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      SPREAD = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$13.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      SIMULTANEOUS_FIRE_GROUP = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$14.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      SIMULTANEOUS_FIRE_SPREAD_MULTIPLIER = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$15.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      DAMAGE = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$16.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      HEADSHOT = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$17.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      VELOCITY = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$18.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      MELEE_DAMAGE = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$19.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      MELEE_DURATION = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$20.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      MELEE_RANGE = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$21.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      MELEE_ANGLE = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$22.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      ZOOM_SPREAD_RATE = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$23.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      SEEK_TIME = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$24.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      SEEK_ANGLE = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$25.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      SEEK_RANGE = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$26.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      MAX_GUIDED_RANGE = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$27.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      CAN_GUIDED_BY_RADAR = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$28.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      AFFECTED_BY_STEALTH_TARGET = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$29.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      MIN_TARGET_HEIGHT = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$30.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      MAX_TARGET_HEIGHT = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$31.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      RANGE = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$32.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      MELEE_DAMAGE_TIME = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      Function1 transform$iv = GunProp::PROJECTILE$lambda$0;
      int $i$f$complexPropx = 0;
      GunProp it$iv = new GunProp(prop$iv, transform$iv);
      int $i$a$-also-GunProp$Companion$complexProp$1$iv = 0;
      Companion.getEntries().add(it$iv);
      PROJECTILE = it$iv;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$33.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      PROJECTILE_BELT = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      Function1 var238 = GunProp::PROJECTILE_BELT_AMMO_TYPE$lambda$3;
      int $i$f$complexPropxx = 0;
      it$iv = new GunProp(prop$iv, var238);
      $i$a$-also-GunProp$Companion$complexProp$1$iv = 0;
      Companion.getEntries().add(it$iv);
      PROJECTILE_BELT_AMMO_TYPE = it$iv;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$34.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      REQUIRES_RETRACTED_LANDING_GEAR = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$35.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      NOMINAL_BALLISTICS = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$36.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      AMMO_COST_PER_SHOOT = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$37.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      PROJECTILE_AMOUNT = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$38.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      WEIGHT = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      Function1 transform$ivx = GunProp::DEFAULT_FIRE_MODE$lambda$5;
      int $i$f$complexPropxxx = 0;
      it$iv = new GunProp(prop$iv, transform$ivx);
      $i$a$-also-GunProp$Companion$complexProp$1$iv = 0;
      Companion.getEntries().add(it$iv);
      DEFAULT_FIRE_MODE = it$iv;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      Function1 transform$ivxx = GunProp::AVAILABLE_FIRE_MODES$lambda$7;
      int $i$f$complexPropxxxx = 0;
      it$iv = new GunProp(prop$iv, transform$ivxx);
      $i$a$-also-GunProp$Companion$complexProp$1$iv = 0;
      Companion.getEntries().add(it$iv);
      AVAILABLE_FIRE_MODES = it$iv;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$39.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      MAGAZINE = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      Function1 transform$ivxxx = GunProp::RELOAD_TYPES$lambda$8;
      int $i$f$complexPropxxxxx = 0;
      it$iv = new GunProp(prop$iv, transform$ivxxx);
      $i$a$-also-GunProp$Companion$complexProp$1$iv = 0;
      Companion.getEntries().add(it$iv);
      RELOAD_TYPES = it$iv;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      Function1 transform$ivxxxx = GunProp::SEEK_TYPE$lambda$9;
      int $i$f$complexPropxxxxxx = 0;
      it$iv = new GunProp(prop$iv, transform$ivxxxx);
      $i$a$-also-GunProp$Companion$complexProp$1$iv = 0;
      Companion.getEntries().add(it$iv);
      SEEK_TYPE = it$iv;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      Function1 transform$ivxxxxx = GunProp::GUN_TYPE$lambda$10;
      int $i$f$complexPropxxxxxxx = 0;
      it$iv = new GunProp(prop$iv, transform$ivxxxxx);
      $i$a$-also-GunProp$Companion$complexProp$1$iv = 0;
      Companion.getEntries().add(it$iv);
      GUN_TYPE = it$iv;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$40.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      AUTO_RELOAD = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$41.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      WITHDRAW_AMMO_WHEN_CHANGE_SLOT = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$42.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      ZOOM_RELOAD = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$43.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      CLEAR_HOLD_PROGRESS_AFTER_SHOOT = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$44.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      DEFAULT_ZOOM = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$45.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      BURST_AMOUNT = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$46.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      BYPASSES_ARMOR = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      Function1 var257 = GunProp::AMMO_CONSUMER$lambda$13;
      int $i$f$complexPropxxxxxxxx = 0;
      it$iv = new GunProp(prop$iv, var257);
      $i$a$-also-GunProp$Companion$complexProp$1$iv = 0;
      Companion.getEntries().add(it$iv);
      AMMO_CONSUMER = it$iv;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$47.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      BELT_FED = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$48.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      NORMAL_RELOAD_TIME = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$49.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      EMPTY_RELOAD_TIME = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$50.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      BOLT_ACTION_TIME = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$51.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      PREPARE_TIME = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$52.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      PREPARE_LOAD_TIME = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$53.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      PREPARE_AMMO_LOAD_TIME = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$54.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      PREPARE_EMPTY_TIME = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$55.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      ITERATIVE_TIME = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$56.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      ITERATIVE_AMMO_LOAD_TIME = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$57.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      ITERATIVE_LOAD_AMOUNT = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$58.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      FINISH_TIME = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$59.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      BURST_COOLDOWN = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$60.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      SOUND_RADIUS = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$61.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      RPM = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$62.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      EXPLOSION_DAMAGE = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$63.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      EXPLOSION_RADIUS = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$64.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      TNT_EQUIVALENT_KG = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$65.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      GRAVITY = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$66.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      SHOOT_DELAY = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$67.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      OVERHEAT_ENABLED = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$68.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      VEHICLE_DIRECT_DAMAGE_SCALE = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$69.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      HEAT_PER_SHOOT = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$70.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      NATURAL_COOLDOWN = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$71.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      IN_WATER_COOLDOWN_RATE = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$72.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      IN_SNOW_COOLDOWN_RATE = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$73.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      IN_FIRE_COOLDOWN_RATE = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$74.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      IN_LAVA_COOLDOWN_RATE = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      Function1 transform$ivxxxxxx = GunProp::AVAILABLE_PERKS$lambda$21;
      int $i$f$complexPropxxxxxxxxx = 0;
      it$iv = new GunProp(prop$iv, transform$ivxxxxxx);
      $i$a$-also-GunProp$Companion$complexProp$1$iv = 0;
      Companion.getEntries().add(it$iv);
      AVAILABLE_PERKS = it$iv;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      Function1 transform$ivxxxxxxx = GunProp::ICON$lambda$22;
      int $i$f$complexPropxxxxxxxxxx = 0;
      it$iv = new GunProp(prop$iv, transform$ivxxxxxxx);
      $i$a$-also-GunProp$Companion$complexProp$1$iv = 0;
      Companion.getEntries().add(it$iv);
      ICON = it$iv;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      Function1 transform$ivxxxxxxxx = GunProp::CROSSHAIR$lambda$24;
      int $i$f$complexPropxxxxxxxxxxx = 0;
      it$iv = new GunProp(prop$iv, transform$ivxxxxxxxx);
      $i$a$-also-GunProp$Companion$complexProp$1$iv = 0;
      Companion.getEntries().add(it$iv);
      CROSSHAIR = it$iv;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      Function1 transform$ivxxxxxxxxx = GunProp::CROSSHAIR_ZOOMING$lambda$26;
      int $i$f$complexPropxxxxxxxxxxxx = 0;
      it$iv = new GunProp(prop$iv, transform$ivxxxxxxxxx);
      $i$a$-also-GunProp$Companion$complexProp$1$iv = 0;
      Companion.getEntries().add(it$iv);
      CROSSHAIR_ZOOMING = it$iv;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      Function1 transform$ivxxxxxxxxxx = GunProp::CROSSHAIR_COLOR$lambda$27;
      int $i$f$complexPropxxxxxxxxxxxxx = 0;
      it$iv = new GunProp(prop$iv, transform$ivxxxxxxxxxx);
      $i$a$-also-GunProp$Companion$complexProp$1$iv = 0;
      Companion.getEntries().add(it$iv);
      CROSSHAIR_COLOR = it$iv;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$75.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      NAME = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      Function1 transform$ivxxxxxxxxxxx = GunProp::SHOOT_POS$lambda$28;
      int $i$f$complexPropxxxxxxxxxxxxxx = 0;
      it$iv = new GunProp(prop$iv, transform$ivxxxxxxxxxxx);
      $i$a$-also-GunProp$Companion$complexProp$1$iv = 0;
      Companion.getEntries().add(it$iv);
      SHOOT_POS = it$iv;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$76.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      SEEK_WEAPON_INFO = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      Function1 transform$ivxxxxxxxxxxxx = GunProp::SOUND_INFO$lambda$29;
      int $i$f$complexPropxxxxxxxxxxxxxxx = 0;
      it$iv = new GunProp(prop$iv, transform$ivxxxxxxxxxxxx);
      $i$a$-also-GunProp$Companion$complexProp$1$iv = 0;
      Companion.getEntries().add(it$iv);
      SOUND_INFO = it$iv;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$77.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      SHOOT_ANIMATION_TIME = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$78.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      SPREAD_AMOUNT = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$79.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      SPREAD_ANGLE = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$80.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      ADD_SHOOTER_DELTA_MOVEMENT = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$81.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      SHELL_TYPE = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$82.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      PROJECTILE_LIFE = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$83.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      PROXIMITY_FUZE_RADIUS = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$84.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      PROXIMITY_ARM_DISTANCE = $i$f$complexProp;
      this_$iv = Companion;
      prop$iv = (KMutableProperty1)<unrepresentable>.INSTANCE;
      $i$f$plainProp = 0;
      $i$f$complexProp = new GunProp(prop$iv, GunProp$special$$inlined$plainProp$85.INSTANCE);
      $i$a$-also-GunProp$Companion$plainProp$2$iv = 0;
      Companion.getEntries().add($i$f$complexProp);
      AP_DURABILITY = $i$f$complexProp;
   }

         public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final List<GunProp<?, ?>> getEntries() {
         return GunProp.entries;
      }

      // $VF: synthetic method
      public final <T> GunProp<T, T> plainProp(KMutableProperty1<DefaultGunData, T> prop) {
         Intrinsics.checkNotNullParameter(prop, "prop");
         int $i$f$plainProp = 0;
         Intrinsics.needClassReification();
         GunProp var3 = new GunProp(prop, <unrepresentable>.INSTANCE);
         int $i$a$-also-GunProp$Companion$plainProp$2 = 0;
         GunProp.Companion.getEntries().add(var3);
         return var3;
      }

      // $VF: synthetic method
      public final <T, R> GunProp<T, R> complexProp(KMutableProperty1<DefaultGunData, T> prop, Function1<? super T, ? extends R> transform) {
         Intrinsics.checkNotNullParameter(prop, "prop");
         Intrinsics.checkNotNullParameter(transform, "transform");
         int $i$f$complexProp = 0;
         GunProp var4 = new GunProp(prop, transform);
         int $i$a$-also-GunProp$Companion$complexProp$1 = 0;
         GunProp.Companion.getEntries().add(var4);
         return var4;
      }

      public final void modifyProperty(@NotNull PMC<GunData, DefaultGunData> modifier) {
         Intrinsics.checkNotNullParameter(modifier, "modifier");
         int $i$a$-with-GunProp$Companion$modifyProperty$1 = 0;
         modifier.modify((T)((Prop)GunProp.MAX_DURABILITY), GunProp.Companion::modifyProperty$lambda$18$lambda$2);
         modifier.modify((T)((Prop)GunProp.DURABILITY_PER_SHOOT), GunProp.Companion::modifyProperty$lambda$18$lambda$3);
         modifier.modify((T)((Prop)GunProp.MAX_ENERGY), GunProp.Companion::modifyProperty$lambda$18$lambda$4);
         modifier.modify((T)((Prop)GunProp.MAX_RECEIVE_ENERGY), GunProp.Companion::modifyProperty$lambda$18$lambda$5);
         modifier.modify((T)((Prop)GunProp.MAX_EXTRACT_ENERGY), GunProp.Companion::modifyProperty$lambda$18$lambda$6);
         modifier.modify((T)((Prop)GunProp.MELEE_DURATION), GunProp.Companion::modifyProperty$lambda$18$lambda$7);
         modifier.modify((T)((Prop)GunProp.MELEE_ANGLE), GunProp.Companion::modifyProperty$lambda$18$lambda$8);
         modifier.modify((T)((Prop)GunProp.ZOOM_SPREAD_RATE), GunProp.Companion::modifyProperty$lambda$18$lambda$9);
         modifier.modify((T)((Prop)GunProp.RANGE), GunProp.Companion::modifyProperty$lambda$18$lambda$10);
         modifier.modify((T)((Prop)GunProp.MELEE_DAMAGE_TIME), GunProp.Companion::modifyProperty$lambda$18$lambda$11);
         modifier.modify((T)((Prop)GunProp.AMMO_COST_PER_SHOOT), GunProp.Companion::modifyProperty$lambda$18$lambda$12);
         modifier.modify((T)((Prop)GunProp.PROJECTILE_AMOUNT), GunProp.Companion::modifyProperty$lambda$18$lambda$13);
         modifier.modify((T)((Prop)GunProp.WEIGHT), GunProp.Companion::modifyProperty$lambda$18$lambda$14);
         modifier.modify((T)((Prop)GunProp.MAGAZINE), GunProp.Companion::modifyProperty$lambda$18$lambda$15);
         modifier.modify((T)((Prop)GunProp.BURST_AMOUNT), GunProp.Companion::modifyProperty$lambda$18$lambda$16);
         modifier.modify((T)((Prop)GunProp.RPM), GunProp.Companion::modifyProperty$lambda$18$lambda$17);
      }

      private static final int modifyProperty$lambda$18$lambda$2(int it) {
         return RangesKt.coerceAtLeast(it, 0);
      }

      private static final int modifyProperty$lambda$18$lambda$3(int it) {
         return RangesKt.coerceAtLeast(it, 0);
      }

      private static final int modifyProperty$lambda$18$lambda$4(int it) {
         return RangesKt.coerceAtLeast(it, 0);
      }

      private static final int modifyProperty$lambda$18$lambda$5(PMC $modifier, int it) {
         Intrinsics.checkNotNullParameter($modifier, "$modifier");
         int maxEnergy = $modifier.get((T)((Prop)GunProp.MAX_ENERGY)).intValue();
         int value = RangesKt.coerceIn(it, -1, maxEnergy);
         return value < 0 ? maxEnergy : value;
      }

      private static final int modifyProperty$lambda$18$lambda$6(PMC $modifier, int it) {
         Intrinsics.checkNotNullParameter($modifier, "$modifier");
         int maxEnergy = $modifier.get((T)((Prop)GunProp.MAX_ENERGY)).intValue();
         int value = RangesKt.coerceIn(it, -1, maxEnergy);
         return value < 0 ? maxEnergy : value;
      }

      private static final int modifyProperty$lambda$18$lambda$7(int it) {
         return RangesKt.coerceAtLeast(it, 1);
      }

      private static final int modifyProperty$lambda$18$lambda$8(int it) {
         return RangesKt.coerceIn(it, 1, 180);
      }

      private static final double modifyProperty$lambda$18$lambda$9(double it) {
         return RangesKt.coerceIn(it, 0.0, 1.0);
      }

      private static final int modifyProperty$lambda$18$lambda$10(int it) {
         return RangesKt.coerceAtLeast(it, 1);
      }

      private static final int modifyProperty$lambda$18$lambda$11(PMC $modifier, int it) {
         Intrinsics.checkNotNullParameter($modifier, "$modifier");
         return Math.min($modifier.get((T)((Prop)GunProp.MELEE_DURATION)).intValue() - 1, it);
      }

      private static final int modifyProperty$lambda$18$lambda$12(int it) {
         return RangesKt.coerceAtLeast(it, 0);
      }

      private static final int modifyProperty$lambda$18$lambda$13(int it) {
         return RangesKt.coerceAtLeast(it, 0);
      }

      private static final double modifyProperty$lambda$18$lambda$14(double it) {
         return RangesKt.coerceAtLeast(it, 1.0);
      }

      private static final int modifyProperty$lambda$18$lambda$15(PMC $modifier, int it) {
         Intrinsics.checkNotNullParameter($modifier, "$modifier");
         return $modifier.get((T)((Prop)GunProp.PROJECTILE_AMOUNT)).intValue() <= 0 && $modifier.get((T)((Prop)GunProp.MELEE_DAMAGE)).doubleValue() > 0.0
            ? 0
            : RangesKt.coerceAtLeast(it, 0);
      }

      private static final int modifyProperty$lambda$18$lambda$16(int it) {
         return RangesKt.coerceAtLeast(it, 0);
      }

      private static final int modifyProperty$lambda$18$lambda$17(int it) {
         return RangesKt.coerceIn(it, 1, 114514);
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
