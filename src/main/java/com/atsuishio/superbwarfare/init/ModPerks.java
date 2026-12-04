package com.atsuishio.superbwarfare.init;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.perk.AmmoPerk;
import com.atsuishio.superbwarfare.perk.Perk;
import com.atsuishio.superbwarfare.perk.ammo.APBullet;
import com.atsuishio.superbwarfare.perk.ammo.BeastBullet;
import com.atsuishio.superbwarfare.perk.ammo.BladeBullet;
import com.atsuishio.superbwarfare.perk.ammo.CupidArrow;
import com.atsuishio.superbwarfare.perk.ammo.HEBullet;
import com.atsuishio.superbwarfare.perk.ammo.IncendiaryBullet;
import com.atsuishio.superbwarfare.perk.ammo.JHPBullet;
import com.atsuishio.superbwarfare.perk.ammo.LongerWire;
import com.atsuishio.superbwarfare.perk.ammo.MicroMissile;
import com.atsuishio.superbwarfare.perk.ammo.PhasePenetratingBullet;
import com.atsuishio.superbwarfare.perk.ammo.PhosphorusFlameBullet;
import com.atsuishio.superbwarfare.perk.ammo.RiotBullet;
import com.atsuishio.superbwarfare.perk.ammo.SilverBullet;
import com.atsuishio.superbwarfare.perk.damage.BattleOfWits;
import com.atsuishio.superbwarfare.perk.damage.BrainStorm;
import com.atsuishio.superbwarfare.perk.damage.Desperado;
import com.atsuishio.superbwarfare.perk.damage.FairMeans;
import com.atsuishio.superbwarfare.perk.damage.Firefly;
import com.atsuishio.superbwarfare.perk.damage.GutshotStraight;
import com.atsuishio.superbwarfare.perk.damage.HeadSeeker;
import com.atsuishio.superbwarfare.perk.damage.HighImpactReserves;
import com.atsuishio.superbwarfare.perk.damage.KillClip;
import com.atsuishio.superbwarfare.perk.damage.KillingTally;
import com.atsuishio.superbwarfare.perk.damage.MagnificentHowl;
import com.atsuishio.superbwarfare.perk.damage.MonsterHunter;
import com.atsuishio.superbwarfare.perk.damage.OneTwoPunch;
import com.atsuishio.superbwarfare.perk.damage.VoltOverload;
import com.atsuishio.superbwarfare.perk.damage.VorpalWeapon;
import com.atsuishio.superbwarfare.perk.functional.BackpackLinkedMagazine;
import com.atsuishio.superbwarfare.perk.functional.CastNoShadows;
import com.atsuishio.superbwarfare.perk.functional.FieldDoctor;
import com.atsuishio.superbwarfare.perk.functional.FourthTimesCharm;
import com.atsuishio.superbwarfare.perk.functional.HealClip;
import com.atsuishio.superbwarfare.perk.functional.PowerfulAttraction;
import com.atsuishio.superbwarfare.perk.functional.PowerfulCooler;
import com.atsuishio.superbwarfare.perk.functional.Regeneration;
import com.atsuishio.superbwarfare.perk.functional.Subsistence;
import com.atsuishio.superbwarfare.perk.functional.TurboCharger;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffects;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.NewRegistryEvent;
import net.minecraftforge.registries.RegistryBuilder;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

@EventBusSubscriber(bus = Bus.MOD)
public final class ModPerks {
   @NotNull
   public static final ModPerks INSTANCE = new ModPerks();
   @JvmField
   @NotNull
   public static final ResourceLocation LOCATION = Mod.Companion.loc("perk");
   @JvmField
   @NotNull
   public static final ResourceKey<Registry<Perk>> PERK_KEY;
   @JvmField
   @NotNull
   public static final DeferredRegister<Perk> AMMO_PERKS;
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> AP_BULLET = INSTANCE.registerAmmoPerk("ap_bullet", ModPerks::AP_BULLET$lambda$1);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> JHP_BULLET = INSTANCE.registerAmmoPerk("jhp_bullet", ModPerks::JHP_BULLET$lambda$2);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> HE_BULLET = INSTANCE.registerAmmoPerk("he_bullet", ModPerks::HE_BULLET$lambda$3);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> SILVER_BULLET = INSTANCE.registerAmmoPerk("silver_bullet", ModPerks::SILVER_BULLET$lambda$4);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> POISONOUS_BULLET = INSTANCE.registerAmmoPerk("poisonous_bullet", ModPerks::POISONOUS_BULLET$lambda$6);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> BEAST_BULLET = INSTANCE.registerAmmoPerk("beast_bullet", ModPerks::BEAST_BULLET$lambda$7);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> LONGER_WIRE = INSTANCE.registerAmmoPerk("longer_wire", ModPerks::LONGER_WIRE$lambda$8);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> INCENDIARY_BULLET = INSTANCE.registerAmmoPerk("incendiary_bullet", ModPerks::INCENDIARY_BULLET$lambda$9);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> MICRO_MISSILE = INSTANCE.registerAmmoPerk("micro_missile", ModPerks::MICRO_MISSILE$lambda$10);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> CUPID_ARROW = INSTANCE.registerAmmoPerk("cupid_arrow", ModPerks::CUPID_ARROW$lambda$11);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> RIOT_BULLET = INSTANCE.registerAmmoPerk("riot_bullet", ModPerks::RIOT_BULLET$lambda$12);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> PHASE_PENETRATING_BULLET = INSTANCE.registerAmmoPerk(
      "phase_penetrating_bullet", ModPerks::PHASE_PENETRATING_BULLET$lambda$13
   );
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> BLADE_BULLET = INSTANCE.registerAmmoPerk("blade_bullet", ModPerks::BLADE_BULLET$lambda$14);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> PHOSPHORUS_FLAME_BULLET = INSTANCE.registerAmmoPerk(
      "phosphorus_flame_bullet", ModPerks::PHOSPHORUS_FLAME_BULLET$lambda$15
   );
   @JvmField
   @NotNull
   public static final DeferredRegister<Perk> FUNC_PERKS;
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> HEAL_CLIP = INSTANCE.registerFuncPerk("heal_clip", ModPerks::HEAL_CLIP$lambda$17);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> FOURTH_TIMES_CHARM = INSTANCE.registerFuncPerk("fourth_times_charm", ModPerks::FOURTH_TIMES_CHARM$lambda$18);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> SUBSISTENCE = INSTANCE.registerFuncPerk("subsistence", ModPerks::SUBSISTENCE$lambda$19);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> FIELD_DOCTOR = INSTANCE.registerFuncPerk("field_doctor", ModPerks::FIELD_DOCTOR$lambda$20);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> REGENERATION = INSTANCE.registerFuncPerk("regeneration", ModPerks::REGENERATION$lambda$21);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> TURBO_CHARGER = INSTANCE.registerFuncPerk("turbo_charger", ModPerks::TURBO_CHARGER$lambda$22);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> POWERFUL_ATTRACTION = INSTANCE.registerFuncPerk("powerful_attraction", ModPerks::POWERFUL_ATTRACTION$lambda$23);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> INTELLIGENT_CHIP = INSTANCE.registerFuncPerk("intelligent_chip", ModPerks::INTELLIGENT_CHIP$lambda$24);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> BACKPACK_LINKED_MAGAZINE = INSTANCE.registerFuncPerk(
      "backpack_linked_magazine", ModPerks::BACKPACK_LINKED_MAGAZINE$lambda$25
   );
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> POWERFUL_COOLER = INSTANCE.registerFuncPerk("powerful_cooler", ModPerks::POWERFUL_COOLER$lambda$26);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> CAST_NO_SHADOWS = INSTANCE.registerFuncPerk("cast_no_shadows", ModPerks::CAST_NO_SHADOWS$lambda$27);
   @JvmField
   @NotNull
   public static final DeferredRegister<Perk> DAMAGE_PERKS;
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> KILL_CLIP = INSTANCE.registerDamagePerk("kill_clip", ModPerks::KILL_CLIP$lambda$29);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> GUTSHOT_STRAIGHT = INSTANCE.registerDamagePerk("gutshot_straight", ModPerks::GUTSHOT_STRAIGHT$lambda$30);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> KILLING_TALLY = INSTANCE.registerDamagePerk("killing_tally", ModPerks::KILLING_TALLY$lambda$31);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> HEAD_SEEKER = INSTANCE.registerDamagePerk("head_seeker", ModPerks::HEAD_SEEKER$lambda$32);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> MONSTER_HUNTER = INSTANCE.registerDamagePerk("monster_hunter", ModPerks::MONSTER_HUNTER$lambda$33);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> VOLT_OVERLOAD = INSTANCE.registerDamagePerk("volt_overload", ModPerks::VOLT_OVERLOAD$lambda$34);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> DESPERADO = INSTANCE.registerDamagePerk("desperado", ModPerks::DESPERADO$lambda$35);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> VORPAL_WEAPON = INSTANCE.registerDamagePerk("vorpal_weapon", ModPerks::VORPAL_WEAPON$lambda$36);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> MAGNIFICENT_HOWL = INSTANCE.registerDamagePerk("magnificent_howl", ModPerks::MAGNIFICENT_HOWL$lambda$37);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> FIREFLY = INSTANCE.registerDamagePerk("firefly", ModPerks::FIREFLY$lambda$38);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> FAIR_MEANS = INSTANCE.registerDamagePerk("fair_means", ModPerks::FAIR_MEANS$lambda$39);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> HIGH_IMPACT_RESERVES = INSTANCE.registerDamagePerk("high_impact_reserves", ModPerks::HIGH_IMPACT_RESERVES$lambda$40);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> ONE_TWO_PUNCH = INSTANCE.registerDamagePerk("one_two_punch", ModPerks::ONE_TWO_PUNCH$lambda$41);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> BRAIN_STORM = INSTANCE.registerDamagePerk("brain_storm", ModPerks::BRAIN_STORM$lambda$42);
   @JvmField
   @NotNull
   public static final RegistryObject<Perk> BATTLE_OF_WITS = INSTANCE.registerDamagePerk("battle_of_wits", ModPerks::BATTLE_OF_WITS$lambda$43);

   private ModPerks() {
   }

   @SubscribeEvent
   public final void registry(@NotNull NewRegistryEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      event.create(new RegistryBuilder().setName(LOCATION).setDefaultKey(Mod.Companion.loc("ap_bullet")).hasTags());
   }

   private final RegistryObject<Perk> registerAmmoPerk(String id, Function0<? extends Perk> perk) {
      RegistryObject var10000 = AMMO_PERKS.register(id, () -> ModPerks.registerAmmoPerk$lambda$0(tmp0));
      Intrinsics.checkNotNullExpressionValue(var10000, "register(...)");
      return var10000;
   }

   private final RegistryObject<Perk> registerFuncPerk(String id, Function0<? extends Perk> perk) {
      RegistryObject var10000 = FUNC_PERKS.register(id, () -> ModPerks.registerFuncPerk$lambda$16(tmp0));
      Intrinsics.checkNotNullExpressionValue(var10000, "register(...)");
      return var10000;
   }

   private final RegistryObject<Perk> registerDamagePerk(String id, Function0<? extends Perk> perk) {
      RegistryObject var10000 = DAMAGE_PERKS.register(id, () -> ModPerks.registerDamagePerk$lambda$28(tmp0));
      Intrinsics.checkNotNullExpressionValue(var10000, "register(...)");
      return var10000;
   }

   public final void register(@NotNull IEventBus bus) {
      Intrinsics.checkNotNullParameter(bus, "bus");
      AMMO_PERKS.register(bus);
      FUNC_PERKS.register(bus);
      DAMAGE_PERKS.register(bus);
   }

   private static final Perk registerAmmoPerk$lambda$0(Function0 $tmp0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Perk)$tmp0.invoke();
   }

   private static final Perk AP_BULLET$lambda$1() {
      return APBullet.INSTANCE;
   }

   private static final Perk JHP_BULLET$lambda$2() {
      return JHPBullet.INSTANCE;
   }

   private static final Perk HE_BULLET$lambda$3() {
      return HEBullet.INSTANCE;
   }

   private static final Perk SILVER_BULLET$lambda$4() {
      return SilverBullet.INSTANCE;
   }

   private static final MobEffect POISONOUS_BULLET$lambda$6$lambda$5() {
      return MobEffects.POISON;
   }

   private static final Perk POISONOUS_BULLET$lambda$6() {
      return new AmmoPerk(
         new AmmoPerk.Builder("poisonous_bullet", Perk.Type.AMMO)
            .bypassArmorRate(0.0)
            .damageRate(1.0)
            .speedRate(1.0)
            .rgb(48, 131, 6)
            .mobEffect(ModPerks::POISONOUS_BULLET$lambda$6$lambda$5)
      );
   }

   private static final Perk BEAST_BULLET$lambda$7() {
      return BeastBullet.INSTANCE;
   }

   private static final Perk LONGER_WIRE$lambda$8() {
      return LongerWire.INSTANCE;
   }

   private static final Perk INCENDIARY_BULLET$lambda$9() {
      return IncendiaryBullet.INSTANCE;
   }

   private static final Perk MICRO_MISSILE$lambda$10() {
      return MicroMissile.INSTANCE;
   }

   private static final Perk CUPID_ARROW$lambda$11() {
      return CupidArrow.INSTANCE;
   }

   private static final Perk RIOT_BULLET$lambda$12() {
      return RiotBullet.INSTANCE;
   }

   private static final Perk PHASE_PENETRATING_BULLET$lambda$13() {
      return PhasePenetratingBullet.INSTANCE;
   }

   private static final Perk BLADE_BULLET$lambda$14() {
      return BladeBullet.INSTANCE;
   }

   private static final Perk PHOSPHORUS_FLAME_BULLET$lambda$15() {
      return PhosphorusFlameBullet.INSTANCE;
   }

   private static final Perk registerFuncPerk$lambda$16(Function0 $tmp0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Perk)$tmp0.invoke();
   }

   private static final Perk HEAL_CLIP$lambda$17() {
      return HealClip.INSTANCE;
   }

   private static final Perk FOURTH_TIMES_CHARM$lambda$18() {
      return FourthTimesCharm.INSTANCE;
   }

   private static final Perk SUBSISTENCE$lambda$19() {
      return Subsistence.INSTANCE;
   }

   private static final Perk FIELD_DOCTOR$lambda$20() {
      return FieldDoctor.INSTANCE;
   }

   private static final Perk REGENERATION$lambda$21() {
      return Regeneration.INSTANCE;
   }

   private static final Perk TURBO_CHARGER$lambda$22() {
      return TurboCharger.INSTANCE;
   }

   private static final Perk POWERFUL_ATTRACTION$lambda$23() {
      return PowerfulAttraction.INSTANCE;
   }

   private static final Perk INTELLIGENT_CHIP$lambda$24() {
      return new Perk("intelligent_chip", Perk.Type.FUNCTIONAL);
   }

   private static final Perk BACKPACK_LINKED_MAGAZINE$lambda$25() {
      return BackpackLinkedMagazine.INSTANCE;
   }

   private static final Perk POWERFUL_COOLER$lambda$26() {
      return PowerfulCooler.INSTANCE;
   }

   private static final Perk CAST_NO_SHADOWS$lambda$27() {
      return CastNoShadows.INSTANCE;
   }

   private static final Perk registerDamagePerk$lambda$28(Function0 $tmp0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Perk)$tmp0.invoke();
   }

   private static final Perk KILL_CLIP$lambda$29() {
      return KillClip.INSTANCE;
   }

   private static final Perk GUTSHOT_STRAIGHT$lambda$30() {
      return GutshotStraight.INSTANCE;
   }

   private static final Perk KILLING_TALLY$lambda$31() {
      return KillingTally.INSTANCE;
   }

   private static final Perk HEAD_SEEKER$lambda$32() {
      return HeadSeeker.INSTANCE;
   }

   private static final Perk MONSTER_HUNTER$lambda$33() {
      return MonsterHunter.INSTANCE;
   }

   private static final Perk VOLT_OVERLOAD$lambda$34() {
      return VoltOverload.INSTANCE;
   }

   private static final Perk DESPERADO$lambda$35() {
      return Desperado.INSTANCE;
   }

   private static final Perk VORPAL_WEAPON$lambda$36() {
      return VorpalWeapon.INSTANCE;
   }

   private static final Perk MAGNIFICENT_HOWL$lambda$37() {
      return MagnificentHowl.INSTANCE;
   }

   private static final Perk FIREFLY$lambda$38() {
      return Firefly.INSTANCE;
   }

   private static final Perk FAIR_MEANS$lambda$39() {
      return FairMeans.INSTANCE;
   }

   private static final Perk HIGH_IMPACT_RESERVES$lambda$40() {
      return HighImpactReserves.INSTANCE;
   }

   private static final Perk ONE_TWO_PUNCH$lambda$41() {
      return OneTwoPunch.INSTANCE;
   }

   private static final Perk BRAIN_STORM$lambda$42() {
      return BrainStorm.INSTANCE;
   }

   private static final Perk BATTLE_OF_WITS$lambda$43() {
      return BattleOfWits.INSTANCE;
   }

   static {
      ResourceKey var10000 = ResourceKey.createRegistryKey(LOCATION);
      Intrinsics.checkNotNullExpressionValue(var10000, "createRegistryKey(...)");
      PERK_KEY = var10000;
      DeferredRegister var0 = DeferredRegister.create(LOCATION, "superbwarfare");
      Intrinsics.checkNotNullExpressionValue(var0, "create(...)");
      AMMO_PERKS = var0;
      DeferredRegister var1 = DeferredRegister.create(LOCATION, "superbwarfare");
      Intrinsics.checkNotNullExpressionValue(var1, "create(...)");
      FUNC_PERKS = var1;
      DeferredRegister var2 = DeferredRegister.create(LOCATION, "superbwarfare");
      Intrinsics.checkNotNullExpressionValue(var2, "create(...)");
      DAMAGE_PERKS = var2;
   }
}
