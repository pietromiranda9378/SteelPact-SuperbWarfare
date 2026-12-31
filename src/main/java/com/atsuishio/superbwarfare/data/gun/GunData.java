package com.atsuishio.superbwarfare.data.gun;

import com.atsuishio.superbwarfare.api.weapon.ReloadTransitionAction;
import com.atsuishio.superbwarfare.api.weapon.ReloadTransitionCause;
import com.atsuishio.superbwarfare.api.weapon.ReloadTransitionMode;
import com.atsuishio.superbwarfare.api.weapon.ReloadTransitionPolicy;
import com.atsuishio.superbwarfare.api.weapon.ReloadTransitionResult;
import com.atsuishio.superbwarfare.api.weapon.ShotResult;
import com.atsuishio.superbwarfare.data.CustomData;
import com.atsuishio.superbwarfare.data.DefaultDataSupplier;
import com.atsuishio.superbwarfare.data.JsonPropertyModifier;
import com.atsuishio.superbwarfare.data.PMC;
import com.atsuishio.superbwarfare.data.Prop;
import com.atsuishio.superbwarfare.data.StringOrVec3;
import com.atsuishio.superbwarfare.data.gun.subdata.AmmoSlot;
import com.atsuishio.superbwarfare.data.gun.subdata.Attachment;
import com.atsuishio.superbwarfare.data.gun.subdata.Bolt;
import com.atsuishio.superbwarfare.data.gun.subdata.Charge;
import com.atsuishio.superbwarfare.data.gun.subdata.Perks;
import com.atsuishio.superbwarfare.data.gun.subdata.Reload;
import com.atsuishio.superbwarfare.data.gun.value.AttachmentType;
import com.atsuishio.superbwarfare.data.gun.value.BooleanValue;
import com.atsuishio.superbwarfare.data.gun.value.DoubleValue;
import com.atsuishio.superbwarfare.data.gun.value.IntValue;
import com.atsuishio.superbwarfare.data.gun.value.ReloadState;
import com.atsuishio.superbwarfare.data.gun.value.StringValue;
import com.atsuishio.superbwarfare.event.GunEventHandler;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.item.gun.vehicle.VehicleGun;
import com.atsuishio.superbwarfare.network.message.receive.ShakeClientMessage;
import com.atsuishio.superbwarfare.perk.Perk;
import com.atsuishio.superbwarfare.perk.PerkInstance;
import com.atsuishio.superbwarfare.tools.InventoryTool;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import kotlin.NoWhenBranchMatchedException;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.ClosedRange;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.IItemHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class GunData implements DefaultDataSupplier<DefaultGunData> {
   @NotNull
   public static final GunData.Companion Companion = new GunData.Companion(null);
   @JvmField
   @NotNull
   public final ItemStack stack;
   @JvmField
   @NotNull
   public final GunItem item;
   @JvmField
   @NotNull
   public final CompoundTag tag;
   @JvmField
   @NotNull
   public final CompoundTag gunDataTag;
   @JvmField
   @NotNull
   public final CompoundTag perkTag;
   @JvmField
   @NotNull
   public final CompoundTag attachmentTag;
   @JvmField
   @NotNull
   public final StringValue propertyOverrideString;
   @JvmField
   @NotNull
   public final String id;
   @NotNull
   private Function0<DefaultGunData> defaultDataSupplier;
   @Nullable
   private ItemStack lastTimeStack;
   @NotNull
   private final JsonPropertyModifier<GunData, DefaultGunData> jsonPropModifier = new JsonPropertyModifier<>(GunProp.Companion.getEntries());
   @Nullable
   private PMC<GunData, DefaultGunData> pmc;
   private int resolvedDataRevision = -1;
   @Nullable
   private transient AmmoConsumer projectileBeltComponentOverride;
   @JvmField
   @Nullable
   public transient String vehicleWeaponIdentity;
   @Nullable
   public transient String lastResolvedBeltItemId;
   public transient int lastResolvedBeltOffset;
   @Nullable
   private GunData.VehiclePropertyKey vehiclePropertyKey;
   @JvmField
   @NotNull
   public final IntValue selectedAmmoType;
   @JvmField
   @NotNull
   public final IntValue ammo;
   @JvmField
   @NotNull
   public final IntValue virtualAmmo;
   @JvmField
   @NotNull
   public final IntValue backupAmmoCount;
   @JvmField
   @NotNull
   public final AmmoSlot ammoSlot;
   @JvmField
   @NotNull
   public final IntValue burstAmount;
   @JvmField
   @NotNull
   public final IntValue selectedFireMode;
   @JvmField
   @NotNull
   public final IntValue fireIndex;
   @JvmField
   @NotNull
   public final IntValue projectileBeltPhase;
   @JvmField
   @NotNull
   public final IntValue level;
   @JvmField
   @NotNull
   public final DoubleValue exp;
   @JvmField
   @NotNull
   public final DoubleValue heat;
   @JvmField
   @NotNull
   public final IntValue shootAnimationTimer;
   @JvmField
   @NotNull
   public final IntValue shootTimer;
   @JvmField
   @NotNull
   public final BooleanValue overHeat;
   @JvmField
   @NotNull
   public final Reload reload;
   @JvmField
   @NotNull
   public final Charge charge;
   @JvmField
   @NotNull
   public final BooleanValue isEmpty;
   @JvmField
   @NotNull
   public final BooleanValue closeHammer;
   @JvmField
   @NotNull
   public final BooleanValue closeStrike;
   @JvmField
   @NotNull
   public final BooleanValue stopped;
   @JvmField
   @NotNull
   public final BooleanValue forceStop;
   @JvmField
   @NotNull
   public final IntValue loadIndex;
   @JvmField
   @NotNull
   public final BooleanValue holdOpen;
   @JvmField
   @NotNull
   public final BooleanValue hideBulletChain;
   @JvmField
   @NotNull
   public final IntValue sensitivity;
   @JvmField
   @NotNull
   public final BooleanValue zooming;
   @JvmField
   @NotNull
   public final Bolt bolt;
   @JvmField
   @NotNull
   public final Attachment attachment;
   @JvmField
   @NotNull
   public final Perks perk;
   @NotNull
   private static final AtomicInteger dataRevision = new AtomicInteger();
   @NotNull
   private static final ThreadLocal<GunData> copySource = new ThreadLocal<>();
   @JvmField
   @NotNull
   public static final LoadingCache<ItemStack, GunData> DATA_CACHE;

   private GunData(ItemStack stack, Function0<DefaultGunData> initialDefaultDataSupplier) {
      if (!(stack.getItem() instanceof GunItem)) {
         int $i$a$_require_GunData$1 = 0;
         String var9 = "stack is not GunItem!";
         throw new IllegalArgumentException(var9.toString());
      } else {
         Item var10000 = stack.getItem();
         Intrinsics.checkNotNull(var10000, "null cannot be cast to non-null type com.atsuishio.superbwarfare.item.gun.GunItem");
         GunItem gunItem = (GunItem)var10000;
         this.item = gunItem;
         this.stack = stack;
         GunData.Companion var10001 = Companion;
         Item var10002 = stack.getItem();
         Intrinsics.checkNotNullExpressionValue(var10002, "getItem(...)");
         this.id = var10001.getRegistryId(var10002);
         Function0 var13 = initialDefaultDataSupplier;
         if (initialDefaultDataSupplier == null) {
            var13 = () -> GunData._init_$lambda$23(gunItem, this);
         }

         this.defaultDataSupplier = var13;
         this.tag = stack.getOrCreateTag();
         this.gunDataTag = this.getOrPut("GunData");
         this.perkTag = this.getOrPut("Perks");
         this.attachmentTag = this.getOrPut("Attachments");
         this.propertyOverrideString = new StringValue(this.gunDataTag, "Override", "");
         this.selectedAmmoType = new IntValue(this.gunDataTag, "SelectedAmmoType", 0);
         this.selectedFireMode = new IntValue(this.gunDataTag, "SelectedFireMode", 0);
         this.fireIndex = new IntValue(this.gunDataTag, "FireIndex", 0);
         this.projectileBeltPhase = new IntValue(this.gunDataTag, "ProjectileBeltPhase", 0);
         this.reload = new Reload(this);
         this.charge = new Charge(this);
         this.bolt = new Bolt(this);
         this.attachment = new Attachment(this);
         this.perk = new Perks(this);
         this.ammo = new IntValue(this.gunDataTag, "Ammo", 0);
         this.virtualAmmo = new IntValue(this.gunDataTag, "VirtualAmmo", 0);
         this.backupAmmoCount = new IntValue(this.gunDataTag, "BackupAmmoCount", 0);
         this.ammoSlot = new AmmoSlot(this.gunDataTag);
         this.burstAmount = new IntValue(this.gunDataTag, "BurstAmount", 0);
         this.level = new IntValue(this.gunDataTag, "Level", 0);
         this.exp = new DoubleValue(this.gunDataTag, "Exp", 0.0);
         this.isEmpty = new BooleanValue(this.gunDataTag, "IsEmpty", false);
         this.closeHammer = new BooleanValue(this.gunDataTag, "CloseHammer", false);
         this.closeStrike = new BooleanValue(this.gunDataTag, "CloseStrike", false);
         this.stopped = new BooleanValue(this.gunDataTag, "Stopped", false);
         this.forceStop = new BooleanValue(this.gunDataTag, "ForceStop", false);
         this.loadIndex = new IntValue(this.gunDataTag, "LoadIndex", 0);
         this.holdOpen = new BooleanValue(this.gunDataTag, "HoldOpen", false);
         this.hideBulletChain = new BooleanValue(this.gunDataTag, "HideBulletChain", false);
         this.sensitivity = new IntValue(this.gunDataTag, "Sensitivity", 0);
         this.heat = new DoubleValue(this.gunDataTag, "Heat", 0.0);
         this.shootAnimationTimer = new IntValue(this.gunDataTag, "ShootAnimationTimer", 0);
         this.shootTimer = new IntValue(this.gunDataTag, "ShootTimer", 0);
         this.overHeat = new BooleanValue(this.gunDataTag, "OverHeat", false);
         this.zooming = new BooleanValue(this.gunDataTag, "Zooming", false);
         GunData var12 = copySource.get();
         if (var12 != null) {
            GunData source = var12;
            int $i$a$_let_GunData$3 = 0;
            this.pmc = source.pmc != null ? source.pmc.copyFor(this) : null;
            this.vehiclePropertyKey = source.vehiclePropertyKey;
            this.resolvedDataRevision = source.resolvedDataRevision;
            this.lastTimeStack = source.lastTimeStack;
         }

         String defaultFireMode = this.get(GunProp.DEFAULT_FIRE_MODE);
         List fireModes = this.get(GunProp.AVAILABLE_FIRE_MODES);
         int i = 0;

         for (int var11 = fireModes.size(); i < var11; i++) {
            if (Intrinsics.areEqual(((FireModeInfo)fireModes.get(i)).name, defaultFireMode)) {
               this.selectedFireMode.setDefaultValue(i);
               break;
            }
         }
      }
   }

   // $VF: synthetic method
   GunData(ItemStack var1, Function0 var2, int var3, DefaultConstructorMarker var4) {
      this(var1, ((var3 & 2) != 0 ? (null) : var2));
   }

   @Nullable
   public final ItemStack getLastTimeStack() {
      return this.lastTimeStack;
   }

   public final void setLastTimeStack(@Nullable ItemStack var1) {
      this.lastTimeStack = var1;
   }

   private final CompoundTag getOrPut(String name) {
      if (!this.tag.contains(name)) {
         this.tag.put(name, (Tag)(new CompoundTag()));
      }

      CompoundTag var10000 = this.tag.getCompound(name);
      Intrinsics.checkNotNullExpressionValue(var10000, "getCompound(...)");
      return var10000;
   }

   public final boolean initialized() {
      return this.item.isInitialized(this);
   }

   public final void initialize() {
      this.item.init(this);
   }

   @NotNull
   public final GunItem item() {
      return this.item;
   }

   @NotNull
   public final ItemStack stack() {
      return this.stack;
   }

   @NotNull
   public final CompoundTag tag() {
      return this.tag;
   }

   @NotNull
   public final CompoundTag data() {
      return this.gunDataTag;
   }

   @NotNull
   public final CompoundTag perk() {
      return this.perkTag;
   }

   @NotNull
   public final CompoundTag attachment() {
      return this.attachmentTag;
   }

   @NotNull
   public DefaultGunData getDefault() {
      return (DefaultGunData)this.defaultDataSupplier.invoke();
   }

   private final GunData.VehiclePropertyKey vehiclePropertyKey() {
      if (this.item instanceof VehicleGun && this.perkTag.isEmpty()) {
         String override = this.gunDataTag.getString("Override");
         int ammoType = this.gunDataTag.getInt("SelectedAmmoType");
         int fireMode = this.gunDataTag.getInt("SelectedFireMode");
         int attachmentHash = this.attachmentTag.hashCode();
         int attachmentSize = this.attachmentTag.size();
         GunData.VehiclePropertyKey previous = this.vehiclePropertyKey;
         return previous != null
               && Intrinsics.areEqual(previous.getOverride(), override)
               && previous.getAmmoType() == ammoType
               && previous.getFireMode() == fireMode
               && previous.getAttachmentHash() == attachmentHash
               && previous.getAttachmentSize() == attachmentSize
            ? previous
            : new GunData.VehiclePropertyKey(override, ammoType, fireMode, attachmentHash, attachmentSize);
      } else {
         return null;
      }
   }

   public final <T> T get(@NotNull GunProp<?, T> prop) {
      Intrinsics.checkNotNullParameter(prop, "prop");
      int revision = dataRevision.get();
      PMC<GunData, DefaultGunData> cached = this.pmc;
      GunData.VehiclePropertyKey key = this.vehiclePropertyKey();
      boolean unchanged = key != null ? Intrinsics.areEqual(key, this.vehiclePropertyKey) : MinecraftUtil.sameWith(this.stack, this.lastTimeStack);
      if (unchanged && this.resolvedDataRevision == revision && cached != null) {
         return cached.get(prop);
      } else {
         PMC<GunData, DefaultGunData> pmc = new PMC<>(this);
         this.pmc = pmc;
         this.vehiclePropertyKey = key;
         this.lastTimeStack = key == null ? this.stack.copy() : null;
         this.resolvedDataRevision = revision;
         this.jsonPropModifier.update(this.propertyOverrideString.get());
         this.jsonPropModifier.modifyProperty(pmc);
         this.item.modifyProperty(pmc);
         this.selectedFireModeInfo(pmc.get(GunProp.AVAILABLE_FIRE_MODES)).modifyProperty(pmc);
         this.selectedAmmoConsumer(pmc.get(GunProp.AMMO_CONSUMER)).modifyProperty(pmc);
         if (this.projectileBeltComponentOverride != null) {
            this.projectileBeltComponentOverride.modifyProjectileBeltProperties(pmc);
         }

         Collection $this$toTypedArray$iv = (Collection)Perk.Type.getEntries();
         int $i$f$toTypedArray = 0;
         Perk.Type[] installation = ((java.util.Collection<Perk.Type>)$this$toTypedArray$iv).toArray(new Perk.Type[0]);
         int var15 = 0;

         for (int var16 = installation.length; var15 < var16; var15++) {
            Perk.Type type = installation[var15];

            for (PerkInstance instance : this.perk.getInstances(type)) {
               instance.perk().modifyProperty(pmc);
            }
         }

         GunProp.Companion.modifyProperty(pmc);
         if (this.item instanceof VehicleGun) {
            DefaultGunData installationx = this.getDefault();
            if (!installationx.getOverheatEnabled()) {
               pmc.set(GunProp.OVERHEAT_ENABLED, false);
               pmc.set(GunProp.HEAT_PER_SHOOT, 0.0);
            }

            if (installationx.getBeltFed() && installationx.getMagazine() > 0) {
               pmc.set(GunProp.BELT_FED, true);
               pmc.set(GunProp.MAGAZINE, installationx.getMagazine());
               pmc.set(GunProp.NORMAL_RELOAD_TIME, installationx.getNormalReloadTime());
               pmc.set(GunProp.EMPTY_RELOAD_TIME, installationx.getEmptyReloadTime());
               pmc.set(GunProp.AMMO_COST_PER_SHOOT, installationx.getAmmoCostPerShoot());
               pmc.set(GunProp.PROJECTILE_AMOUNT, installationx.getProjectileAmount());
            }

            String vName = installationx.getName();
            if (vName != null && vName.toLowerCase(java.util.Locale.ROOT).contains("m163_vads")) {
               pmc.set(GunProp.MAGAZINE, 800);
               pmc.set(GunProp.OVERHEAT_ENABLED, false);
               pmc.set(GunProp.HEAT_PER_SHOOT, 0.0);
               pmc.set(GunProp.NATURAL_COOLDOWN, 100.0);
            }
         }

         return pmc.get(prop);
      }
   }

   public final boolean hasInfiniteBackupAmmo(@Nullable Entity shooter) {
      return shooter instanceof Player && ((Player)shooter).isCreative()
         || selectedAmmoConsumer$default(this, null, 1, null).getType() == AmmoConsumer.AmmoConsumeType.INFINITE
         || this.meleeOnly()
         || InventoryTool.hasCreativeAmmoBox(shooter);
   }

   public final boolean useBackpackAmmo() {
      return this.get(GunProp.MAGAZINE).intValue() <= 0;
   }

   public final double minZoom() {
      int scopeType = this.attachment.get(AttachmentType.SCOPE);
      return scopeType == 3 ? Math.max(this.getDefault().getMinZoom(), 1.25) : 1.25;
   }

   public final double maxZoom() {
      int scopeType = this.attachment.get(AttachmentType.SCOPE);
      return scopeType == 3 ? this.getDefault().getMaxZoom() : 114514.0;
   }

   public final double zoom() {
      return this.minZoom() >= this.maxZoom()
         ? this.get(GunProp.DEFAULT_ZOOM).doubleValue()
         : Mth.clamp(this.get(GunProp.DEFAULT_ZOOM).doubleValue(), this.minZoom(), this.maxZoom());
   }

   @JvmOverloads
   @NotNull
   public final AmmoConsumer selectedAmmoConsumer(@Nullable List<AmmoConsumer> consumers) {
      Collection var2 = consumers;
      return var2 == null || var2.isEmpty()
         ? AmmoConsumer.Companion.getINVALID()
         : (AmmoConsumer)consumers.get(RangesKt.coerceIn(this.selectedAmmoType.get(), (ClosedRange<Integer>)CollectionsKt.getIndices(consumers)));
   }

   // $VF: synthetic method
   public static AmmoConsumer selectedAmmoConsumer$default(GunData var0, List var1, int var2, Object var3) {
      if ((var2 & 1) != 0) {
         var1 = var0.get(GunProp.AMMO_CONSUMER);
      }

      return var0.selectedAmmoConsumer(var1);
   }

   @NotNull
   public final ProjectileBeltResolution resolveProjectileBelt() {
      ProjectileBeltProfile var10000 = this.get(GunProp.PROJECTILE_BELT);
      if (var10000 == null) {
         return new ProjectileBeltResolution(ProjectileBeltResolutionStatus.NONE, null, null, null, null, 0);
      } else {
         ProjectileBeltProfile belt = var10000;
         if (!belt.isValid()) {
            return new ProjectileBeltResolution(ProjectileBeltResolutionStatus.INVALID, null, null, null, ProjectileBeltResolutionFailure.INVALID_PROFILE, 0);
         } else {
            int slot = this.projectileBeltSlot();
            MixedBeltAmmoPool.SkipResolution skipped = MixedBeltAmmoPool.resolveNextRoundWithSkip(this, this.projectileBeltPhase.get(), slot);
            ProjectileBeltRound var34 = skipped != null ? skipped.round : belt.roundAt(ProjectileBeltFeed.roundIndex(this.projectileBeltPhase.get(), slot));
            if (skipped != null) {
               this.lastResolvedBeltItemId = skipped.itemId;
               this.lastResolvedBeltOffset = skipped.effectiveOffset;
            } else {
               this.lastResolvedBeltItemId = null;
               this.lastResolvedBeltOffset = 0;
            }
            if (var34 == null) {
               return new ProjectileBeltResolution(ProjectileBeltResolutionStatus.INVALID, null, null, null, ProjectileBeltResolutionFailure.INVALID_PHASE, 0);
            } else {
               ProjectileBeltRound round = var34;
               String var35 = round.getAmmo();
               GunData.ProjectileBeltAmmoResolution var36;
               if (var35 != null) {
                  String ammoIdentity = var35;
                  int $i$a$_let_GunData$resolveProjectileBelt$ammoResolution$1 = 0;
                  var36 = this.copyForProjectileBeltAmmo(ammoIdentity);
               } else {
                  var36 = null;
               }

               GunData.ProjectileBeltAmmoResolution ammoResolution = var36;
               if ((ammoResolution != null ? ammoResolution.getFailure() : null) != null) {
                  ProjectileBeltResolutionStatus var39 = ProjectileBeltResolutionStatus.INVALID;
                  ProjectileBeltRound var40 = round;
                  Object var41 = null;
                  CharSequence var29 = belt.getName();
                  CharSequence var43;
                  if (StringsKt.isBlank(var29)) {
                     Object var11 = null;
                     ProjectileBeltResolutionStatus var32 = var39;
                     int $i$a$_ifBlank_GunData$resolveProjectileBelt$1 = 0;
                     Object var33 = null;
                     var39 = var32;
                     var40 = round;
                     var41 = var11;
                     var43 = (CharSequence)var33;
                  } else {
                     var43 = var29;
                  }

                  String var44 = (String)var43;
                  ProjectileBeltResolutionFailure var10004 = ammoResolution.getFailure();
                  Object var13 = null;
                  byte var14 = 36;
                  byte var15 = 0;
                  ProjectileBeltResolutionFailure var16 = var10004;
                  String var17 = var44;
                  Object var18 = var41;
                  ProjectileBeltRound var19 = var40;
                  ProjectileBeltResolutionStatus var20 = var39;
                  return new ProjectileBeltResolution(var20, var19, (GunData)var18, var17, var16, 0);
               } else {
                  GunData var37 = null;
                  label41: {
                     if (ammoResolution != null) {
                        var37 = ammoResolution.getData();
                        if (var37 != null) {
                           break label41;
                        }
                     }

                     var37 = this;
                  }

                  GunData resolvedProjectileData = var37;
                  ProjectileBeltResolutionStatus var38 = ProjectileBeltResolutionStatus.READY;
                  ProjectileBeltRound var10001 = round;
                  GunData var10002 = resolvedProjectileData;
                  CharSequence var6 = belt.getName();
                  CharSequence var10003;
                  if (StringsKt.isBlank(var6)) {
                     ProjectileBeltResolutionStatus var9 = var38;
                     int $i$a$_ifBlank_GunData$resolveProjectileBelt$2 = 0;
                     Object var12 = null;
                     var38 = var9;
                     var10001 = round;
                     var10002 = resolvedProjectileData;
                     var10003 = (CharSequence)var12;
                  } else {
                     var10003 = var6;
                  }

                  String var42 = (String)var10003;
                  Object var21 = null;
                  byte var22 = 16;
                  Object var24 = null;
                  String var25 = var42;
                  GunData var26 = var10002;
                  ProjectileBeltRound var27 = var10001;
                  ProjectileBeltResolutionStatus var28 = var38;
                  return new ProjectileBeltResolution(
                     var28, var27, var26, var25, null, slot
                  );
               }
            }
         }
      }
   }

   public final int projectileBeltBarrels() {
      ShootPos shootPos = this.get(GunProp.SHOOT_POS);
      return shootPos.getBoundUpWithAmmoAmount() ? 1 : RangesKt.coerceAtLeast(shootPos.getPositions().size(), 1);
   }

   public final int projectileBeltSlot() {
      int barrels = this.projectileBeltBarrels();
      return barrels <= 1 ? 0 : Math.floorMod(this.fireIndex.get(), barrels);
   }

   @JvmOverloads
   public final int projectileBeltPhaseAfterShot(int firedSlot) {
      ProjectileBeltProfile var10000 = this.get(GunProp.PROJECTILE_BELT);
      if (var10000 == null) {
         return this.projectileBeltPhase.get();
      } else {
         ProjectileBeltProfile belt = var10000;
         int effectivePhase = this.projectileBeltPhase.get() + this.lastResolvedBeltOffset;
         return ProjectileBeltFeed.phaseAfterShot(effectivePhase, firedSlot, this.projectileBeltBarrels(), belt.cycleLength());
      }
   }

   // $VF: synthetic method
   public static int projectileBeltPhaseAfterShot$default(GunData var0, int var1, int var2, Object var3) {
      if ((var2 & 1) != 0) {
         var1 = var0.projectileBeltSlot();
      }

      return var0.projectileBeltPhaseAfterShot(var1);
   }

   public final void advanceProjectileBelt(int firedSlot) {
      ProjectileBeltProfile var10000 = this.get(GunProp.PROJECTILE_BELT);
      if (var10000 != null) {
         ProjectileBeltProfile belt = var10000;
         if (belt.cycleLength() <= 0) {
            this.projectileBeltPhase.reset();
         } else {
            this.projectileBeltPhase.set(this.projectileBeltPhaseAfterShot(firedSlot));
         }
         this.lastResolvedBeltOffset = 0;
      }
   }

   private final GunData.ProjectileBeltAmmoResolution copyForProjectileBeltAmmo(String ammoIdentity) {
      List consumers = this.get(GunProp.AMMO_CONSUMER);
      List componentConsumers = this.get(GunProp.PROJECTILE_BELT_AMMO_TYPE);
      if (consumers.isEmpty() && componentConsumers.isEmpty()) {
         return new GunData.ProjectileBeltAmmoResolution(null, ProjectileBeltResolutionFailure.EMPTY_CONSUMER_SET, 1, null);
      } else {
         HashSet seen = new HashSet(consumers.size() + componentConsumers.size());
         Object target = null;
         int targetIndex = 0;
         targetIndex = -1;
         boolean targetIsComponent = false;
         int index = 0;
         int consumer = consumers.size();

         while (true) {
            if (index >= consumer) {
               Iterator var21 = componentConsumers.iterator();

               while (true) {
                  if (!var21.hasNext()) {
                     if (target == null) {
                        return new GunData.ProjectileBeltAmmoResolution(null, ProjectileBeltResolutionFailure.MISSING_COMPONENT_TARGET, 1, null);
                     }

                     if (targetIsComponent) {
                        GunData var25 = this.copy();
                        int $i$a$_also_GunData$copyForProjectileBeltAmmo$resolved$1 = 0;
                        var25.projectileBeltComponentOverride = (AmmoConsumer)target;
                        var25.pmc = null;
                        var25.resolvedDataRevision = -1;
                        return new GunData.ProjectileBeltAmmoResolution(var25, null, 2, null);
                     }

                     index = RangesKt.coerceIn(this.selectedAmmoType.get(), (ClosedRange<Integer>)CollectionsKt.getIndices(consumers));
                     if (targetIndex == index) {
                        return new GunData.ProjectileBeltAmmoResolution(this, null, 2, null);
                     }

                     GunData var24 = this.copy();
                     int $i$a$_also_GunData$copyForProjectileBeltAmmo$1 = 0;
                     var24.selectedAmmoType.set(targetIndex);
                     Object var16 = null;
                     byte var17 = 2;
                     Object var18 = null;
                     return new GunData.ProjectileBeltAmmoResolution(var24, (ProjectileBeltResolutionFailure)var18, var17, (DefaultConstructorMarker)var16);
                  }

                  AmmoConsumer consumerx = (AmmoConsumer)var21.next();
                  String var30 = consumerx.getAmmo();
                  if (var30 == null) {
                     break;
                  }

                  String var12 = var30;
                  int $i$a$_takeIf_GunData$copyForProjectileBeltAmmo$identity$2 = 0;
                  var30 = !StringsKt.isBlank(var12) ? var12 : null;
                  if (var30 == null) {
                     break;
                  }

                  String identity = var30;
                  if (!seen.add(identity)) {
                     return new GunData.ProjectileBeltAmmoResolution(null, ProjectileBeltResolutionFailure.DUPLICATE_CONSUMER_IDENTITY, 1, null);
                  }

                  if (Intrinsics.areEqual(identity, ammoIdentity)) {
                     if (target != null) {
                        return new GunData.ProjectileBeltAmmoResolution(null, ProjectileBeltResolutionFailure.DUPLICATE_CONSUMER_IDENTITY, 1, null);
                     }

                     target = consumerx;
                     targetIsComponent = true;
                  }
               }

               return new GunData.ProjectileBeltAmmoResolution(null, ProjectileBeltResolutionFailure.BLANK_CONSUMER_IDENTITY, 1, null);
            }

            AmmoConsumer consumerxx = (AmmoConsumer)consumers.get(index);
            String var10000 = consumerxx.getAmmo();
            if (var10000 == null) {
               break;
            }

            String it = var10000;
            int $i$a$_takeIf_GunData$copyForProjectileBeltAmmo$identity$1 = 0;
            var10000 = !StringsKt.isBlank(it) ? it : null;
            if (var10000 == null) {
               break;
            }

            String identityx = var10000;
            if (!seen.add(identityx)) {
               return new GunData.ProjectileBeltAmmoResolution(null, ProjectileBeltResolutionFailure.DUPLICATE_CONSUMER_IDENTITY, 1, null);
            }

            if (Intrinsics.areEqual(identityx, ammoIdentity)) {
               target = consumerxx;
               targetIndex = index;
            }

            index++;
         }

         return new GunData.ProjectileBeltAmmoResolution(null, ProjectileBeltResolutionFailure.BLANK_CONSUMER_IDENTITY, 1, null);
      }
   }

   public final void changeAmmoConsumer(int index, @Nullable Entity ammoSupplier) {
      changeAmmoConsumerWithResult$default(this, index, ammoSupplier, null, 4, null);
   }

   @JvmOverloads
   @NotNull
   public final ReloadTransitionResult changeAmmoConsumerWithResult(int index, @Nullable Entity ammoSupplier, @NotNull ReloadTransitionPolicy policy) {
      Intrinsics.checkNotNullParameter(policy, "policy");
      List consumers = this.get(GunProp.AMMO_CONSUMER);
      int previousIndex = this.selectedAmmoType.get();
      ReloadState previousState = this.reload.state();
      int previousRemainingTicks = this.reload.time();
      if (consumers.isEmpty()) {
         return this.unchangedAmmoConsumerResult(previousState, previousRemainingTicks, previousIndex);
      } else {
         int targetIndex = RangesKt.coerceIn(index, (ClosedRange<Integer>)CollectionsKt.getIndices(consumers));
         if (targetIndex == previousIndex) {
            return this.unchangedAmmoConsumerResult(previousState, previousRemainingTicks, previousIndex);
         } else {
            boolean wasReloading = this.reloading();
            boolean hadMagazineAmmo = this.ammo.get() > 0;
            int restoredRounds = 0;
            if (!(ammoSupplier instanceof Player) || !((Player)ammoSupplier).isCreative()) {
               AmmoConsumer currentConsumer = this.selectedAmmoConsumer(consumers);
               AmmoConsumer targetConsumer = (AmmoConsumer)consumers.get(targetIndex);
               String currentSlot = currentConsumer.getAmmoSlot();
               String targetSlot = targetConsumer.getAmmoSlot();
               if (Intrinsics.areEqual(currentSlot, targetSlot) && targetConsumer.getShouldUnload()) {
                  if (ammoSupplier != null) {
                     this.withdrawAmmoWithResult(ammoSupplier);
                  }

                  if (this.storedAmmoRounds() > 0L) {
                     return this.unchangedAmmoConsumerResult(previousState, previousRemainingTicks, previousIndex);
                  }
               } else {
                  int ammo = this.ammo.get();
                  int virtualAmmo = this.virtualAmmo.get();
                  this.ammoSlot.set(currentSlot, ammo, virtualAmmo);
                  this.ammo.set(this.ammoSlot.getAmmo(targetSlot));
                  this.virtualAmmo.set(this.ammoSlot.getVirtualAmmo(targetSlot));
                  this.ammoSlot.reset(targetSlot);
                  restoredRounds = this.ammo.get();
               }
            }

            this.selectedAmmoType.set(targetIndex);
            if (ammoSupplier instanceof Player && ((Player)ammoSupplier).isCreative()) {
               this.ammo.set(this.get(GunProp.MAGAZINE).intValue());
            }

            this.item.whenNoAmmo(this);
            this.closeHammer.set(false);
            this.fireIndex.reset();
            ReloadTransitionResult transition = this.applyReloadTransition(
               ReloadTransitionCause.AMMO_CONSUMER_CHANGE,
               policy.forConsumerSwitch(wasReloading, hadMagazineAmmo),
               true,
               previousState,
               previousRemainingTicks,
               previousIndex,
               targetIndex
            );
            if (transition.reloadRequested() && restoredRounds <= 0) {
               this.reload.markFullChange();
            }

            return transition;
         }
      }
   }

   // $VF: synthetic method
   public static ReloadTransitionResult changeAmmoConsumerWithResult$default(
      GunData var0, int var1, Entity var2, ReloadTransitionPolicy var3, int var4, Object var5
   ) {
      if ((var4 & 4) != 0) {
         var3 = ReloadTransitionPolicy.LEGACY;
      }

      return var0.changeAmmoConsumerWithResult(var1, var2, var3);
   }

   private final ReloadTransitionResult unchangedAmmoConsumerResult(ReloadState previousState, int previousRemainingTicks, int previousIndex) {
      return new ReloadTransitionResult(
         ReloadTransitionCause.AMMO_CONSUMER_CHANGE, ReloadTransitionMode.NO_CHANGE, previousState, previousRemainingTicks, 0, previousIndex, previousIndex
      );
   }

   public final void resetStatus() {
      this.resetStatusWithResult();
   }

   @NotNull
   public final ReloadTransitionResult resetStatusWithResult() {
      ReloadState previousState = this.reload.state();
      int previousRemainingTicks = this.reload.time();
      return applyReloadTransition$default(
         this, ReloadTransitionCause.STATUS_RESET, ReloadTransitionAction.RESET, false, previousState, previousRemainingTicks, null, null, 96, null
      );
   }

   private final void resetStatusInternal() {
      this.reload.getStage().reset();
      this.reload.setState(ReloadState.NOT_RELOADING);
      this.reload.iterativeLoadTimer.reset();
      this.reload.reloadTimer.reset();
      this.reload.finishTimer.reset();
      this.reload.prepareTimer.reset();
      this.reload.prepareLoadTimer.reset();
      this.reload.reloadStarter.finish();
      this.reload.singleReloadStarter.finish();
      this.reload.clearPendingProgress();
      this.reload.clearFullChange();
      this.bolt.actionTimer.reset();
      this.bolt.needed.reset();
      this.charge.starter.finish();
      this.charge.timer.reset();
   }

   private final ReloadTransitionResult applyReloadTransition(
      ReloadTransitionCause cause,
      ReloadTransitionAction action,
      boolean resetBeforeStart,
      ReloadState previousState,
      int previousRemainingTicks,
      Integer previousAmmoConsumerIndex,
      Integer selectedAmmoConsumerIndex
   ) {
      switch (action.getMode()) {
         case NO_CHANGE:
            break;
         case RESET:
            this.resetStatusInternal();
            break;
         case START_RELOAD:
            if (resetBeforeStart) {
               this.resetStatusInternal();
            }

            this.reload.setPendingProgressPercent(action.getProgressPercent());
            this.reload.reloadStarter.markStart();
            break;
         default:
            throw new NoWhenBranchMatchedException();
      }

      return new ReloadTransitionResult(
         cause, action.getMode(), previousState, previousRemainingTicks, action.getProgressPercent(), previousAmmoConsumerIndex, selectedAmmoConsumerIndex
      );
   }

   // $VF: synthetic method
   static ReloadTransitionResult applyReloadTransition$default(
      GunData var0,
      ReloadTransitionCause var1,
      ReloadTransitionAction var2,
      boolean var3,
      ReloadState var4,
      int var5,
      Integer var6,
      Integer var7,
      int var8,
      Object var9
   ) {
      if ((var8 & 32) != 0) {
         var6 = null;
      }

      if ((var8 & 64) != 0) {
         var7 = null;
      }

      return var0.applyReloadTransition(var1, var2, var3, var4, var5, var6, var7);
   }

   @JvmOverloads
   @NotNull
   public final FireModeInfo selectedFireModeInfo(@Nullable List<FireModeInfo> fireModes) {
      Collection var2 = fireModes;
      return var2 == null || var2.isEmpty()
         ? new FireModeInfo()
         : (FireModeInfo)fireModes.get(RangesKt.coerceIn(this.selectedFireMode.get(), (ClosedRange<Integer>)CollectionsKt.getIndices(fireModes)));
   }

   // $VF: synthetic method
   public static FireModeInfo selectedFireModeInfo$default(GunData var0, List var1, int var2, Object var3) {
      if ((var2 & 1) != 0) {
         var1 = var0.get(GunProp.AVAILABLE_FIRE_MODES);
      }

      return var0.selectedFireModeInfo(var1);
   }

   public final boolean shouldStartReloading(@Nullable Entity entity) {
      return !this.reloading() && !this.useBackpackAmmo() && !this.hasEnoughAmmoToShoot(entity) && this.hasBackupAmmo(entity);
   }

   public final boolean shouldStartBolt() {
      return this.bolt.actionTimer.get() == 0 && this.bolt.needed.get();
   }

   public final void startReload() {
      this.startReloadWithResult();
   }

   @NotNull
   public final ReloadTransitionResult startReloadWithResult() {
      ReloadState previousState = this.reload.state();
      int previousRemainingTicks = this.reload.time();
      return applyReloadTransition$default(
         this,
         ReloadTransitionCause.DIRECT_REQUEST,
         ReloadTransitionAction.Companion.startAtProgress(this.reload.pendingProgressPercent()),
         false,
         previousState,
         previousRemainingTicks,
         null,
         null,
         96,
         null
      );
   }

   public final void startBolt() {
      this.bolt.actionTimer.set(this.get(GunProp.BOLT_ACTION_TIME).intValue() + 1);
   }

   public final boolean hasBackupAmmo(@Nullable Entity entity) {
      return this.countBackupAmmo(entity) > 0;
   }

   public final int countBackupAmmo(@Nullable Entity entity) {
      if (entity == null) {
         return this.virtualAmmo.get();
      } else {
         return (!(entity instanceof Player) || !((Player)entity).isCreative()) && !InventoryTool.hasCreativeAmmoBox(entity)
            ? this.countBackupAmmoWithoutCreative(entity)
            : Integer.MAX_VALUE;
      }
   }

   public final int countBackupAmmoWithoutCreative(@NotNull Entity entity) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      if (MixedBeltAmmoPool.isMixedBelt(this)) {
         return MixedBeltAmmoPool.countBackupTotal(this, entity, null);
      }
      return Math.toIntExact(
         Math.min(
            (long)this.countBackupAmmoItem(entity) * selectedAmmoConsumer$default(this, null, 1, null).getLoadAmount() + this.virtualAmmo.get(), 2147483647L
         )
      );
   }

   public final int countBackupAmmo(@Nullable IItemHandler handler) {
      if (handler == null) {
         return MixedBeltAmmoPool.isMixedBelt(this) ? MixedBeltAmmoPool.totalBuffer(this) : this.virtualAmmo.get();
      } else {
         if (MixedBeltAmmoPool.isMixedBelt(this)) {
            return MixedBeltAmmoPool.countBackupTotal(this, null, handler);
         }
         return InventoryTool.hasCreativeAmmoBox(handler)
            ? Integer.MAX_VALUE
            : Math.toIntExact(
               Math.min(
                  (long)this.countBackupAmmoItem(handler) * selectedAmmoConsumer$default(this, null, 1, null).getLoadAmount() + this.virtualAmmo.get(),
                  2147483647L
               )
            );
      }
   }

   public final int countBackupAmmoItem(@Nullable Entity entity) {
      return selectedAmmoConsumer$default(this, null, 1, null).count(this, entity);
   }

   public final int countBackupAmmoItem(@Nullable IItemHandler handler) {
      return selectedAmmoConsumer$default(this, null, 1, null).count(this, handler);
   }

   public final void consumeBackupAmmo(@Nullable Entity entity, int count) {
      int remaining = this.consumeVirtualBackupAmmo(
         count, entity instanceof Player && ((Player)entity).isCreative() || InventoryTool.hasCreativeAmmoBox(entity)
      );
      if (entity != null) {
         if (remaining > 0) {
            int $i$f$consumeSourceAmmo = 0;
            AmmoConsumer consumer$iv = selectedAmmoConsumer$default(this, null, 1, null);
            int loadAmount$iv = consumer$iv.getLoadAmount();
            int remainder$iv = remaining % loadAmount$iv;
            if (remainder$iv == 0) {
               int excessRounds$iv = remaining / loadAmount$iv;
               int $i$a$_consumeSourceAmmo_GunData$consumeBackupAmmo$1 = 0;
               consumer$iv.consume(this, entity, excessRounds$iv);
            } else {
               int excessRounds$iv = remaining / loadAmount$iv + 1;
               int $i$a$_consumeSourceAmmo_GunData$consumeBackupAmmo$1 = 0;
               int consumed$iv = consumer$iv.consume(this, entity, excessRounds$iv);
               excessRounds$iv = consumed$iv * loadAmount$iv - remaining;
               if (excessRounds$iv >= 0) {
                  this.virtualAmmo.add(excessRounds$iv);
               }
            }
         }
      }
   }

   public final void consumeBackupAmmo(@Nullable IItemHandler handler, int count) {
      int remaining = this.consumeVirtualBackupAmmo(count, InventoryTool.hasCreativeAmmoBox(handler));
      if (handler != null) {
         if (remaining > 0) {
            int $i$f$consumeSourceAmmo = 0;
            AmmoConsumer consumer$iv = selectedAmmoConsumer$default(this, null, 1, null);
            int loadAmount$iv = consumer$iv.getLoadAmount();
            int remainder$iv = remaining % loadAmount$iv;
            if (remainder$iv == 0) {
               int excessRounds$iv = remaining / loadAmount$iv;
               int $i$a$_consumeSourceAmmo_GunData$consumeBackupAmmo$2 = 0;
               consumer$iv.consume(this, handler, excessRounds$iv);
            } else {
               int excessRounds$iv = remaining / loadAmount$iv + 1;
               int $i$a$_consumeSourceAmmo_GunData$consumeBackupAmmo$2 = 0;
               int consumed$iv = consumer$iv.consume(this, handler, excessRounds$iv);
               excessRounds$iv = consumed$iv * loadAmount$iv - remaining;
               if (excessRounds$iv >= 0) {
                  this.virtualAmmo.add(excessRounds$iv);
               }
            }
         }
      }
   }

   private final int consumeVirtualBackupAmmo(int count, boolean hasInfiniteAmmo) {
      if (count > 0 && !hasInfiniteAmmo) {
         int consumed = Math.min(RangesKt.coerceAtLeast(this.virtualAmmo.get(), 0), count);
         if (consumed > 0) {
            this.virtualAmmo.add(-consumed);
            this.save();
         }

         return count - consumed;
      } else {
         return 0;
      }
   }

   private final void consumeSourceAmmo(int count, Function2<? super AmmoConsumer, ? super Integer, Integer> consumeItems) {
      int $i$f$consumeSourceAmmo = 0;
      AmmoConsumer consumer = selectedAmmoConsumer$default(this, null, 1, null);
      int loadAmount = consumer.getLoadAmount();
      int remainder = count % loadAmount;
      if (remainder == 0) {
         consumeItems.invoke(consumer, count / loadAmount);
      } else {
         int consumed = ((Number)consumeItems.invoke(consumer, count / loadAmount + 1)).intValue();
         int excessRounds = consumed * loadAmount - count;
         if (excessRounds >= 0) {
            this.virtualAmmo.add(excessRounds);
         }
      }
   }

   public final int currentAvailableShots(@Nullable Entity entity) {
      int ammoCost = this.get(GunProp.AMMO_COST_PER_SHOOT).intValue();
      return ammoCost <= 0 ? Integer.MAX_VALUE : this.currentAvailableAmmo(entity) / ammoCost;
   }

   public final int currentAvailableAmmo(@Nullable Entity entity) {
      return this.useBackpackAmmo() ? this.countBackupAmmo(entity) : this.ammo.get();
   }

   public final boolean hasEnoughAmmoToShoot(@Nullable Entity entity) {
      return this.get(GunProp.AMMO_COST_PER_SHOOT).intValue() <= this.currentAvailableAmmo(entity);
   }

   @JvmOverloads
   public final void reloadAmmo(@Nullable Entity entity, boolean extraOne) {
      if (!this.useBackpackAmmo()) {
         if (MixedBeltAmmoPool.isMixedBelt(this) && MixedBeltAmmoPool.reloadMixedBelt(this, entity, extraOne)) {
            if (this.get(GunProp.BOLT_ACTION_TIME).intValue() > 0 && this.ammo.get() == 0) {
               this.bolt.needed.set(false);
            }
            return;
         }
         int mag = this.get(GunProp.MAGAZINE).intValue();
         int ammo = this.ammo.get();
         int ammoNeeded = mag - ammo + (extraOne ? 1 : 0);
         if (ammo == 0 && this.get(GunProp.BOLT_ACTION_TIME).intValue() > 0) {
            this.bolt.needed.set(false);
         }

         int available = this.countBackupAmmo(entity);
         int ammoToAdd = Math.min(ammoNeeded, available);
         this.consumeBackupAmmo(entity, ammoToAdd);
         this.ammo.set(ammo + ammoToAdd);
         this.reload.setState(ReloadState.NOT_RELOADING);
         this.fireIndex.reset();
      }
   }

   // $VF: synthetic method
   public static void reloadAmmo$default(GunData var0, Entity var1, boolean var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = false;
      }

      var0.reloadAmmo(var1, var2);
   }

   public final boolean canShoot(@Nullable Entity shooter) {
      return this.item.canShoot(this, shooter);
   }

   public final void shoot(@NotNull ServerLevel level, @NotNull Vec3 shootPosition, @NotNull Vec3 shootDirection, double spread, boolean zoom) {
      Intrinsics.checkNotNullParameter(level, "level");
      Intrinsics.checkNotNullParameter(shootPosition, "shootPosition");
      Intrinsics.checkNotNullParameter(shootDirection, "shootDirection");
      this.item.shoot(level, shootPosition, shootDirection, this, spread, zoom, null);
   }

   public final void shoot(@NotNull Entity entity, double spread, boolean zoom, @Nullable UUID uuid) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      this.item.shoot(this, entity, spread, zoom, uuid);
   }

   public final void shoot(@NotNull Entity entity, double spread, boolean zoom, @Nullable UUID uuid, @Nullable Vec3 targetPos) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      this.item.shoot(this, entity, spread, zoom, uuid, targetPos);
   }

   public final void shoot(@NotNull ShootParameters parameters) {
      Intrinsics.checkNotNullParameter(parameters, "parameters");
      this.item.shoot(parameters);
   }

   @NotNull
   public final ShotResult shootWithResult(@NotNull ShootParameters parameters) {
      Intrinsics.checkNotNullParameter(parameters, "parameters");
      return this.item.shootWithResult(parameters);
   }

   public final void tick(@Nullable Entity shooter, boolean inMainHand) {
      GunEventHandler.INSTANCE.gunTick(shooter, this, inMainHand);
      this.reload.applyPendingProgress();
   }

   public final void withdrawAmmo(@NotNull Entity ammoSupplier) {
      Intrinsics.checkNotNullParameter(ammoSupplier, "ammoSupplier");
      this.withdrawAmmoWithResult(ammoSupplier);
   }

   public final int withdrawAmmoCount() {
      int loadAmount = RangesKt.coerceAtLeast(selectedAmmoConsumer$default(this, null, 1, null).getLoadAmount(), 1);
      return (int)Math.min(this.storedAmmoRounds() / loadAmount, 2147483647L);
   }

   public final void withdrawAmmo(@NotNull IItemHandler handler) {
      Intrinsics.checkNotNullParameter(handler, "handler");
      if (MixedBeltAmmoPool.withdrawMixedBelt(this, null, handler)) {
         return;
      }
      long maxRounds$iv = Long.MAX_VALUE;
      int $i$f$withdrawRepresentableAmmo = 0;
      AmmoConsumer consumer$iv = selectedAmmoConsumer$default(this, null, 1, null);
      int loadAmount$iv = RangesKt.coerceAtLeast(consumer$iv.getLoadAmount(), 1);
      long roundsToReturn$iv = Math.min(this.storedAmmoRounds(), RangesKt.coerceAtLeast(maxRounds$iv, 0L));
      int itemAmount$iv = (int)Math.min(roundsToReturn$iv / loadAmount$iv, 2147483647L);
      if (itemAmount$iv <= 0) {
         long var10000 = 0L;
      } else {
         int $i$a$_withdrawRepresentableAmmo_GunData$withdrawAmmo$1 = 0;
         int returnedItems$iv = RangesKt.coerceIn(consumer$iv.withdraw(handler, itemAmount$iv), 0, itemAmount$iv);
         long returnedRounds$iv = (long)returnedItems$iv * loadAmount$iv;
         this.removeStoredAmmoRounds(returnedRounds$iv);
      }
   }

   public final int withdrawAmmoRounds(@NotNull Entity ammoSupplier, int maxRounds) {
      Intrinsics.checkNotNullParameter(ammoSupplier, "ammoSupplier");
      if (MixedBeltAmmoPool.hasActivePool(this) || MixedBeltAmmoPool.totalBuffer(this) > 0) {
         int before = MixedBeltAmmoPool.totalLoaded(this) + MixedBeltAmmoPool.totalBuffer(this);
         MixedBeltAmmoPool.withdrawMixedBelt(this, ammoSupplier, null);
         int after = MixedBeltAmmoPool.totalLoaded(this) + MixedBeltAmmoPool.totalBuffer(this);
         return Math.max(0, before - after);
      }
      long maxRounds$iv = RangesKt.coerceAtLeast(maxRounds, 0);
      int $i$f$withdrawRepresentableAmmo = 0;
      AmmoConsumer consumer$iv = selectedAmmoConsumer$default(this, null, 1, null);
      int loadAmount$iv = RangesKt.coerceAtLeast(consumer$iv.getLoadAmount(), 1);
      long roundsToReturn$iv = Math.min(this.storedAmmoRounds(), RangesKt.coerceAtLeast(maxRounds$iv, 0L));
      int itemAmount$iv = (int)Math.min(roundsToReturn$iv / loadAmount$iv, 2147483647L);
      long var10000;
      if (itemAmount$iv <= 0) {
         var10000 = 0L;
      } else {
         int $i$a$_withdrawRepresentableAmmo_GunData$withdrawAmmoRounds$1 = 0;
         int returnedItems$iv = RangesKt.coerceIn(consumer$iv.withdraw(ammoSupplier, itemAmount$iv), 0, itemAmount$iv);
         long returnedRounds$iv = (long)returnedItems$iv * loadAmount$iv;
         this.removeStoredAmmoRounds(returnedRounds$iv);
         var10000 = returnedRounds$iv;
      }

      return (int)var10000;
   }

   private final long withdrawAmmoWithResult(Entity ammoSupplier) {
      if (MixedBeltAmmoPool.hasActivePool(this) || MixedBeltAmmoPool.totalBuffer(this) > 0) {
         int before = MixedBeltAmmoPool.totalLoaded(this) + MixedBeltAmmoPool.totalBuffer(this);
         MixedBeltAmmoPool.withdrawMixedBelt(this, ammoSupplier, null);
         int after = MixedBeltAmmoPool.totalLoaded(this) + MixedBeltAmmoPool.totalBuffer(this);
         return Math.max(0L, before - after);
      }
      long maxRounds$iv = Long.MAX_VALUE;
      int $i$f$withdrawRepresentableAmmo = 0;
      AmmoConsumer consumer$iv = selectedAmmoConsumer$default(this, null, 1, null);
      int loadAmount$iv = RangesKt.coerceAtLeast(consumer$iv.getLoadAmount(), 1);
      long roundsToReturn$iv = Math.min(this.storedAmmoRounds(), RangesKt.coerceAtLeast(maxRounds$iv, 0L));
      int itemAmount$iv = (int)Math.min(roundsToReturn$iv / loadAmount$iv, 2147483647L);
      long var10000;
      if (itemAmount$iv <= 0) {
         var10000 = 0L;
      } else {
         int $i$a$_withdrawRepresentableAmmo_GunData$withdrawAmmoWithResult$1 = 0;
         int returnedItems$iv = RangesKt.coerceIn(consumer$iv.withdraw(ammoSupplier, itemAmount$iv), 0, itemAmount$iv);
         long returnedRounds$iv = (long)returnedItems$iv * loadAmount$iv;
         this.removeStoredAmmoRounds(returnedRounds$iv);
         var10000 = returnedRounds$iv;
      }

      return var10000;
   }

   private final long withdrawRepresentableAmmo(long maxRounds, Function2<? super AmmoConsumer, ? super Integer, Integer> withdrawItems) {
      int $i$f$withdrawRepresentableAmmo = 0;
      AmmoConsumer consumer = selectedAmmoConsumer$default(this, null, 1, null);
      int loadAmount = RangesKt.coerceAtLeast(consumer.getLoadAmount(), 1);
      long roundsToReturn = Math.min(this.storedAmmoRounds(), RangesKt.coerceAtLeast(maxRounds, 0L));
      int itemAmount = (int)Math.min(roundsToReturn / loadAmount, 2147483647L);
      if (itemAmount <= 0) {
         return 0L;
      } else {
         int returnedItems = RangesKt.coerceIn(((Number)withdrawItems.invoke(consumer, itemAmount)).intValue(), 0, itemAmount);
         long returnedRounds = (long)returnedItems * loadAmount;
         this.removeStoredAmmoRounds(returnedRounds);
         return returnedRounds;
      }
   }

   private final long storedAmmoRounds() {
      return (long)RangesKt.coerceAtLeast(this.ammo.get(), 0) + RangesKt.coerceAtLeast(this.virtualAmmo.get(), 0);
   }

   private final void removeStoredAmmoRounds(long rounds) {
      long remaining = Math.min(RangesKt.coerceAtLeast(rounds, 0L), this.storedAmmoRounds());
      long magazineRounds = Math.min((long)RangesKt.coerceAtLeast(this.ammo.get(), 0), remaining);
      if (magazineRounds > 0L) {
         this.ammo.add(-((int)magazineRounds));
         remaining -= magazineRounds;
      }

      long virtualRounds = Math.min((long)RangesKt.coerceAtLeast(this.virtualAmmo.get(), 0), remaining);
      if (virtualRounds > 0L) {
         this.virtualAmmo.add(-((int)virtualRounds));
      }
   }

   @NotNull
   public final List<Perk> availablePerks() {
      return this.get(GunProp.AVAILABLE_PERKS);
   }

   public final boolean canApplyPerk(@NotNull Perk perk) {
      Intrinsics.checkNotNullParameter(perk, "perk");
      return this.availablePerks().contains(perk);
   }

   @NotNull
   public final DamageReduce getRawDamageReduce() {
      return this.getDefault().getDamageReduce();
   }

   public final double getDamageReduceRate() {
      Collection $this$toTypedArray$iv = (Collection)Perk.Type.getEntries();
      int $i$f$toTypedArray = 0;
      Perk.Type[] var1 = ((java.util.Collection<Perk.Type>)$this$toTypedArray$iv).toArray(new Perk.Type[0]);
      int var14 = 0;

      for (int var15 = var1.length; var14 < var15; var14++) {
         Perk.Type type = var1[var14];
         Iterator var5 = this.perk.getInstances(type).iterator();
         Double var10000;
         if (!var5.hasNext()) {
            var10000 = null;
         } else {
            PerkInstance it = (PerkInstance)var5.next();
            int $i$a$_minOfOrNull_GunData$damageReduceRate$1 = 0;
            double var8 = it.perk().getModifiedDamageReduceRate(this.getRawDamageReduce());

            while (var5.hasNext()) {
               PerkInstance itx = (PerkInstance)var5.next();
               int $i$a$_minOfOrNull_GunData$damageReduceRate$1x = 0;
               double var12 = itx.perk().getModifiedDamageReduceRate(this.getRawDamageReduce());
               var8 = Math.min(var8, var12);
            }

            var10000 = var8;
         }

         if (var10000 != null) {
            return var10000;
         }
      }

      return this.getRawDamageReduce().getRate();
   }

   public final double getDamageReduceMinDistance() {
      Collection $this$toTypedArray$iv = (Collection)Perk.Type.getEntries();
      int $i$f$toTypedArray = 0;
      Perk.Type[] var1 = ((java.util.Collection<Perk.Type>)$this$toTypedArray$iv).toArray(new Perk.Type[0]);
      int var14 = 0;

      for (int var15 = var1.length; var14 < var15; var14++) {
         Perk.Type type = var1[var14];
         Iterator var5 = this.perk.getInstances(type).iterator();
         Double var10000;
         if (!var5.hasNext()) {
            var10000 = null;
         } else {
            PerkInstance it = (PerkInstance)var5.next();
            int $i$a$_minOfOrNull_GunData$damageReduceMinDistance$1 = 0;
            double var8 = it.perk().getModifiedDamageReduceMinDistance(this.getRawDamageReduce());

            while (var5.hasNext()) {
               PerkInstance itx = (PerkInstance)var5.next();
               int $i$a$_minOfOrNull_GunData$damageReduceMinDistance$1x = 0;
               double var12 = itx.perk().getModifiedDamageReduceMinDistance(this.getRawDamageReduce());
               var8 = Math.min(var8, var12);
            }

            var10000 = var8;
         }

         if (var10000 != null) {
            return var10000;
         }
      }

      return this.getRawDamageReduce().getMinDistance();
   }

   public final boolean meleeOnly() {
      return this.get(GunProp.PROJECTILE_AMOUNT).intValue() <= 0 && this.get(GunProp.MELEE_DAMAGE).doubleValue() > 0.0;
   }

   public final boolean isShotgun() {
      return this.get(GunProp.PROJECTILE_AMOUNT).intValue() > 1;
   }

   @NotNull
   public final Vec3 firePosition() {
      ShootPos shootPos = this.get(GunProp.SHOOT_POS);
      Vec3 var10000 = this.selectedMuzzleValue(shootPos.getPositions(), shootPos.getPositions().size(), shootPos.getBoundUpWithAmmoAmount());
      if (var10000 == null) {
         var10000 = Vec3.ZERO;
         Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
      }

      return var10000;
   }

   @NotNull
   public final Vec3 firePositionForHud() {
      Vec3 var10000 = this.get(GunProp.SHOOT_POS).getShootPositionForHud();
      if (var10000 == null) {
         var10000 = this.firePosition();
      }

      return var10000;
   }

   @Nullable
   public final String firePositionAttachment() {
      ShootPos it = this.get(GunProp.SHOOT_POS);
      int $i$a$_let_GunData$firePositionAttachment$1 = 0;
      return this.positionAttachment(it, it.getMuzzleAttachments());
   }

   @Nullable
   public final Integer firePositionSlot() {
      ShootPos it = this.get(GunProp.SHOOT_POS);
      int $i$a$_let_GunData$firePositionSlot$1 = 0;
      return this.selectedMuzzleIndex(it.getPositions().size(), it.getBoundUpWithAmmoAmount());
   }

   @NotNull
   public final StringOrVec3 fireDirection() {
      ShootPos shootPos = this.get(GunProp.SHOOT_POS);
      StringOrVec3 var10000 = this.selectedMuzzleValue(shootPos.getDirections(), shootPos.getDirections().size(), false);
      if (var10000 == null) {
         var10000 = new StringOrVec3("Default");
      }

      return var10000;
   }

   @Nullable
   public final String fireDirectionAttachment() {
      ShootPos it = this.get(GunProp.SHOOT_POS);
      int $i$a$_let_GunData$fireDirectionAttachment$1 = 0;
      return this.directionAttachment(it, it.getMuzzleDirectionAttachments());
   }

   @Nullable
   public final Integer fireDirectionSlot() {
      ShootPos it = this.get(GunProp.SHOOT_POS);
      int $i$a$_let_GunData$fireDirectionSlot$1 = 0;
      return this.selectedMuzzleIndex(it.getDirections().size(), false);
   }

   @Nullable
   public final String fireEffectAttachment() {
      ShootPos it = this.get(GunProp.SHOOT_POS);
      int $i$a$_let_GunData$fireEffectAttachment$1 = 0;
      return this.positionAttachment(it, it.getEffectAttachments());
   }

   @Nullable
   public final String fireEffectDirectionAttachment() {
      ShootPos it = this.get(GunProp.SHOOT_POS);
      int $i$a$_let_GunData$fireEffectDirectionAttachment$1 = 0;
      return this.directionAttachment(it, it.getEffectDirectionAttachments());
   }

   @Nullable
   public final StringOrVec3 fireDirectionForHud() {
      return this.get(GunProp.SHOOT_POS).getShootDirectionForHud();
   }

   private final String positionAttachment(ShootPos shootPos, List<String> list) {
      return this.selectedMuzzleValue(list, shootPos.getPositions().size(), shootPos.getBoundUpWithAmmoAmount());
   }

   private final String directionAttachment(ShootPos shootPos, List<String> list) {
      return this.selectedMuzzleValue(list, shootPos.getDirections().size(), false);
   }

   private final <T> T selectedMuzzleValue(List<? extends T> values, int sourceSize, boolean boundToAmmo) {
      if (values.isEmpty()) {
         return null;
      } else {
         Integer var10000 = this.selectedMuzzleIndex(sourceSize, boundToAmmo);
         if (var10000 != null) {
            int index = var10000;
            return (T)CollectionsKt.getOrNull(values, index);
         } else {
            return null;
         }
      }
   }

   private final Integer selectedMuzzleIndex(int sourceSize, boolean boundToAmmo) {
      if (sourceSize <= 0) {
         return null;
      } else {
         return boundToAmmo ? RangesKt.coerceIn(this.ammo.get() - 1, 0, sourceSize - 1) : Math.floorMod(this.fireIndex.get(), sourceSize);
      }
   }

   @NotNull
   public final LazyOptional<IEnergyStorage> getEnergyProvider(@Nullable Entity ammoSupplier) {
      return this.item.getEnergyProvider(this, ammoSupplier);
   }

   public final void shakePlayers(@Nullable Entity source) {
      if (source != null) {
         Vec3 var10000 = this.get(GunProp.SHOOT_SHAKE);
         if (var10000 != null) {
            Vec3 shootShake = var10000;
            ShakeClientMessage.Companion.sendToNearbyPlayers(source, shootShake.x, shootShake.y, shootShake.z);
         }
      }
   }

   public final boolean canAdjustZoom() {
      return this.item.canAdjustZoom(this);
   }

   public final boolean canSwitchScope() {
      return this.item.canSwitchScope(this);
   }

   public final boolean reloading() {
      return this.reload.state() != ReloadState.NOT_RELOADING;
   }

   public final boolean charging() {
      return this.charge.time() > 0;
   }

   public final void save() {
   }

   @Override
   public boolean equals(@Nullable Object other) {
      return !(other instanceof GunData) ? false : MinecraftUtil.sameWith(((GunData)other).stack, this.stack);
   }

   @NotNull
   public final GunData copy() {
      GunData it = this;
      ThreadLocal var4 = copySource;
      int $i$a$_takeIf_GunData$copy$1 = 0;
      boolean var5 = this.projectileBeltComponentOverride == null && this.propertyCacheValid();
      var4.set(var5 ? this : null);

      GunData var8;
      try {
         GunData.Companion var10000 = Companion;
         ItemStack var10001 = this.stack.copy();
         Intrinsics.checkNotNullExpressionValue(var10001, "copy(...)");
         var8 = var10000.from(var10001, this.defaultDataSupplier);
         $i$a$_takeIf_GunData$copy$1 = 0;
         var8.vehicleWeaponIdentity = this.vehicleWeaponIdentity;
         var8 = var8;
      } finally {
         copySource.remove();
      }

      return var8;
   }

   private final boolean propertyCacheValid() {
      if (this.pmc == null) {
         return false;
      } else {
         GunData.VehiclePropertyKey key = this.vehiclePropertyKey();
         boolean unchanged = key != null ? Intrinsics.areEqual(key, this.vehiclePropertyKey) : MinecraftUtil.sameWith(this.stack, this.lastTimeStack);
         return unchanged && this.resolvedDataRevision == dataRevision.get();
      }
   }

   @Override
   public int hashCode() {
      int var10000 = 31 * this.stack.getItem().hashCode();
      CompoundTag var10001 = this.stack.getTag();
      if (var10001 != null) {
         CompoundTag var1 = var10001;
         int var4 = var10000;
         int $i$a$_takeUnless_GunData$hashCode$1 = 0;
         boolean var5 = var1.isEmpty();
         var10000 = var4;
         var10001 = !var5 ? var1 : null;
         if ((!var5 ? var1 : null) != null) {
            return var4 + var10001.hashCode();
         }
      }

      return var10000 + 0;
   }

   @JvmOverloads
   @NotNull
   public final AmmoConsumer selectedAmmoConsumer() {
      return selectedAmmoConsumer$default(this, null, 1, null);
   }

   @JvmOverloads
   public final int projectileBeltPhaseAfterShot() {
      return projectileBeltPhaseAfterShot$default(this, 0, 1, null);
   }

   @JvmOverloads
   @NotNull
   public final ReloadTransitionResult changeAmmoConsumerWithResult(int index, @Nullable Entity ammoSupplier) {
      return changeAmmoConsumerWithResult$default(this, index, ammoSupplier, null, 4, null);
   }

   @JvmOverloads
   @NotNull
   public final FireModeInfo selectedFireModeInfo() {
      return selectedFireModeInfo$default(this, null, 1, null);
   }

   @JvmOverloads
   public final void reloadAmmo(@Nullable Entity entity) {
      reloadAmmo$default(this, entity, false, 2, null);
   }

   private static final DefaultGunData _init_$lambda$23(GunItem $gunItem, GunData this$0) {
      Intrinsics.checkNotNullParameter($gunItem, "$gunItem");
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      return $gunItem.getDefaultData(this$0);
   }

   @JvmStatic
   @JvmOverloads
   @NotNull
   public static final GunData from(@NotNull ItemStack stack, @Nullable Function0<DefaultGunData> defaultDataSupplier) {
      return Companion.from(stack, defaultDataSupplier);
   }

   @JvmStatic
   @JvmOverloads
   public static final <T> T get(@NotNull ItemStack stack, @NotNull GunProp<?, T> prop, boolean useCache) {
      return Companion.get(stack, prop, useCache);
   }

   @JvmStatic
   @NotNull
   public static final DefaultGunData getDefault(@NotNull String id) {
      return Companion.getDefault(id);
   }

   @JvmStatic
   @JvmOverloads
   @NotNull
   public static final GunData from(@NotNull ItemStack stack) {
      return Companion.from(stack);
   }

   @JvmStatic
   @JvmOverloads
   public static final <T> T get(@NotNull ItemStack stack, @NotNull GunProp<?, T> prop) {
      return Companion.get(stack, prop);
   }

   // $VF: synthetic method
   public GunData(ItemStack stack, Function0 initialDefaultDataSupplier, DefaultConstructorMarker $constructor_marker) {
      this(stack, initialDefaultDataSupplier);
   }

   static {
      LoadingCache var10000 = CacheBuilder.newBuilder().weakKeys().weakValues().build(new CacheLoader<ItemStack, GunData>() {
         public GunData load(ItemStack stack) {
            Intrinsics.checkNotNullParameter(stack, "stack");
            return new GunData(stack, null, 2, null);
         }

      });
      Intrinsics.checkNotNullExpressionValue(var10000, "build(...)");
      DATA_CACHE = var10000;
   }

         public static int getPerkPriority(String s) { return Companion.getPerkPriority(s); }
   public static final class Companion {
      private Companion() {
      }

      public final void invalidateCache() {
         GunData.dataRevision.incrementAndGet();
         GunData.DATA_CACHE.invalidateAll();
      }

      @NotNull
      public final GunData create(@NotNull Item item) {
         Intrinsics.checkNotNullParameter(item, "item");
         return from$default(this, new ItemStack((ItemLike)item), null, 2, null);
      }

      @JvmStatic
      @JvmOverloads
      @NotNull
      public final GunData from(@NotNull ItemStack stack, @Nullable Function0<DefaultGunData> defaultDataSupplier) {
         Intrinsics.checkNotNullParameter(stack, "stack");
         GunData var10000;
         if (defaultDataSupplier != null) {
            int $i$a$_let_GunData$Companion$from$1 = 0;
            var10000 = new GunData(stack, defaultDataSupplier, null);
         } else {
            Object var5 = GunData.DATA_CACHE.getUnchecked(stack);
            Intrinsics.checkNotNullExpressionValue(var5, "getUnchecked(...)");
            var10000 = (GunData)var5;
         }

         return var10000;
      }

      // $VF: synthetic method
      public static GunData from$default(GunData.Companion var0, ItemStack var1, Function0 var2, int var3, Object var4) {
         if ((var3 & 2) != 0) {
            var2 = null;
         }

         return var0.from(var1, var2);
      }

      @NotNull
      public final GunData fromSeeded(@NotNull ItemStack stack, @NotNull Function0<DefaultGunData> defaultDataSupplier, @Nullable GunData seed) {
         Intrinsics.checkNotNullParameter(stack, "stack");
         Intrinsics.checkNotNullParameter(defaultDataSupplier, "defaultDataSupplier");
         ThreadLocal var10000 = GunData.copySource;
         GunData var10001;
         if (seed != null) {
            ThreadLocal var7 = var10000;
            int $i$a$_takeIf_GunData$Companion$fromSeeded$1 = 0;
            boolean var8 = seed.projectileBeltComponentOverride == null && seed.propertyCacheValid() && seed.getDefault() == defaultDataSupplier.invoke();
            var10000 = var7;
            var10001 = var8 ? seed : null;
         } else {
            var10001 = null;
         }

         var10000.set(var10001);

         GunData var4;
         try {
            var4 = new GunData(stack, defaultDataSupplier, null);
         } finally {
            GunData.copySource.remove();
         }

         return var4;
      }

      @JvmStatic
      @JvmOverloads
      public final <T> T get(@NotNull ItemStack stack, @NotNull GunProp<?, T> prop, boolean useCache) {
         Intrinsics.checkNotNullParameter(stack, "stack");
         Intrinsics.checkNotNullParameter(prop, "prop");
         return from$default(this, stack, null, 2, null).get(prop);
      }

      // $VF: synthetic method
      public static Object get$default(GunData.Companion var0, ItemStack var1, GunProp var2, boolean var3, int var4, Object var5) {
         if ((var4 & 4) != 0) {
            var3 = true;
         }

         return var0.get(var1, var2, var3);
      }

      @JvmStatic
      @NotNull
      public final DefaultGunData getDefault(@NotNull String id) {
         Intrinsics.checkNotNullParameter(id, "id");
         DefaultGunData data = CustomData.GUN_DATA.getOrThrow(id, "gun");
         data.setDefaultData(false);
         Intrinsics.checkNotNull(data);
         return data;
      }

      @NotNull
      public final DefaultGunData getDefault(@NotNull ItemStack stack) {
         Intrinsics.checkNotNullParameter(stack, "stack");
         Item var10001 = stack.getItem();
         Intrinsics.checkNotNullExpressionValue(var10001, "getItem(...)");
         return this.getDefault(var10001);
      }

      @NotNull
      public final DefaultGunData getDefault(@NotNull Item item) {
         Intrinsics.checkNotNullParameter(item, "item");
         return this.getDefault(this.getRegistryId(item));
      }

      @NotNull
      public final String getRegistryId(@NotNull Item item) {
         Intrinsics.checkNotNullParameter(item, "item");
         String id = item.getDescriptionId();
         Intrinsics.checkNotNull(id);
         Intrinsics.checkNotNull(id);
         int var4 = StringsKt.indexOf(id, ".", 0, false) + 1;
         String var10000 = id.substring(var4);
         Intrinsics.checkNotNullExpressionValue(var10000, "substring(...)");
         return StringsKt.replace(var10000, '.', ':', false);
      }

      public final int getPerkPriority(@NotNull String s) {
         Intrinsics.checkNotNullParameter(s, "s");
         if (s.length() == 0) {
            return 2;
         } else {
            char var2 = s.charAt(0);
            return var2 == 64 ? 0 : (var2 == 33 ? 2 : 1);
         }
      }

      @JvmStatic
      @JvmOverloads
      @NotNull
      public final GunData from(@NotNull ItemStack stack) {
         Intrinsics.checkNotNullParameter(stack, "stack");
         return from$default(this, stack, null, 2, null);
      }

      @JvmStatic
      @JvmOverloads
      public final <T> T get(@NotNull ItemStack stack, @NotNull GunProp<?, T> prop) {
         Intrinsics.checkNotNullParameter(stack, "stack");
         Intrinsics.checkNotNullParameter(prop, "prop");
         return (T)get$default(this, stack, prop, false, 4, null);
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      private static final class ProjectileBeltAmmoResolution {
      @Nullable
      private final GunData data;
      @Nullable
      private final ProjectileBeltResolutionFailure failure;

      public ProjectileBeltAmmoResolution(@Nullable GunData data, @Nullable ProjectileBeltResolutionFailure failure) {
         this.data = data;
         this.failure = failure;
      }

      // $VF: synthetic method
      public ProjectileBeltAmmoResolution(GunData var1, ProjectileBeltResolutionFailure var2, int var3, DefaultConstructorMarker var4) {
      this(((var3 & 1) != 0 ? (null) : var1), ((var3 & 2) != 0 ? (null) : var2));
   }

      @Nullable
      public final GunData getData() {
         return this.data;
      }

      @Nullable
      public final ProjectileBeltResolutionFailure getFailure() {
         return this.failure;
      }

      @Nullable
      public final GunData component1() {
         return this.data;
      }

      @Nullable
      public final ProjectileBeltResolutionFailure component2() {
         return this.failure;
      }

      @NotNull
      public final GunData.ProjectileBeltAmmoResolution copy(@Nullable GunData data, @Nullable ProjectileBeltResolutionFailure failure) {
         return new GunData.ProjectileBeltAmmoResolution(data, failure);
      }

      // $VF: synthetic method
      public static GunData.ProjectileBeltAmmoResolution copy$default(
         GunData.ProjectileBeltAmmoResolution var0, GunData var1, ProjectileBeltResolutionFailure var2, int var3, Object var4
      ) {
         if ((var3 & 1) != 0) {
            var1 = var0.data;
         }

         if ((var3 & 2) != 0) {
            var2 = var0.failure;
         }

         return var0.copy(var1, var2);
      }

      @NotNull
      @Override
      public String toString() {
         return "ProjectileBeltAmmoResolution(data=" + this.data + ", failure=" + this.failure + ")";
      }

      @Override
      public int hashCode() {
         int result = this.data == null ? 0 : this.data.hashCode();
         return result * 31 + (this.failure == null ? 0 : this.failure.hashCode());
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof GunData.ProjectileBeltAmmoResolution var2)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.data, var2.data) ? false : this.failure == var2.failure;
         }
      }

      public ProjectileBeltAmmoResolution() {
         this(null, null, 3, null);
      }
   }

      private static final class VehiclePropertyKey {
      @Nullable
      private final String override;
      private final int ammoType;
      private final int fireMode;
      private final int attachmentHash;
      private final int attachmentSize;

      public VehiclePropertyKey(@Nullable String override, int ammoType, int fireMode, int attachmentHash, int attachmentSize) {
         this.override = override;
         this.ammoType = ammoType;
         this.fireMode = fireMode;
         this.attachmentHash = attachmentHash;
         this.attachmentSize = attachmentSize;
      }

      @Nullable
      public final String getOverride() {
         return this.override;
      }

      public final int getAmmoType() {
         return this.ammoType;
      }

      public final int getFireMode() {
         return this.fireMode;
      }

      public final int getAttachmentHash() {
         return this.attachmentHash;
      }

      public final int getAttachmentSize() {
         return this.attachmentSize;
      }

      @Nullable
      public final String component1() {
         return this.override;
      }

      public final int component2() {
         return this.ammoType;
      }

      public final int component3() {
         return this.fireMode;
      }

      public final int component4() {
         return this.attachmentHash;
      }

      public final int component5() {
         return this.attachmentSize;
      }

      @NotNull
      public final GunData.VehiclePropertyKey copy(@Nullable String override, int ammoType, int fireMode, int attachmentHash, int attachmentSize) {
         return new GunData.VehiclePropertyKey(override, ammoType, fireMode, attachmentHash, attachmentSize);
      }

      // $VF: synthetic method
      public static GunData.VehiclePropertyKey copy$default(
         GunData.VehiclePropertyKey var0, String var1, int var2, int var3, int var4, int var5, int var6, Object var7
      ) {
         if ((var6 & 1) != 0) {
            var1 = var0.override;
         }

         if ((var6 & 2) != 0) {
            var2 = var0.ammoType;
         }

         if ((var6 & 4) != 0) {
            var3 = var0.fireMode;
         }

         if ((var6 & 8) != 0) {
            var4 = var0.attachmentHash;
         }

         if ((var6 & 16) != 0) {
            var5 = var0.attachmentSize;
         }

         return var0.copy(var1, var2, var3, var4, var5);
      }

      @NotNull
      @Override
      public String toString() {
         return "VehiclePropertyKey(override="
            + this.override
            + ", ammoType="
            + this.ammoType
            + ", fireMode="
            + this.fireMode
            + ", attachmentHash="
            + this.attachmentHash
            + ", attachmentSize="
            + this.attachmentSize
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.override == null ? 0 : this.override.hashCode();
         result = result * 31 + Integer.hashCode(this.ammoType);
         result = result * 31 + Integer.hashCode(this.fireMode);
         result = result * 31 + Integer.hashCode(this.attachmentHash);
         return result * 31 + Integer.hashCode(this.attachmentSize);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof GunData.VehiclePropertyKey var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.override, var2.override)) {
            return false;
         } else if (this.ammoType != var2.ammoType) {
            return false;
         } else if (this.fireMode != var2.fireMode) {
            return false;
         } else {
            return this.attachmentHash != var2.attachmentHash ? false : this.attachmentSize == var2.attachmentSize;
         }
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[ReloadTransitionMode.values().length];

         try {
            var0[ReloadTransitionMode.NO_CHANGE.ordinal()] = 1;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[ReloadTransitionMode.RESET.ordinal()] = 2;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[ReloadTransitionMode.START_RELOAD.ordinal()] = 3;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
