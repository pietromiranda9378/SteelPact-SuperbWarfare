package com.atsuishio.superbwarfare.client;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.effect.MissilePresentation;
import com.atsuishio.superbwarfare.api.projectile.ClientFlownImpact;
import com.atsuishio.superbwarfare.api.projectile.SmoothedBallisticProjectile;
import com.atsuishio.superbwarfare.api.weapon.FlightRoundClientSample;
import com.atsuishio.superbwarfare.api.weapon.FlightRoundSampleStatus;
import com.atsuishio.superbwarfare.api.weapon.FlightRoundVisuals;
import com.atsuishio.superbwarfare.client.decorator.ContainerItemDecorator;
import com.atsuishio.superbwarfare.client.decorator.LuckyContainerItemDecorator;
import com.atsuishio.superbwarfare.client.model.curio.ParachuteModel;
import com.atsuishio.superbwarfare.client.model.curio.ThermalImagingGogglesModel;
import com.atsuishio.superbwarfare.client.overlay.AmmoBarOverlay;
import com.atsuishio.superbwarfare.client.overlay.AmmoCountOverlay;
import com.atsuishio.superbwarfare.client.overlay.AoaLimitOverlay;
import com.atsuishio.superbwarfare.client.overlay.ArmorPlateOverlay;
import com.atsuishio.superbwarfare.client.overlay.CrossHairOverlay;
import com.atsuishio.superbwarfare.client.overlay.DroneHudOverlay;
import com.atsuishio.superbwarfare.client.overlay.HandsomeFrameOverlay;
import com.atsuishio.superbwarfare.client.overlay.HeatBarOverlay;
import com.atsuishio.superbwarfare.client.overlay.IFFOverlay;
import com.atsuishio.superbwarfare.client.overlay.IglaHudOverlay;
import com.atsuishio.superbwarfare.client.overlay.IncomingMissileOverlay;
import com.atsuishio.superbwarfare.client.overlay.ItemRendererFixOverlay;
import com.atsuishio.superbwarfare.client.overlay.JavelinHudOverlay;
import com.atsuishio.superbwarfare.client.overlay.KillMessageOverlay;
import com.atsuishio.superbwarfare.client.overlay.MortarInfoOverlay;
import com.atsuishio.superbwarfare.client.overlay.RedTriangleOverlay;
import com.atsuishio.superbwarfare.client.overlay.SodayoRocketInfoOverlay;
import com.atsuishio.superbwarfare.client.overlay.SpyglassRangeOverlay;
import com.atsuishio.superbwarfare.client.overlay.StaminaOverlay;
import com.atsuishio.superbwarfare.client.overlay.TowOverlay;
import com.atsuishio.superbwarfare.client.overlay.Type63InfoOverlay;
import com.atsuishio.superbwarfare.client.overlay.VehicleCrosshairOverlay;
import com.atsuishio.superbwarfare.client.overlay.VehicleHudOverlay;
import com.atsuishio.superbwarfare.client.overlay.VehicleMainWeaponHudOverlay;
import com.atsuishio.superbwarfare.client.overlay.VehicleTeamOverlay;
import com.atsuishio.superbwarfare.client.renderer.block.BlueprintResearchTableBlockEntityRenderer;
import com.atsuishio.superbwarfare.client.renderer.block.ChargingStationBlockEntityRenderer;
import com.atsuishio.superbwarfare.client.renderer.block.ContainerBlockEntityRenderer;
import com.atsuishio.superbwarfare.client.renderer.block.FuMO25BlockEntityRenderer;
import com.atsuishio.superbwarfare.client.renderer.block.LuckyContainerBlockEntityRenderer;
import com.atsuishio.superbwarfare.client.renderer.block.SmallContainerBlockEntityRenderer;
import com.atsuishio.superbwarfare.client.renderer.block.VehicleAssemblingTableBlockEntityRenderer;
import com.atsuishio.superbwarfare.client.renderer.curio.ParachuteRenderer;
import com.atsuishio.superbwarfare.client.renderer.curio.ThermalImagingGogglesRenderer;
import com.atsuishio.superbwarfare.client.tooltip.ClientBocekImageTooltip;
import com.atsuishio.superbwarfare.client.tooltip.ClientCellImageTooltip;
import com.atsuishio.superbwarfare.client.tooltip.ClientChargingStationImageTooltip;
import com.atsuishio.superbwarfare.client.tooltip.ClientDogTagImageTooltip;
import com.atsuishio.superbwarfare.client.tooltip.ClientGunImageTooltip;
import com.atsuishio.superbwarfare.client.tooltip.ClientSentinelImageTooltip;
import com.atsuishio.superbwarfare.client.tooltip.component.BocekImageComponent;
import com.atsuishio.superbwarfare.client.tooltip.component.CellImageComponent;
import com.atsuishio.superbwarfare.client.tooltip.component.ChargingStationImageComponent;
import com.atsuishio.superbwarfare.client.tooltip.component.DogTagImageComponent;
import com.atsuishio.superbwarfare.client.tooltip.component.GunImageComponent;
import com.atsuishio.superbwarfare.client.tooltip.component.SentinelImageComponent;
import com.atsuishio.superbwarfare.entity.projectile.MediumRocketEntity;
import com.atsuishio.superbwarfare.entity.projectile.SmallRocketEntity;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModBlockEntities;
import com.atsuishio.superbwarfare.init.ModItems;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider.Context;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterItemDecorationsEvent;
import net.minecraftforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions;
import net.minecraftforge.client.event.EntityRenderersEvent.RegisterRenderers;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Vector3d;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import top.theillusivec4.curios.api.client.ICurioRenderer;

@EventBusSubscriber(value = Dist.CLIENT, bus = Bus.MOD)
public final class ClientRenderHandler {
   @NotNull
   public static final ClientRenderHandler INSTANCE = new ClientRenderHandler();
   private static final int MAX_BULLET_RENDER_ORIGINS = 2048;
   private static final double AIRCRAFT_DROP_BLEND_TICKS = 14.0;
   @NotNull
   private static final LinkedHashMap<UUID, ClientRenderHandler.BulletRenderOrigin> bulletRenderOrigins = new LinkedHashMap<UUID, ClientRenderHandler.BulletRenderOrigin>() {
      @Override
      protected boolean removeEldestEntry(Entry<UUID, ClientRenderHandler.BulletRenderOrigin> eldest) {
         return this.size() > 2048;
      }

      // $VF: bridge method
      public boolean containsValue(ClientRenderHandler.BulletRenderOrigin p0) {
         return super.containsValue(p0);
      }

      // $VF: bridge method
      @Override
      public final boolean containsValue(Object value) {
         return !(value instanceof ClientRenderHandler.BulletRenderOrigin) ? false : this.containsValue((ClientRenderHandler.BulletRenderOrigin)value);
      }

      // $VF: bridge method
      public ClientRenderHandler.BulletRenderOrigin get(UUID p0) {
         return (ClientRenderHandler.BulletRenderOrigin)super.get(p0);
      }

      // $VF: synthetic method
      // $VF: bridge method
      @Override
      public final Object get(Object key) {
         return !(key instanceof UUID) ? null : this.get((UUID)key);
      }

      // $VF: bridge method
      public final ClientRenderHandler.BulletRenderOrigin get(Object key) {
         return !(key instanceof UUID) ? null : this.get((UUID)key);
      }

      // $VF: bridge method
      public ClientRenderHandler.BulletRenderOrigin getOrDefault(UUID p0, ClientRenderHandler.BulletRenderOrigin p1) {
         return super.getOrDefault(p0, p1);
      }

      // $VF: synthetic method
      // $VF: bridge method
      @Override
      public final Object getOrDefault(Object key, Object defaultValue) {
         return !(key instanceof UUID) ? defaultValue : this.getOrDefault((UUID)key, (ClientRenderHandler.BulletRenderOrigin)defaultValue);
      }

      // $VF: bridge method
      public final ClientRenderHandler.BulletRenderOrigin getOrDefault(Object key, ClientRenderHandler.BulletRenderOrigin defaultValue) {
         return !(key instanceof UUID) ? defaultValue : this.getOrDefault((UUID)key, defaultValue);
      }

      // $VF: bridge method
      public Collection<ClientRenderHandler.BulletRenderOrigin> getValues() {
         return super.values();
      }

      // $VF: bridge method
      @Override
      public final Collection<ClientRenderHandler.BulletRenderOrigin> values() {
         return this.getValues();
      }

      // $VF: bridge method
      public int getSize() {
         return super.size();
      }

      // $VF: bridge method
      @Override
      public final int size() {
         return this.getSize();
      }

      // $VF: bridge method
      public boolean containsKey(UUID p0) {
         return super.containsKey(p0);
      }

      // $VF: bridge method
      @Override
      public final boolean containsKey(Object key) {
         return !(key instanceof UUID) ? false : this.containsKey((UUID)key);
      }

      // $VF: bridge method
      public ClientRenderHandler.BulletRenderOrigin remove(UUID p0) {
         return (ClientRenderHandler.BulletRenderOrigin)super.remove(p0);
      }

      // $VF: synthetic method
      // $VF: bridge method
      @Override
      public final Object remove(Object key) {
         return !(key instanceof UUID) ? null : this.remove((UUID)key);
      }

      // $VF: bridge method
      public final ClientRenderHandler.BulletRenderOrigin remove(Object key) {
         return !(key instanceof UUID) ? null : this.remove((UUID)key);
      }

      // $VF: bridge method
      public boolean remove(UUID p0, ClientRenderHandler.BulletRenderOrigin p1) {
         return super.remove(p0, p1);
      }

      // $VF: bridge method
      @Override
      public final boolean remove(Object key, Object value) {
         if (!(key instanceof UUID)) {
            return false;
         } else {
            return !(value instanceof ClientRenderHandler.BulletRenderOrigin) ? false : this.remove((UUID)key, (ClientRenderHandler.BulletRenderOrigin)value);
         }
      }

      // $VF: bridge method
      public Set<Entry<UUID, ClientRenderHandler.BulletRenderOrigin>> getEntries() {
         return super.entrySet();
      }

      // $VF: bridge method
      @Override
      public final Set<Entry<UUID, ClientRenderHandler.BulletRenderOrigin>> entrySet() {
         return this.getEntries();
      }

      // $VF: bridge method
      public Set<UUID> getKeys() {
         return super.keySet();
      }

      // $VF: bridge method
      @Override
      public final Set<UUID> keySet() {
         return this.getKeys();
      }
   };
   @NotNull
   private static final LinkedHashMap<UUID, ClientRenderHandler.AircraftDropOrigin> aircraftDropOrigins = new LinkedHashMap<UUID, ClientRenderHandler.AircraftDropOrigin>() {
      @Override
      protected boolean removeEldestEntry(Entry<UUID, ClientRenderHandler.AircraftDropOrigin> eldest) {
         return this.size() > 512;
      }

      // $VF: bridge method
      public boolean containsValue(ClientRenderHandler.AircraftDropOrigin p0) {
         return super.containsValue(p0);
      }

      // $VF: bridge method
      @Override
      public final boolean containsValue(Object value) {
         return !(value instanceof ClientRenderHandler.AircraftDropOrigin) ? false : this.containsValue((ClientRenderHandler.AircraftDropOrigin)value);
      }

      // $VF: bridge method
      public ClientRenderHandler.AircraftDropOrigin get(UUID p0) {
         return (ClientRenderHandler.AircraftDropOrigin)super.get(p0);
      }

      // $VF: synthetic method
      // $VF: bridge method
      @Override
      public final Object get(Object key) {
         return !(key instanceof UUID) ? null : this.get((UUID)key);
      }

      // $VF: bridge method
      public final ClientRenderHandler.AircraftDropOrigin get(Object key) {
         return !(key instanceof UUID) ? null : this.get((UUID)key);
      }

      // $VF: bridge method
      public ClientRenderHandler.AircraftDropOrigin getOrDefault(UUID p0, ClientRenderHandler.AircraftDropOrigin p1) {
         return super.getOrDefault(p0, p1);
      }

      // $VF: synthetic method
      // $VF: bridge method
      @Override
      public final Object getOrDefault(Object key, Object defaultValue) {
         return !(key instanceof UUID) ? defaultValue : this.getOrDefault((UUID)key, (ClientRenderHandler.AircraftDropOrigin)defaultValue);
      }

      // $VF: bridge method
      public final ClientRenderHandler.AircraftDropOrigin getOrDefault(Object key, ClientRenderHandler.AircraftDropOrigin defaultValue) {
         return !(key instanceof UUID) ? defaultValue : this.getOrDefault((UUID)key, defaultValue);
      }

      // $VF: bridge method
      public Collection<ClientRenderHandler.AircraftDropOrigin> getValues() {
         return super.values();
      }

      // $VF: bridge method
      @Override
      public final Collection<ClientRenderHandler.AircraftDropOrigin> values() {
         return this.getValues();
      }

      // $VF: bridge method
      public int getSize() {
         return super.size();
      }

      // $VF: bridge method
      @Override
      public final int size() {
         return this.getSize();
      }

      // $VF: bridge method
      public boolean containsKey(UUID p0) {
         return super.containsKey(p0);
      }

      // $VF: bridge method
      @Override
      public final boolean containsKey(Object key) {
         return !(key instanceof UUID) ? false : this.containsKey((UUID)key);
      }

      // $VF: bridge method
      public ClientRenderHandler.AircraftDropOrigin remove(UUID p0) {
         return (ClientRenderHandler.AircraftDropOrigin)super.remove(p0);
      }

      // $VF: synthetic method
      // $VF: bridge method
      @Override
      public final Object remove(Object key) {
         return !(key instanceof UUID) ? null : this.remove((UUID)key);
      }

      // $VF: bridge method
      public final ClientRenderHandler.AircraftDropOrigin remove(Object key) {
         return !(key instanceof UUID) ? null : this.remove((UUID)key);
      }

      // $VF: bridge method
      public boolean remove(UUID p0, ClientRenderHandler.AircraftDropOrigin p1) {
         return super.remove(p0, p1);
      }

      // $VF: bridge method
      @Override
      public final boolean remove(Object key, Object value) {
         if (!(key instanceof UUID)) {
            return false;
         } else {
            return !(value instanceof ClientRenderHandler.AircraftDropOrigin) ? false : this.remove((UUID)key, (ClientRenderHandler.AircraftDropOrigin)value);
         }
      }

      // $VF: bridge method
      public Set<Entry<UUID, ClientRenderHandler.AircraftDropOrigin>> getEntries() {
         return super.entrySet();
      }

      // $VF: bridge method
      @Override
      public final Set<Entry<UUID, ClientRenderHandler.AircraftDropOrigin>> entrySet() {
         return this.getEntries();
      }

      // $VF: bridge method
      public Set<UUID> getKeys() {
         return super.keySet();
      }

      // $VF: bridge method
      @Override
      public final Set<UUID> keySet() {
         return this.getKeys();
      }
   };
   @NotNull
   private static final LinkedHashMap<UUID, Boolean> drawnWithoutOrigin = new LinkedHashMap<UUID, Boolean>() {
      @Override
      protected boolean removeEldestEntry(Entry<UUID, Boolean> eldest) {
         return this.size() > 2048;
      }

      // $VF: bridge method
      public boolean containsValue(Boolean p0) {
         return super.containsValue(p0);
      }

      // $VF: bridge method
      @Override
      public final boolean containsValue(Object value) {
         return !(value instanceof Boolean) ? false : this.containsValue((Boolean)value);
      }

      // $VF: bridge method
      public Boolean get(UUID p0) {
         return (Boolean)super.get(p0);
      }

      // $VF: synthetic method
      // $VF: bridge method
      @Override
      public final Object get(Object key) {
         return !(key instanceof UUID) ? null : this.get((UUID)key);
      }

      // $VF: bridge method
      public final Boolean get(Object key) {
         return !(key instanceof UUID) ? null : this.get((UUID)key);
      }

      // $VF: bridge method
      public Boolean getOrDefault(UUID p0, Boolean p1) {
         return super.getOrDefault(p0, p1);
      }

      // $VF: synthetic method
      // $VF: bridge method
      @Override
      public final Object getOrDefault(Object key, Object defaultValue) {
         return !(key instanceof UUID) ? defaultValue : this.getOrDefault((UUID)key, (Boolean)defaultValue);
      }

      // $VF: bridge method
      public final Boolean getOrDefault(Object key, Boolean defaultValue) {
         return !(key instanceof UUID) ? defaultValue : this.getOrDefault((UUID)key, defaultValue);
      }

      // $VF: bridge method
      public Collection<Boolean> getValues() {
         return super.values();
      }

      // $VF: bridge method
      @Override
      public final Collection<Boolean> values() {
         return this.getValues();
      }

      // $VF: bridge method
      public int getSize() {
         return super.size();
      }

      // $VF: bridge method
      @Override
      public final int size() {
         return this.getSize();
      }

      // $VF: bridge method
      public boolean containsKey(UUID p0) {
         return super.containsKey(p0);
      }

      // $VF: bridge method
      @Override
      public final boolean containsKey(Object key) {
         return !(key instanceof UUID) ? false : this.containsKey((UUID)key);
      }

      // $VF: bridge method
      public Boolean remove(UUID p0) {
         return (Boolean)super.remove(p0);
      }

      // $VF: synthetic method
      // $VF: bridge method
      @Override
      public final Object remove(Object key) {
         return !(key instanceof UUID) ? null : this.remove((UUID)key);
      }

      // $VF: bridge method
      public final Boolean remove(Object key) {
         return !(key instanceof UUID) ? null : this.remove((UUID)key);
      }

      // $VF: bridge method
      public boolean remove(UUID p0, Boolean p1) {
         return super.remove(p0, p1);
      }

      // $VF: bridge method
      @Override
      public final boolean remove(Object key, Object value) {
         if (!(key instanceof UUID)) {
            return false;
         } else {
            return !(value instanceof Boolean) ? false : this.remove((UUID)key, (Boolean)value);
         }
      }

      // $VF: bridge method
      public Set<Entry<UUID, Boolean>> getEntries() {
         return super.entrySet();
      }

      // $VF: bridge method
      @Override
      public final Set<Entry<UUID, Boolean>> entrySet() {
         return this.getEntries();
      }

      // $VF: bridge method
      public Set<UUID> getKeys() {
         return super.keySet();
      }

      // $VF: bridge method
      @Override
      public final Set<UUID> keySet() {
         return this.getKeys();
      }
   };
   private static long lastMissingPresentationWarnNs = Long.MIN_VALUE;

   private ClientRenderHandler() {
   }

   @JvmStatic
   public static final void registerAircraftDropOrigin(@NotNull UUID projectileId, int aircraftEntityId, @NotNull Vec3 localAttachment) {
      Intrinsics.checkNotNullParameter(projectileId, "projectileId");
      Intrinsics.checkNotNullParameter(localAttachment, "localAttachment");
      if (INSTANCE.isFinite(localAttachment) && drawnWithoutOrigin.remove((Object)projectileId) == null) {
         aircraftDropOrigins.put(projectileId, new ClientRenderHandler.AircraftDropOrigin(aircraftEntityId, localAttachment));
      }
   }

   @JvmStatic
   public static final void registerBulletRenderOrigin(@NotNull UUID projectileId, @NotNull Vec3 position) {
      Intrinsics.checkNotNullParameter(projectileId, "projectileId");
      Intrinsics.checkNotNullParameter(position, "position");
      registerBulletRenderOrigin(projectileId, position, null);
   }

   @JvmStatic
   public static final void registerBulletRenderOrigin(
      @NotNull UUID projectileId, @NotNull Vec3 position, @Nullable ClientRenderHandler.BulletRenderOriginResolver resolver
   ) {
      Intrinsics.checkNotNullParameter(projectileId, "projectileId");
      Intrinsics.checkNotNullParameter(position, "position");
      if (INSTANCE.isFinite(position)) {
         if (drawnWithoutOrigin.remove((Object)projectileId) != null) {
            ProjectileDrawReport.INSTANCE.originAfterFirstDraw();
         } else {
            bulletRenderOrigins.put(projectileId, new ClientRenderHandler.BulletRenderOrigin(position, resolver));
         }
      }
   }

   @JvmStatic
   public static final void markBulletRenderVisible(@NotNull Projectile projectile, float partialTick) {
      Intrinsics.checkNotNullParameter(projectile, "projectile");
      ClientRenderHandler.BulletRenderOrigin var10000 = (ClientRenderHandler.BulletRenderOrigin)bulletRenderOrigins.get(projectile.getUUID());
      if (var10000 != null) {
         ClientRenderHandler.BulletRenderOrigin entry = var10000;
         if (entry.getFirstVisibleAge() == null) {
            double age = INSTANCE.flightAge(projectile, partialTick);
            entry.setFirstVisibleAge(age);
            ProjectileDrawReport.INSTANCE.firstShown(age);
         }
      }
   }

   @JvmStatic
   @NotNull
   public static final FlightRoundClientSample projectileRenderSample(@NotNull Entity entity, float partialTick) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      UUID var10000 = entity.getUUID();
      Intrinsics.checkNotNullExpressionValue(var10000, "getUUID(...)");
      return FlightRoundVisuals.clientSample(var10000, partialTick);
   }

   @JvmStatic
   public static final boolean hideProjectileModel(@NotNull FlightRoundClientSample sample) {
      Intrinsics.checkNotNullParameter(sample, "sample");
      return ProjectileModelPresentation.INSTANCE.hidden(sample);
   }

   @JvmStatic
   public static final void transformProjectileModel(
      @NotNull PoseStack stack, @NotNull Entity entity, float partialTick, @NotNull FlightRoundClientSample sample
   ) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      Intrinsics.checkNotNullParameter(entity, "entity");
      Intrinsics.checkNotNullParameter(sample, "sample");
      Vec3 position = entity.getPosition(partialTick);
      ProjectileModelPresentation var10000 = ProjectileModelPresentation.INSTANCE;
      Intrinsics.checkNotNull(position);
      if (var10000.apply(stack, position, sample)) {
         if (sample.getStatus() == FlightRoundSampleStatus.ACTIVE) {
            ProjectileDrawReport.INSTANCE.drawn(entity, sample.getPosition(), true);
         }
      } else {
         if (entity instanceof Projectile) {
            if (!bulletRenderOrigins.containsKey(((Projectile)entity).getUUID()) && !aircraftDropOrigins.containsKey(((Projectile)entity).getUUID())) {
               drawnWithoutOrigin.put(((Projectile)entity).getUUID(), true);
            }

            Vec3 offset = INSTANCE.legacyVirtualRenderOffset((Projectile)entity, partialTick);
            stack.translate(offset.x, offset.y, offset.z);
            ProjectileDrawReport var6 = ProjectileDrawReport.INSTANCE;
            Vec3 var10002 = position.add(offset);
            Intrinsics.checkNotNullExpressionValue(var10002, "add(...)");
            var6.drawn(entity, var10002, false);
         }
      }
   }

   @JvmStatic
   public static final void transformVirtualRenderPosition(@NotNull PoseStack stack, @NotNull Projectile projectile, float partialTick) {
      Intrinsics.checkNotNullParameter(stack, "stack");
      Intrinsics.checkNotNullParameter(projectile, "projectile");
      transformProjectileModel(stack, (Entity)projectile, partialTick, projectileRenderSample((Entity)projectile, partialTick));
   }

   @JvmStatic
   @NotNull
   public static final Vec3 virtualRenderOffset(@NotNull Projectile projectile, float partialTick) {
      Intrinsics.checkNotNullParameter(projectile, "projectile");
      FlightRoundClientSample sample = projectileRenderSample((Entity)projectile, partialTick);
      Vec3 var10000;
      switch (sample.getStatus()) {
         case ACTIVE:
            var10000 = sample.getPosition().subtract(projectile.getPosition(partialTick));
            Intrinsics.checkNotNullExpressionValue(var10000, "subtract(...)");
            break;
         case UNOWNED:
            var10000 = INSTANCE.legacyVirtualRenderOffset(projectile, partialTick);
            break;
         default:
            var10000 = Vec3.ZERO;
            Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
      }

      return var10000;
   }

   private final Vec3 legacyVirtualRenderOffset(Projectile projectile, float partialTick) {
      if (!(projectile instanceof SmallRocketEntity) && !(projectile instanceof MediumRocketEntity)) {
         UUID projectileId = projectile.getUUID();
         ClientRenderHandler.AircraftDropOrigin entry = (ClientRenderHandler.AircraftDropOrigin)aircraftDropOrigins.get((Object)projectileId);
         if (entry != null) {
            int $i$a$_let_ClientRenderHandler$legacyVirtualRenderOffset$1 = 0;
            if (projectile instanceof ClientFlownImpact && ((ClientFlownImpact)projectile).clientFinalImpactKnown()) {
               aircraftDropOrigins.remove((Object)projectileId);
               Vec3 var44 = Vec3.ZERO;
               Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
               return var44;
            } else {
               double rawAge = INSTANCE.flightAge(projectile, partialTick);
               Double var37 = entry.getFirstAge();
               double var38;
               if (var37 != null) {
                  var38 = var37;
               } else {
                  Vec3 var39 = null;
                  ClientRenderHandler $this$legacyVirtualRenderOffset_u24lambda_u243_u24lambda_u242 = INSTANCE;
                  int $i$a$_run_ClientRenderHandler$legacyVirtualRenderOffset$1$startAge$1 = 0;
                  if (rawAge > 3.0) {
                     aircraftDropOrigins.remove((Object)projectileId);
                     Vec3 var43 = Vec3.ZERO;
                     Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
                     return var43;
                  }

                  label56: {
                     Entity world = projectile.level().getEntity(entry.getAircraftEntityId());
                     VehicleEntity aircraft = world instanceof VehicleEntity ? (VehicleEntity)world : null;
                     if (aircraft != null) {
                        Matrix4d var14 = aircraft.getVehicleTransform(partialTick);
                        if (var14 != null) {
                           Vector3d var15 = var14.transformPosition(
                              new Vector3d(entry.getLocalAttachment().x, entry.getLocalAttachment().y, entry.getLocalAttachment().z)
                           );
                           if (var15 != null) {
                              int $i$a$_let_ClientRenderHandler$legacyVirtualRenderOffset$1$startAge$1$world$1 = 0;
                              Vec3 var18 = new Vec3(var15.x, var15.y, var15.z);
                              $i$a$_let_ClientRenderHandler$legacyVirtualRenderOffset$1$startAge$1$world$1 = 0;
                              var39 = $this$legacyVirtualRenderOffset_u24lambda_u243_u24lambda_u242.isFinite(var18) ? var18 : null;
                              break label56;
                           }
                        }
                     }

                     var39 = null;
                  }

                  Vec3 world = var39;
                  if (world == null) {
                     aircraftDropOrigins.remove((Object)projectileId);
                     Vec3 var42 = Vec3.ZERO;
                     Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
                     return var42;
                  }

                  entry.setInitialLagOffset(world.subtract(projectile.getPosition(partialTick)));
                  entry.setFirstAge(rawAge);
                  var38 = rawAge;
               }

               double startAge = var38;
               double elapsed = RangesKt.coerceAtLeast(rawAge - startAge, 0.0);
               if (elapsed >= 14.0) {
                  aircraftDropOrigins.remove((Object)projectileId);
                  Vec3 var41 = Vec3.ZERO;
                  Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
                  return var41;
               } else {
                  double u = RangesKt.coerceIn(elapsed / 14.0, 0.0, 1.0);
                  double smooth = u * u * (3.0 - 2.0 * u);
                  Vec3 var40 = entry.getInitialLagOffset().scale(1.0 - smooth);
                  Intrinsics.checkNotNullExpressionValue(var40, "scale(...)");
                  return var40;
               }
            }
         } else {
            ClientRenderHandler.BulletRenderOrigin var32 = (ClientRenderHandler.BulletRenderOrigin)bulletRenderOrigins.get((Object)projectileId);
            if (var32 == null) {
               Vec3 var36 = Vec3.ZERO;
               Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
               return var36;
            } else {
               ClientRenderHandler.BulletRenderOrigin entryx = var32;
               double age = this.flightAge(projectile, partialTick);
               if (age >= 5.0) {
                  bulletRenderOrigins.remove((Object)projectileId);
                  Vec3 var35 = Vec3.ZERO;
                  Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
                  return var35;
               } else {
                  Vec3 var33 = entryx.getResolvedOrigin();
                  if (var33 == null) {
                     Vec3 var9 = entryx.resolve(partialTick);
                     int $i$a$_also_ClientRenderHandler$legacyVirtualRenderOffset$origin$1 = 0;
                     entryx.setResolvedOrigin(var9);
                     var33 = var9;
                  }

                  Vec3 origin = var33;
                  BulletOriginEase var34 = BulletOriginEase.INSTANCE;
                  Vec3 var10002 = projectile.getPosition(partialTick);
                  Intrinsics.checkNotNullExpressionValue(var10002, "getPosition(...)");
                  return var34.offset(origin, var10002, age);
               }
            }
         }
      } else {
         Vec3 var10000 = Vec3.ZERO;
         Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
         return var10000;
      }
   }

   private final double flightAge(Projectile projectile, float partialTick) {
      if (projectile instanceof SmoothedBallisticProjectile && ((SmoothedBallisticProjectile)projectile).smoothsBallisticFlight()) {
         double presented = ((SmoothedBallisticProjectile)projectile).clientPresentedSteps(partialTick);
         if (!Double.isNaN(presented)) {
            return presented + 1.0;
         } else {
            long now = System.nanoTime();
            if (lastMissingPresentationWarnNs == Long.MIN_VALUE || now - lastMissingPresentationWarnNs > 10000000000L) {
               lastMissingPresentationWarnNs = now;
               Mod.LOGGER
                  .warn(
                     "[SBW PROJECTILE] Client-flown round {} drawn before presentation initialized; falling back to tick age",
                     ((Entity)projectile).getStringUUID()
                  );
            }

            return (double)projectile.tickCount + partialTick;
         }
      } else {
         return (double)projectile.tickCount + partialTick;
      }
   }

   @JvmStatic
   @NotNull
   public static final Vec3 missileNozzlePosition(@NotNull Entity entity, float partial) {
      Intrinsics.checkNotNullParameter(entity, "entity");
      FlightRoundClientSample sample = projectileRenderSample(entity, partial);
      if (sample.getStatus() == FlightRoundSampleStatus.ACTIVE) {
         MissilePresentation.NozzleOffset nozzle = MissilePresentation.nozzleOffset(entity);
         return ProjectileExhaustPresentation.anchor(sample, nozzle.getCenterHeight(), new Vec3(0.0, 0.0, -nozzle.getRear()));
      } else {
         Vec3 it = MissilePresentation.nozzlePosition(entity, partial);
         int $i$a$_let_ClientRenderHandler$missileNozzlePosition$1 = 0;
         Vec3 var10000 = sample.getStatus() == FlightRoundSampleStatus.UNOWNED && entity instanceof Projectile
            ? it.add(INSTANCE.legacyVirtualRenderOffset((Projectile)entity, partial))
            : it;
         Intrinsics.checkNotNullExpressionValue(var10000, "let(...)");
         return var10000;
      }
   }

   private final boolean isFinite(Vec3 $this$isFinite) {
      double var2 = $this$isFinite.x;
      if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
         var2 = $this$isFinite.y;
         if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
            var2 = $this$isFinite.z;
            if (!Double.isInfinite(var2) && !Double.isNaN(var2)) {
               return true;
            }
         }
      }

      return false;
   }

   @SubscribeEvent
   public final void registerTooltip(@NotNull RegisterClientTooltipComponentFactoriesEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      event.register(GunImageComponent.class, _a0 -> ClientRenderHandler.registerTooltip$lambda$7(tmp0, _a0));
      event.register(BocekImageComponent.class, _a0 -> ClientRenderHandler.registerTooltip$lambda$9(tmp0, _a0));
      event.register(CellImageComponent.class, _a0 -> ClientRenderHandler.registerTooltip$lambda$11(tmp0, _a0));
      event.register(SentinelImageComponent.class, _a0 -> ClientRenderHandler.registerTooltip$lambda$13(tmp0, _a0));
      event.register(ChargingStationImageComponent.class, _a0 -> ClientRenderHandler.registerTooltip$lambda$15(tmp0, _a0));
      event.register(DogTagImageComponent.class, _a0 -> ClientRenderHandler.registerTooltip$lambda$17(tmp0, _a0));
   }

   @SubscribeEvent
   public final void registerRenderers(@NotNull RegisterRenderers event) {
      Intrinsics.checkNotNullParameter(event, "event");
      event.registerBlockEntityRenderer((BlockEntityType)ModBlockEntities.CONTAINER.get(), ClientRenderHandler::registerRenderers$lambda$18);
      event.registerBlockEntityRenderer((BlockEntityType)ModBlockEntities.FUMO_25.get(), ClientRenderHandler::registerRenderers$lambda$19);
      event.registerBlockEntityRenderer((BlockEntityType)ModBlockEntities.CHARGING_STATION.get(), ClientRenderHandler::registerRenderers$lambda$20);
      event.registerBlockEntityRenderer((BlockEntityType)ModBlockEntities.SMALL_CONTAINER.get(), ClientRenderHandler::registerRenderers$lambda$21);
      event.registerBlockEntityRenderer((BlockEntityType)ModBlockEntities.LUCKY_CONTAINER.get(), ClientRenderHandler::registerRenderers$lambda$22);
      event.registerBlockEntityRenderer((BlockEntityType)ModBlockEntities.VEHICLE_ASSEMBLING_TABLE.get(), ClientRenderHandler::registerRenderers$lambda$23);
      event.registerBlockEntityRenderer((BlockEntityType)ModBlockEntities.BLUEPRINT_RESEARCH_TABLE.get(), ClientRenderHandler::registerRenderers$lambda$24);
   }

   @SubscribeEvent
   public final void registerGuiOverlays(@NotNull RegisterGuiOverlaysEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      event.registerBelowAll(KillMessageOverlay.INSTANCE.getID(), KillMessageOverlay.INSTANCE);
      event.registerBelow(Mod.Companion.loc(KillMessageOverlay.INSTANCE.getID()), ArmorPlateOverlay.INSTANCE.getID(), ArmorPlateOverlay.INSTANCE);
      event.registerBelow(Mod.Companion.loc(ArmorPlateOverlay.INSTANCE.getID()), AmmoBarOverlay.INSTANCE.getID(), AmmoBarOverlay.INSTANCE);
      event.registerBelow(Mod.Companion.loc(AmmoBarOverlay.INSTANCE.getID()), IFFOverlay.INSTANCE.getID(), IFFOverlay.INSTANCE);
      event.registerBelow(Mod.Companion.loc(IFFOverlay.INSTANCE.getID()), VehicleTeamOverlay.INSTANCE.getID(), VehicleTeamOverlay.INSTANCE);
      event.registerBelow(Mod.Companion.loc(VehicleTeamOverlay.INSTANCE.getID()), JavelinHudOverlay.INSTANCE.getID(), JavelinHudOverlay.INSTANCE);
      event.registerBelow(Mod.Companion.loc(JavelinHudOverlay.INSTANCE.getID()), IglaHudOverlay.INSTANCE.getID(), IglaHudOverlay.INSTANCE);
      event.registerBelow(Mod.Companion.loc(IglaHudOverlay.INSTANCE.getID()), VehicleHudOverlay.INSTANCE.getID(), VehicleHudOverlay.INSTANCE);
      event.registerBelow(
         Mod.Companion.loc(VehicleHudOverlay.INSTANCE.getID()), VehicleMainWeaponHudOverlay.INSTANCE.getID(), VehicleMainWeaponHudOverlay.INSTANCE
      );
      event.registerBelow(
         Mod.Companion.loc(VehicleMainWeaponHudOverlay.INSTANCE.getID()), VehicleCrosshairOverlay.INSTANCE.getID(), VehicleCrosshairOverlay.INSTANCE
      );
      event.registerBelowAll(StaminaOverlay.INSTANCE.getID(), StaminaOverlay.INSTANCE);
      event.registerBelowAll(AmmoCountOverlay.INSTANCE.getID(), AmmoCountOverlay.INSTANCE);
      event.registerBelowAll(ItemRendererFixOverlay.INSTANCE.getID(), ItemRendererFixOverlay.INSTANCE);
      event.registerBelowAll(CrossHairOverlay.INSTANCE.getID(), CrossHairOverlay.INSTANCE);
      event.registerBelowAll(HeatBarOverlay.INSTANCE.getID(), HeatBarOverlay.INSTANCE);
      event.registerBelowAll(DroneHudOverlay.INSTANCE.getID(), DroneHudOverlay.INSTANCE);
      event.registerBelowAll(RedTriangleOverlay.INSTANCE.getID(), RedTriangleOverlay.INSTANCE);
      event.registerBelowAll(HandsomeFrameOverlay.INSTANCE.getID(), HandsomeFrameOverlay.INSTANCE);
      event.registerBelowAll(SpyglassRangeOverlay.INSTANCE.getID(), SpyglassRangeOverlay.INSTANCE);
      event.registerBelowAll(TowOverlay.INSTANCE.getID(), TowOverlay.INSTANCE);
      event.registerBelowAll(MortarInfoOverlay.INSTANCE.getID(), MortarInfoOverlay.INSTANCE);
      event.registerBelowAll(Type63InfoOverlay.INSTANCE.getID(), Type63InfoOverlay.INSTANCE);
      event.registerBelowAll(SodayoRocketInfoOverlay.INSTANCE.getID(), SodayoRocketInfoOverlay.INSTANCE);
      event.registerAboveAll(IncomingMissileOverlay.INSTANCE.getID(), IncomingMissileOverlay.INSTANCE);
      event.registerAboveAll(AoaLimitOverlay.INSTANCE.getID(), AoaLimitOverlay.INSTANCE);
   }

   @SubscribeEvent
   public final void registerItemDecorations(@NotNull RegisterItemDecorationsEvent event) {
      Intrinsics.checkNotNullParameter(event, "event");
      event.register((ItemLike)ModItems.CONTAINER.get(), new ContainerItemDecorator());
      event.register((ItemLike)ModItems.LUCKY_CONTAINER.get(), new LuckyContainerItemDecorator());
   }

   @SubscribeEvent
   public final void onClientSetup(@Nullable FMLClientSetupEvent event) {
      CuriosRendererRegistry.register((Item)ModItems.PARACHUTE.get(), ClientRenderHandler::onClientSetup$lambda$25);
      CuriosRendererRegistry.register((Item)ModItems.THERMAL_IMAGING_GOGGLES.get(), ClientRenderHandler::onClientSetup$lambda$26);
   }

   @SubscribeEvent
   public final void registerLayer(@NotNull RegisterLayerDefinitions event) {
      Intrinsics.checkNotNullParameter(event, "event");
      event.registerLayerDefinition(ParachuteModel.Companion.getLAYER_LOCATION(), ClientRenderHandler::registerLayer$lambda$27);
      event.registerLayerDefinition(ThermalImagingGogglesModel.Companion.getLAYER_LOCATION(), ClientRenderHandler::registerLayer$lambda$28);
   }

   private static final ClientTooltipComponent registerTooltip$lambda$6(GunImageComponent it) {
      Intrinsics.checkNotNull(it);
      return new ClientGunImageTooltip(it);
   }

   private static final ClientTooltipComponent registerTooltip$lambda$7(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (ClientTooltipComponent)$tmp0.invoke(p0);
   }

   private static final ClientTooltipComponent registerTooltip$lambda$8(BocekImageComponent it) {
      Intrinsics.checkNotNull(it);
      return new ClientBocekImageTooltip(it);
   }

   private static final ClientTooltipComponent registerTooltip$lambda$9(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (ClientTooltipComponent)$tmp0.invoke(p0);
   }

   private static final ClientTooltipComponent registerTooltip$lambda$10(CellImageComponent it) {
      Intrinsics.checkNotNull(it);
      return new ClientCellImageTooltip(it);
   }

   private static final ClientTooltipComponent registerTooltip$lambda$11(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (ClientTooltipComponent)$tmp0.invoke(p0);
   }

   private static final ClientTooltipComponent registerTooltip$lambda$12(SentinelImageComponent it) {
      Intrinsics.checkNotNull(it);
      return new ClientSentinelImageTooltip(it);
   }

   private static final ClientTooltipComponent registerTooltip$lambda$13(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (ClientTooltipComponent)$tmp0.invoke(p0);
   }

   private static final ClientTooltipComponent registerTooltip$lambda$14(ChargingStationImageComponent it) {
      Intrinsics.checkNotNull(it);
      return new ClientChargingStationImageTooltip(it);
   }

   private static final ClientTooltipComponent registerTooltip$lambda$15(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (ClientTooltipComponent)$tmp0.invoke(p0);
   }

   private static final ClientTooltipComponent registerTooltip$lambda$16(DogTagImageComponent it) {
      Intrinsics.checkNotNull(it);
      return new ClientDogTagImageTooltip(it);
   }

   private static final ClientTooltipComponent registerTooltip$lambda$17(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (ClientTooltipComponent)$tmp0.invoke(p0);
   }

   private static final BlockEntityRenderer registerRenderers$lambda$18(Context var0) {
      return (BlockEntityRenderer)(new ContainerBlockEntityRenderer());
   }

   private static final BlockEntityRenderer registerRenderers$lambda$19(Context var0) {
      return new FuMO25BlockEntityRenderer();
   }

   private static final BlockEntityRenderer registerRenderers$lambda$20(Context var0) {
      return new ChargingStationBlockEntityRenderer();
   }

   private static final BlockEntityRenderer registerRenderers$lambda$21(Context var0) {
      return (BlockEntityRenderer)(new SmallContainerBlockEntityRenderer());
   }

   private static final BlockEntityRenderer registerRenderers$lambda$22(Context var0) {
      return (BlockEntityRenderer)(new LuckyContainerBlockEntityRenderer());
   }

   private static final BlockEntityRenderer registerRenderers$lambda$23(Context var0) {
      return (BlockEntityRenderer)(new VehicleAssemblingTableBlockEntityRenderer());
   }

   private static final BlockEntityRenderer registerRenderers$lambda$24(Context var0) {
      return new BlueprintResearchTableBlockEntityRenderer();
   }

   private static final ICurioRenderer onClientSetup$lambda$25() {
      return new ParachuteRenderer();
   }

   private static final ICurioRenderer onClientSetup$lambda$26() {
      return new ThermalImagingGogglesRenderer();
   }

   private static final LayerDefinition registerLayer$lambda$27() {
      return ParachuteModel.Companion.createBodyLayer();
   }

   private static final LayerDefinition registerLayer$lambda$28() {
      return ThermalImagingGogglesModel.Companion.createBodyLayer();
   }

      private static final class AircraftDropOrigin {
      private final int aircraftEntityId;
      @NotNull
      private final Vec3 localAttachment;
      @Nullable
      private Double firstAge;
      @NotNull
      private Vec3 initialLagOffset;

      public AircraftDropOrigin(int aircraftEntityId, @NotNull Vec3 localAttachment) {
         super();
         Intrinsics.checkNotNullParameter(localAttachment, "localAttachment");
         this.aircraftEntityId = aircraftEntityId;
         this.localAttachment = localAttachment;
         Vec3 var10001 = Vec3.ZERO;
         Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
         this.initialLagOffset = var10001;
      }

      public final int getAircraftEntityId() {
         return this.aircraftEntityId;
      }

      @NotNull
      public final Vec3 getLocalAttachment() {
         return this.localAttachment;
      }

      @Nullable
      public final Double getFirstAge() {
         return this.firstAge;
      }

      public final void setFirstAge(@Nullable Double var1) {
         this.firstAge = var1;
      }

      @NotNull
      public final Vec3 getInitialLagOffset() {
         return this.initialLagOffset;
      }

      public final void setInitialLagOffset(@NotNull Vec3 var1) {
         Intrinsics.checkNotNullParameter(var1, "value");
         this.initialLagOffset = var1;
      }
   }

         private static final class BulletRenderOrigin {
      @NotNull
      private final Vec3 fallback;
      @Nullable
      private final ClientRenderHandler.BulletRenderOriginResolver resolver;
      @Nullable
      private Vec3 resolvedOrigin;
      @Nullable
      private Double firstVisibleAge;

      public BulletRenderOrigin(@NotNull Vec3 fallback, @Nullable ClientRenderHandler.BulletRenderOriginResolver resolver) {
         super();
         Intrinsics.checkNotNullParameter(fallback, "fallback");
         this.fallback = fallback;
         this.resolver = resolver;
      }

      @Nullable
      public final Vec3 getResolvedOrigin() {
         return this.resolvedOrigin;
      }

      public final void setResolvedOrigin(@Nullable Vec3 var1) {
         this.resolvedOrigin = var1;
      }

      @Nullable
      public final Double getFirstVisibleAge() {
         return this.firstVisibleAge;
      }

      public final void setFirstVisibleAge(@Nullable Double var1) {
         this.firstVisibleAge = var1;
      }

      @NotNull
      public final Vec3 resolve(float partialTick) {
         if (this.resolver != null) {
            Vec3 var10000 = this.resolver.resolve(partialTick);
            if (var10000 != null) {
               Vec3 var2 = var10000;
               int $i$a$_takeIf_ClientRenderHandler$BulletRenderOrigin$resolve$1 = 0;
               var10000 = ClientRenderHandler.INSTANCE.isFinite(var2) ? var2 : null;
               if (var10000 != null) {
                  return var10000;
               }
            }
         }

         return this.fallback;
      }
   }

      public interface BulletRenderOriginResolver {
      @Nullable
      Vec3 resolve(float var1);
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[FlightRoundSampleStatus.values().length];

         try {
            var0[FlightRoundSampleStatus.ACTIVE.ordinal()] = 1;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[FlightRoundSampleStatus.UNOWNED.ordinal()] = 2;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
