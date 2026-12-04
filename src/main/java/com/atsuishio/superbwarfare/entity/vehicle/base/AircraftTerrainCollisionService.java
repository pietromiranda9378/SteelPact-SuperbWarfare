package com.atsuishio.superbwarfare.entity.vehicle.base;

import com.atsuishio.superbwarfare.api.aircraft.AircraftDamageSections;
import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftCollisionPart;
import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftCollisionRole;
import com.atsuishio.superbwarfare.api.vehicle.collision.AircraftCollisionSnapshot;
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageRequest;
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleDamageResult;
import com.atsuishio.superbwarfare.api.vehicle.damage.ResolvedVehicleModulePolicy;
import com.atsuishio.superbwarfare.api.vehicle.flight.AircraftFuselageWreck;
import com.atsuishio.superbwarfare.api.vehicle.flight.AircraftWreckBreakup;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingContactSweep;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingImpactModel;
import com.atsuishio.superbwarfare.api.vehicle.presentation.VehicleLandingImpactPresentation;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageLayout;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftDamageSurface;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftTerrainBox;
import com.atsuishio.superbwarfare.data.vehicle.subdata.OBBInfo;
import com.atsuishio.superbwarfare.diagnostics.EliteDiagnostics;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.tools.OBB;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref.IntRef;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4d;
import org.joml.Matrix4dc;
import org.joml.Quaterniond;
import org.joml.Vector3d;

public final class AircraftTerrainCollisionService {
   @NotNull
   private final VehicleEntity vehicle;
   @NotNull
   private final FixedWingWorldContactProbe probe;
   @NotNull
   private final AircraftGearImpactGate gearImpactGate;
   @NotNull
   private final AircraftWheelSupportService wheelSupport;
   private int lastContactTick;
   private int lastBodyContactTick;
   @Nullable
   private Integer lastGearSupportTick;
   private Vec3 gearTravelDirection;

   public AircraftTerrainCollisionService(@NotNull VehicleEntity vehicle) {
      super();
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      this.vehicle = vehicle;
      this.probe = new FixedWingWorldContactProbe(this.vehicle);
      this.gearImpactGate = new AircraftGearImpactGate(0.0, 1, null);
      this.wheelSupport = new AircraftWheelSupportService(this.vehicle, this.probe);
      this.lastContactTick = Integer.MIN_VALUE;
      this.lastBodyContactTick = Integer.MIN_VALUE;
      this.gearTravelDirection = Vec3.ZERO;
   }

   public final boolean recentContact() {
      return this.recent(this.lastBodyContactTick) || this.vehicle.isWreck() && this.recent(this.lastContactTick);
   }

   private final boolean recent(int tick) {
      if (tick != Integer.MIN_VALUE) {
         int var2 = this.vehicle.tickCount - tick;
         if (0 <= var2 ? var2 < 2 : false) {
            return true;
         }
      }

      return false;
   }

   public final void move(@NotNull Vec3 requested) {
      Intrinsics.checkNotNullParameter(requested, "requested");
      this.wheelSupport.pivotOnMainGear();
      AircraftCollisionSnapshot var10000 = this.vehicle.getAircraftCollisionSnapshot(1.0F);
      if (var10000 != null) {
         Object cells = null;
         boolean var131 = false;
         AircraftCollisionSnapshot snapshot = var10000;
         Vec3 incoming = this.vehicle.getDeltaMovement();
         var $this$any$iv = snapshot.getParts();
         int $i$f$any = 0;
         boolean var127;
         if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
            var127 = false;
         } else {
            Iterator canFollowGear = $this$any$iv.iterator();

            while (true) {
               if (!canFollowGear.hasNext()) {
                  var127 = false;
                  break;
               }

               Object element$iv = canFollowGear.next();
               AircraftCollisionPart it = (AircraftCollisionPart)element$iv;
               int $i$a$_any_AircraftTerrainCollisionService$move$gearDown$1 = 0;
               if (it.getRole() == AircraftCollisionRole.LANDING_GEAR && it.getActive()) {
                  var127 = true;
                  break;
               }
            }
         }

         boolean gearDown;
         label371: {
            gearDown = var127;
            $this$any$iv = this.wheelSupport.prepare(snapshot, requested);
            cells = new IntRef();
            if (gearDown) {
               int var48 = this.vehicle.tickCount - 1;
               if (this.lastGearSupportTick != null && this.lastGearSupportTick == var48) {
                  boolean var130 = false;
                  label366: {
                     OBBInfo var128 = (OBBInfo)CollectionsKt.lastOrNull($this$any$iv);
                     if (var128 != null) {
                        OBB var129 = var128.getOBB();
                        if (var129 != null) {
                           OBB it = var129;
                           int $i$a$_let_AircraftTerrainCollisionService$move$canFollowGear$1 = 0;
                           var130 = AircraftTerrainMotionSolver.INSTANCE.acceptsGearContact(new Vec3(0.0, 1.0, 0.0), it);
                           break label366;
                        }
                     }

                     var130 = false;
                  }

                  if (var130) {
                     var131 = true;
                     break label371;
                  }
               }
            }

            var131 = false;
         }

         boolean canFollowGear = var131;
         if (requested.x * requested.x + requested.z * requested.z > 1.0E-12) {
            this.gearTravelDirection = new Vec3(requested.x, 0.0, requested.z).normalize();
         }

         Vec3 var133;
         if (canFollowGear) {
            AircraftTerrainMotionSolver var132 = AircraftTerrainMotionSolver.INSTANCE;
            OBB var10001 = ((OBBInfo)CollectionsKt.first($this$any$iv)).getOBB();
            OBB var10002 = this.wheelSupport.getActive() ? this.wheelSupport.gearEnvelope() : ((OBBInfo)CollectionsKt.last($this$any$iv)).getOBB();
            Vec3 var10003 = this.gearTravelDirection;
            Intrinsics.checkNotNullExpressionValue(this.gearTravelDirection, "gearTravelDirection");
            var133 = var132.gearSupportReach(var10001, var10002, var10003);
         } else {
            var133 = Vec3.ZERO;
         }

         Vec3 gearReach = var133;
         AircraftTerrainMotionSolver var134 = AircraftTerrainMotionSolver.INSTANCE;
         Vec3 var157 = this.vehicle.getDeltaMovement();
         Intrinsics.checkNotNullExpressionValue(var157, "getDeltaMovement(...)");
         Intrinsics.checkNotNull(gearReach);
         AircraftTerrainMotionSolver.Result motion = var134.resolve(requested, var157, canFollowGear, gearReach, (_a0, _a1) -> AircraftTerrainCollisionService.move$lambda$2(this, sources, cells, _a0, _a1));
         Vec3 admitted = motion.getMovement();
         boolean bodyContact = motion.getBodyContact();
         boolean gearContact = motion.getGearContact();
         boolean complete = motion.getComplete();
         double normalSpeedSquared = motion.getNormalSpeedSquared();
         AircraftDamageLayout sectioned = AircraftDamageSections.layout(this.vehicle);
         if (bodyContact && complete && !this.vehicle.isWreck() && sectioned != null) {
            Iterable $this$filter$iv = snapshot.getParts();
            int $i$f$filter = 0;
            var destination$iv$iv = new ArrayList();
            int $i$f$filterTo = 0;

            for (Object element$iv$iv : $this$filter$iv) {
               AircraftCollisionPart it = (AircraftCollisionPart)element$iv$iv;
               int $i$a$_filter_AircraftTerrainCollisionService$move$core$1 = 0;
               if (it.getActive() && !it.getOnSection() && it.getWingSide() == 0 && it.getRole() != AircraftCollisionRole.LANDING_GEAR) {
                  destination$iv$iv.add(element$iv$iv);
               }
            }

            $this$filter$iv = (Iterable & List)destination$iv$iv;
            $i$f$filter = 0;
            destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$filter$iv, 10));
            $i$f$filterTo = 0;

            for (Object item$iv$iv : $this$filter$iv) {
               AircraftCollisionPart var102 = (AircraftCollisionPart)item$iv$iv;
               int $i$a$_map_AircraftTerrainCollisionService$move$core$2 = 0;
               destination$iv$iv.add(var102.toTerrainInfo$superbwarfare());
            }

            List core = (List)destination$iv$iv;
            FixedWingWorldContactProbe var135 = this.probe;
            var157 = Vec3.ZERO;
            Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
            FixedWingWorldContactProbe.Result coreHit = FixedWingWorldContactProbe.sample$default(var135, requested, var157, null, null, core, 12, null);
            if (coreHit.getComplete() && coreHit.getContact() == null && !coreHit.getBodyOverlap()) {
               boolean torn = false;
               Matrix4d frame = new Matrix4d((Matrix4dc)this.vehicle.getVehicleTransform(1.0F));
               Quaterniond rotation = frame.getNormalizedRotation(new Quaterniond());

               for (AircraftDamageSurface surface : sectioned.getSurfaces()) {
                  Iterable $this$firstOrNull$iv = (Iterable)CollectionsKt.getIndices(surface.getSections());
                  int $i$f$firstOrNull = 0;
                  Iterator var28 = $this$firstOrNull$iv.iterator();

                  while (true) {
                     if (!var28.hasNext()) {
                        var10000 = null;
                        break;
                     }

                     Object element$iv = var28.next();
                     int index = ((Number)element$iv).intValue();
                     int $i$a$_firstOrNull_AircraftTerrainCollisionService$move$struck$1 = 0;
                     AircraftTerrainBox box = surface.getSections().get(index);
                     boolean var136;
                     if (AircraftDamageSections.gone(this.vehicle, AircraftDamageSections.moduleId(surface.getId(), index))) {
                        var136 = false;
                     } else {
                        label399: {
                           Vec3 centre = box.getMinimum().add(box.getMaximum()).scale(0.5);
                           Vector3d world = frame.transformPosition(new Vector3d(centre.x, centre.y, centre.z));
                           OBBInfo contact = new OBBInfo();
                           int $i$a$_apply_AircraftTerrainCollisionService$move$struck$1$info$1 = 0;
                           contact.setSize(box.getMaximum().subtract(box.getMinimum()).scale(0.5));
                           contact.getOBB().center.set(world.x, world.y, world.z);
                           contact.getOBB().updateRotation(rotation);
                           FixedWingWorldContactProbe var137 = this.probe;
                           var157 = Vec3.ZERO;
                           Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
                           FixedWingWorldContactProbe.Result contactx = FixedWingWorldContactProbe.sample$default(
                              var137, requested, var157, null, null, CollectionsKt.listOf(contact), 12, null
                           );
                           FixedWingContactSweep.Contact var138 = contactx.getContact();
                           Vec3 normal = var138 != null ? var138.getNormal() : null;
                           if (contactx.getComplete() && normal != null) {
                              FixedWingImpactModel var139 = FixedWingImpactModel.INSTANCE;
                              Intrinsics.checkNotNull(incoming);
                              if (var139.shearsWing(incoming, normal)) {
                                 var136 = true;
                                 break label399;
                              }
                           }

                           var136 = false;
                        }
                     }

                     if (var136) {
                        var10000 = (AircraftCollisionSnapshot)element$iv;
                        break;
                     }
                  }

                  Integer var141 = (Integer)var10000;
                  if ((Integer)var10000 != null) {
                     int var98 = var141;
                     AircraftDamageSections.tear(this.vehicle, surface, var98);
                     Entity var142 = this.vehicle;
                     Object[] var103 = new Object[]{"surface", surface.getId(), "section", var98, "incoming_speed", incoming.length()};
                     EliteDiagnostics.record(var142, "aircraft_terrain_contact", "SECTION_TEAR", var103);
                     torn = true;
                  }
               }

               if (torn) {
                  this.move(requested);
                  return;
               }
            }
         }

         if (bodyContact && complete && !this.vehicle.isWreck() && sectioned == null) {
            Iterable $this$filter$iv = snapshot.getParts();
            int $i$f$filter = 0;
            var destination$iv$iv = new ArrayList();
            int $i$f$filterTo = 0;

            for (Object element$iv$ivx : $this$filter$iv) {
               AircraftCollisionPart it = (AircraftCollisionPart)element$iv$ivx;
               int $i$a$_filter_AircraftTerrainCollisionService$move$core$3 = 0;
               if (it.getActive() && it.getWingSide() == 0 && it.getRole() != AircraftCollisionRole.LANDING_GEAR) {
                  destination$iv$iv.add(element$iv$ivx);
               }
            }

            $this$filter$iv = (Iterable & List)destination$iv$iv;
            $i$f$filter = 0;
            destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$filter$iv, 10));
            $i$f$filterTo = 0;

            for (Object item$iv$iv : $this$filter$iv) {
               AircraftCollisionPart var105 = (AircraftCollisionPart)item$iv$iv;
               int $i$a$_map_AircraftTerrainCollisionService$move$core$4 = 0;
               destination$iv$iv.add(var105.toTerrainInfo$superbwarfare());
            }

            List core = (List)destination$iv$iv;
            FixedWingWorldContactProbe var143 = this.probe;
            var157 = Vec3.ZERO;
            Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
            FixedWingWorldContactProbe.Result coreHit = FixedWingWorldContactProbe.sample$default(var143, requested, var157, null, null, core, 12, null);
            if (coreHit.getComplete() && coreHit.getContact() == null && !coreHit.getBodyOverlap()) {
               $i$f$filter = 0;

               for (int side = 1; side < 3; side++) {
                  Iterable $this$filter$ivx = snapshot.getParts();
                  int $i$f$filterx = 0;
                  var destination$iv$ivx = new ArrayList();
                  int $i$f$filterTox = 0;

                  for (Object element$iv$ivxx : $this$filter$ivx) {
                     AircraftCollisionPart it = (AircraftCollisionPart)element$iv$ivxx;
                     int $i$a$_filter_AircraftTerrainCollisionService$move$wing$1 = 0;
                     if (it.getActive() && it.getWingSide() == side) {
                        destination$iv$ivx.add(element$iv$ivxx);
                     }
                  }

                  var var83 = (Iterable & List)destination$iv$ivx;
                  $i$f$filterx = 0;
                  destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault(var83, 10));
                  $i$f$filterTox = 0;

                  for (Object item$iv$iv : var83) {
                     AircraftCollisionPart var123 = (AircraftCollisionPart)item$iv$iv;
                     int $i$a$_map_AircraftTerrainCollisionService$move$wing$2 = 0;
                     destination$iv$ivx.add(var123.toTerrainInfo$superbwarfare());
                  }

                  destination$iv$iv = (List)destination$iv$ivx;
                  if (!destination$iv$iv.isEmpty()) {
                     FixedWingWorldContactProbe var144 = this.probe;
                     var157 = Vec3.ZERO;
                     Intrinsics.checkNotNullExpressionValue(Vec3.ZERO, "ZERO");
                     FixedWingWorldContactProbe.Result hit = FixedWingWorldContactProbe.sample$default(
                        var144, requested, var157, null, null, destination$iv$iv, 12, null
                     );
                     FixedWingContactSweep.Contact contact = hit.getContact();
                     if (hit.getComplete() && contact != null) {
                        FixedWingImpactModel var145 = FixedWingImpactModel.INSTANCE;
                        Intrinsics.checkNotNull(incoming);
                        if (var145.shearsWing(incoming, contact.getNormal())) {
                           $i$f$filter |= side;
                        }
                     }
                  }
               }

               if ($i$f$filter != 0) {
                  AircraftWreckBreakup breakup = AircraftWreckBreakup.INSTANCE;
                  int before = AircraftWreckBreakup.mask(this.vehicle);
                  VehicleEntity var153 = this.vehicle;
                  Intrinsics.checkNotNull(incoming);
                  breakup.detach(var153, $i$f$filter, incoming);
                  if (AircraftWreckBreakup.mask(this.vehicle) != before) {
                     Entity var152 = this.vehicle;
                     Object[] var87 = new Object[]{"sides", $i$f$filter, "health", this.vehicle.getHealth(), "incoming_speed", incoming.length()};
                     EliteDiagnostics.record(var152, "aircraft_terrain_contact", "WING_SHEAR", var87);
                     this.move(requested);
                     return;
                  }
               }
            }
         }

         if (bodyContact || gearContact) {
            this.lastContactTick = this.vehicle.tickCount;
         }

         if (bodyContact) {
            this.lastBodyContactTick = this.vehicle.tickCount;
         }

         this.vehicle.setPos(this.vehicle.getX() + admitted.x, this.vehicle.getY() + admitted.y, this.vehicle.getZ() + admitted.z);
         this.vehicle.setDeltaMovement(motion.getVelocity());
         this.vehicle.horizontalCollision = motion.getHorizontal();
         this.vehicle.verticalCollision = motion.getVertical();
         this.vehicle.verticalCollisionBelow = motion.getBelow();
         this.vehicle.minorHorizontalCollision = false;
         this.vehicle.setOnGroundForCollision$superbwarfare(motion.getBelow(), admitted);
         this.wheelSupport.afterMove(motion);
         this.lastGearSupportTick = !complete || !motion.getGearGroundContact() && !this.wheelSupport.getSupported() ? null : this.vehicle.tickCount;
         if (this.lastGearSupportTick == null) {
            this.gearTravelDirection = Vec3.ZERO;
         }

         double gearImpactSpeed = this.gearImpactGate
            .sample(this.vehicle.level().getGameTime(), complete, motion.getGearGroundContact(), motion.getGearImpactSpeedBlocksPerTick());
         if (gearImpactSpeed > 0.0 && !this.vehicle.isWreck() && !this.wheelSupport.getActive()) {
            VehicleLandingImpactPresentation.onGearImpact(this.vehicle, gearImpactSpeed);
         }

         float appliedDamage = 0.0F;
         boolean destructive = false;
         if ((bodyContact || gearContact) && !this.vehicle.isWreck()) {
            FixedWingImpactModel.Damage damage = FixedWingImpactModel.INSTANCE
               .afterWingLoss(
                  AircraftWreckBreakup.mask(this.vehicle),
                  complete,
                  bodyContact,
                  motion.getGearImpactSpeedBlocksPerTick(),
                  incoming.lengthSqr() * 400.0,
                  motion.getDamage()
               );
            destructive = damage.getDestructive();
            if (damage.getHealthFraction() > 0.0 && (destructive || this.vehicle.getCollisionCoolDown() == 0)) {
               RegistryAccess var146 = this.vehicle.level().registryAccess();
               Intrinsics.checkNotNullExpressionValue(var146, "registryAccess(...)");
               Entity var154 = this.vehicle;
               Entity var162 = this.vehicle.getLastDriver();
               if (var162 == null) {
                  var162 = this.vehicle;
               }

               DamageSource source = ModDamageTypes.causeVehicleStrikeDamage(var146, var154, var162);
               ResolvedVehicleDamageResult result = this.vehicle
                  .applyResolvedDamage(
                     new ResolvedVehicleDamageRequest(
                        source,
                        (float)(this.vehicle.getMaxHealth() * damage.getHealthFraction()),
                        ResolvedVehicleModulePolicy.SKIP_NATIVE,
                        null,
                        false,
                        destructive,
                        24,
                        null
                     )
                  );
               if (result.getAccepted()) {
                  appliedDamage = result.getAppliedDamage();
                  this.vehicle.setCollisionCoolDown(4);
                  if (this.vehicle.getHealth() <= 0.0F) {
                     AircraftWreckBreakup var147 = AircraftWreckBreakup.INSTANCE;
                     VehicleEntity var155 = this.vehicle;
                     Intrinsics.checkNotNull(incoming);
                     var147.detach(var155, 3, incoming);
                  }
               }
            }
         }

         if (complete && (bodyContact || motion.getGearGroundContact())) {
            AircraftFuselageWreck var148 = AircraftFuselageWreck.INSTANCE;
            VehicleEntity var156 = this.vehicle;
            Intrinsics.checkNotNull(incoming);
            var148.contact(var156, incoming, motion.getBelow());
         }

         Level var149 = this.vehicle.level();
         Intrinsics.checkNotNullExpressionValue(var149, "level(...)");
         if (EliteDiagnostics.isEnabled(var149) && (bodyContact || gearContact || !complete || this.vehicle.tickCount % 20 == 0)) {
            Entity var150 = this.vehicle;
            Object[] var77 = new Object[46];
            var77[0] = "defined_boxes";
            var77[1] = snapshot.getParts().size();
            var77[2] = "active_boxes";
            var var86 = snapshot.getParts();
            byte var43 = 3;
            String var41 = "MOVE";
            String var40 = "aircraft_terrain_contact";
            Entity var39 = var150;
            int $i$f$count = 0;
            int var151;
            if (var86 instanceof Collection && ((Collection)var86).isEmpty()) {
               var151 = 0;
            } else {
               int count$iv = 0;

               for (Object element$ivx : var86) {
                  AircraftCollisionPart it = (AircraftCollisionPart)element$ivx;
                  int $i$a$_count_AircraftTerrainCollisionService$move$1 = 0;
                  if (it.getActive()) {
                     if (++count$iv < 0) {
                        CollectionsKt.throwCountOverflow();
                     }
                  }
               }

               var151 = count$iv;
            }

            int var44 = var151;
            var77[var43] = var44;
            var77[4] = "terrain_samples";
            var77[5] = $this$any$iv.size();
            var77[6] = "gear_deployed";
            var77[7] = gearDown;
            var77[8] = "fuselage_contact";
            var77[9] = bodyContact;
            var77[10] = "gear_contact";
            var77[11] = gearContact;
            var77[12] = "gear_ground_contact";
            var77[13] = motion.getGearGroundContact();
            var77[14] = "gear_approach_speed_blocks_per_tick";
            var77[15] = motion.getGearImpactSpeedBlocksPerTick();
            var77[16] = "gear_impact_event";
            var77[17] = gearImpactSpeed > 0.0;
            var77[18] = "gear_follow_eligible";
            var77[19] = canFollowGear;
            var77[20] = "gear_step_used";
            var77[21] = motion.getGearStepUsed();
            var77[22] = "support_adjustment_blocks";
            var77[23] = motion.getSupportAdjustmentBlocks();
            var77[24] = "normal_speed_squared_mps";
            var77[25] = normalSpeedSquared;
            var77[26] = "damage";
            var77[27] = appliedDamage;
            var77[28] = "destructive";
            var77[29] = destructive;
            var77[30] = "query_complete";
            var77[31] = complete;
            var77[32] = "query_cells";
            var77[33] = cells.element;
            var77[34] = "requested_x";
            var77[35] = requested.x;
            var77[36] = "requested_y";
            var77[37] = requested.y;
            var77[38] = "requested_z";
            var77[39] = requested.z;
            var77[40] = "admitted_x";
            var77[41] = admitted.x;
            var77[42] = "admitted_y";
            var77[43] = admitted.y;
            var77[44] = "admitted_z";
            var77[45] = admitted.z;
            EliteDiagnostics.record(var39, var40, var41, var77);
         }
      }
   }

   private static final AircraftTerrainMotionSolver.Query move$lambda$2(
      AircraftTerrainCollisionService this$0, List $sources, IntRef $cells, Vec3 remaining, Vec3 admitted
   ) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($sources, "$sources");
      Intrinsics.checkNotNullParameter($cells, "$cells");
      Intrinsics.checkNotNullParameter(remaining, "remaining");
      Intrinsics.checkNotNullParameter(admitted, "admitted");
      FixedWingWorldContactProbe.Result sample = FixedWingWorldContactProbe.sample$default(this$0.probe, remaining, admitted, null, null, $sources, 12, null);
      $cells.element = $cells.element + sample.getCells();
      return new AircraftTerrainMotionSolver.Query(sample.getContact(), sample.getLandingGear(), sample.getComplete());
   }
}
