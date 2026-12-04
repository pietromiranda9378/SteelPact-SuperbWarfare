package com.atsuishio.superbwarfare.api.vehicle.weapon;

import com.atsuishio.superbwarfare.api.aircraft.AircraftGunPodGroups;
import com.atsuishio.superbwarfare.data.StringOrVec3;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.data.gun.ProjectileBeltResolution;
import com.atsuishio.superbwarfare.data.gun.ProjectileBeltResolutionStatus;
import com.atsuishio.superbwarfare.data.gun.ProjectileInfo;
import com.atsuishio.superbwarfare.data.gun.ShootPos;
import com.atsuishio.superbwarfare.data.vehicle.subdata.SeatInfo;
import com.atsuishio.superbwarfare.data.vehicle.subdata.VehicleAttachmentInfo;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref.ObjectRef;
import kotlin.text.StringsKt;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleFixedGunBanks {
   @NotNull
   public static final VehicleFixedGunBanks INSTANCE = new VehicleFixedGunBanks();
   public static final int MAX_GUNS = 8;
   public static final int MAX_EVENTS_PER_TICK = 10;
   private static final int MAX_MUZZLES = 32;
   @NotNull
   private static final Set<String> projectileTypes;
   @NotNull
   private static final Set<String> podRocketProjectileTypes;

   private VehicleFixedGunBanks() {
   }

   public final boolean isPodRocketProjectile$superbwarfare(@NotNull String itemId) {
      Intrinsics.checkNotNullParameter(itemId, "itemId");
      return podRocketProjectileTypes.contains(itemId) || StringsKt.contains(itemId, "rocket", true);
   }

   public final boolean allowsPodRocketChannel$superbwarfare(boolean isPod, @NotNull String projectileItemId) {
      Intrinsics.checkNotNullParameter(projectileItemId, "projectileItemId");
      return isPod && this.isPodRocketProjectile$superbwarfare(projectileItemId);
   }

   @Nullable
   public final int[] memberIndices$superbwarfare(@NotNull List<String> bank, @NotNull List<String> owned, int maximum) {
      Intrinsics.checkNotNullParameter(bank, "bank");
      Intrinsics.checkNotNullParameter(owned, "owned");
      int indices = bank.size();
      if (1 <= indices ? indices > maximum : true) {
         return null;
      } else {
         int[] indicesx = new int[bank.size()];
         Iterator var5 = bank.iterator();
         int var6 = 0;

         while (var5.hasNext()) {
            int ordinal = var6++;
            String name = (String)var5.next();
            if (!StringsKt.isBlank(name) && name.length() <= 96) {
               CharSequence $this$any$iv = name;
               int $i$f$any = 0;
               int var11 = 0;

               boolean var10000;
               while (true) {
                  if (var11 >= $this$any$iv.length()) {
                     var10000 = false;
                     break;
                  }

                  char element$iv = $this$any$iv.charAt(var11);
                  int $i$a$_any_VehicleFixedGunBanks$memberIndices$1 = 0;
                  if (Character.isISOControl(element$iv)) {
                     var10000 = true;
                     break;
                  }

                  var11++;
               }

               if (!var10000) {
                  if (bank.indexOf(name) != ordinal) {
                     return null;
                  }

                  int index = owned.indexOf(name);
                  if (index >= 0 && owned.lastIndexOf(name) == index) {
                     indicesx[ordinal] = index;
                     continue;
                  }

                  return null;
               }
            }

            return null;
         }

         return indicesx;
      }
   }

   // $VF: synthetic method
   public static int[] memberIndices$superbwarfare$default(VehicleFixedGunBanks var0, List var1, List var2, int var3, int var4, Object var5) {
      if ((var4 & 4) != 0) {
         var3 = 8;
      }

      return var0.memberIndices$superbwarfare(var1, var2, var3);
   }

   public final boolean ownsMember$superbwarfare(@NotNull List<? extends List<String>> seatWeapons, int bankSeat, @NotNull String name) {
      Intrinsics.checkNotNullParameter(seatWeapons, "seatWeapons");
      Intrinsics.checkNotNullParameter(name, "name");
      List var10000 = (List)CollectionsKt.getOrNull(seatWeapons, bankSeat);
      if (var10000 == null) {
         return false;
      } else {
         List own = var10000;
         var $this$count$iv = own;
         int $i$f$count = 0;
         int var12;
         if ($this$count$iv instanceof Collection && ((Collection)$this$count$iv).isEmpty()) {
            var12 = 0;
         } else {
            int count$iv = 0;

            for (Object element$iv : $this$count$iv) {
               String it = (String)element$iv;
               int $i$a$_count_VehicleFixedGunBanks$ownsMember$1 = 0;
               if (Intrinsics.areEqual(it, name)) {
                  if (++count$iv < 0) {
                     CollectionsKt.throwCountOverflow();
                  }
               }
            }

            var12 = count$iv;
         }

         return var12 == 1;
      }
   }

   @Nullable
   public final Integer eventCapacity$superbwarfare(int rpm) {
      return (1 <= rpm ? rpm >= 12001 : true) ? null : (rpm + 1199) / 1200;
   }

   public final boolean matchesAuthoredRate$superbwarfare(@NotNull VehicleWeaponScheduleProfile profile, int rpm) {
      Intrinsics.checkNotNullParameter(profile, "profile");
      return profile.getBulletRpm() == rpm && profile.getEventRpm() == AircraftRoundConsolidation.eventRpm(rpm, profile.getRoundWeight());
   }

   @Nullable
   public final List<String> bankSnapshot(@NotNull VehicleWeaponSelection selection) {
      Intrinsics.checkNotNullParameter(selection, "selection");
      List var10000 = AircraftGunPodGroups.INSTANCE.bank(selection);
      if (var10000 == null) {
         SeatInfo var5 = selection.getVehicle().getSeat(selection.getSeatIndex());
         if (var5 != null) {
            var10000 = var5.getFixedGunBank();
            if (var10000 != null) {
               List var2 = var10000;
               int $i$a$_takeIf_VehicleFixedGunBanks$bankSnapshot$1 = 0;
               var10000 = var2.contains(selection.getWeaponName()) ? var2 : null;
               if (var10000 != null) {
                  return CollectionsKt.toList(var10000);
               }
            }
         }

         var10000 = null;
      }

      return var10000;
   }

   @Nullable
   public final List<ResolvedVehicleWeaponSchedule> expand(
      @NotNull ResolvedVehicleWeaponSchedule anchor, boolean primary, @Nullable Function1<? super String, Unit> reject
   ) {
      Intrinsics.checkNotNullParameter(anchor, "anchor");
      VehicleWeaponSelection selection = anchor.getSelection();
      VehicleEntity vehicle = selection.getVehicle();
      SeatInfo var10000 = vehicle.getSeat(selection.getSeatIndex());
      if (var10000 == null) {
         return expand$refuse(reject, "no seat " + selection.getSeatIndex());
      } else {
         SeatInfo seat = var10000;
         List podBank = AircraftGunPodGroups.INSTANCE.bank(selection);
         List var38 = podBank;
         if (podBank == null) {
            var38 = seat.getFixedGunBank();
         }

         List bank = var38;
         if (podBank != null || !bank.isEmpty() && bank.contains(selection.getWeaponName())) {
            if (selection.getController().getVehicle() == vehicle && selection.getController().isAlive()) {
               int[] var39 = this.memberIndices$superbwarfare(bank, vehicle.getWeaponIds(selection.getSeatIndex()), podBank != null ? 24 : 8);
               if (var39 == null) {
                  return expand$refuse(reject, "bank " + bank + " is not listed once each on seat " + selection.getSeatIndex());
               } else {
                  int[] indices = var39;
                  ArrayList result = new ArrayList(bank.size());
                  HashSet muzzleOwners = new HashSet();
                  int var12 = 0;

                  for (int var13 = indices.length; var12 < var13; var12++) {
                     int index = indices[var12];
                     ResolvedVehicleWeaponSchedule var40;
                     if (index == selection.getWeaponIndex()) {
                        var40 = anchor;
                     } else {
                        var40 = VehicleWeaponScheduleProviders.INSTANCE.resolve$superbwarfare(vehicle, selection.getController(), index);
                        if (var40 == null) {
                           return expand$refuse(reject, "member " + index + " has no schedule");
                        }
                     }

                     ResolvedVehicleWeaponSchedule resolved = var40;
                     VehicleWeaponSelection member = resolved.getSelection();
                     Iterable isPodChannel = vehicle.computed().seats();
                     int $i$f$map = 0;
                     var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault(isPodChannel, 10));
                     int $i$f$mapTo = 0;

                     for (Object item$iv$iv : isPodChannel) {
                        SeatInfo it = (SeatInfo)item$iv$iv;
                        int $i$a$_map_VehicleFixedGunBanks$expand$1 = 0;
                        destination$iv$iv.add(it.weapons());
                     }

                     if (!this.ownsMember$superbwarfare((List<? extends List<String>>)destination$iv$iv, selection.getSeatIndex(), member.getWeaponName())) {
                        return expand$refuse(reject, member.getWeaponName() + " is not owned by seat " + selection.getSeatIndex());
                     }

                     boolean isPodChannelx = podBank != null && AircraftGunPodGroups.INSTANCE.isPod(vehicle, member.getWeaponName());
                     if (!isPodChannelx || member.getGunData().ammo.get() > 0) {
                        Object var30 = null;
                        boolean var42 = false;
                        ObjectRef invalid = new ObjectRef();
                        invalid.element = "";
                        if (!this.validGun(member, member.getGunData(), isPodChannelx, _a0 -> VehicleFixedGunBanks.expand$lambda$4(invalid, _a0))) {
                           return expand$refuse(reject, member.getWeaponName() + ": " + invalid.element);
                        }

                        VehicleWeaponScheduleProfile profile = resolved.getProfile();
                        Integer var41 = this.eventCapacity$superbwarfare(profile.getEventRpm());
                        if (var41 == null) {
                           return expand$refuse(reject, member.getWeaponName() + ": event rate " + profile.getEventRpm() + " out of range");
                        }

                        label163: {
                           var30 = var41;
                           $i$f$mapTo = member.getGunData().get(GunProp.RPM).intValue();
                           boolean var32 = this.allowsPodRocketChannel$superbwarfare(isPodChannelx, member.getGunData().get(GunProp.PROJECTILE).getItemId());
                           label126:
                           if (!this.matchesAuthoredRate$superbwarfare(profile, $i$f$mapTo)) {
                              if (var32) {
                                 int var34 = profile.getEventRpm();
                                 if ((1 <= var34 ? var34 <= $i$f$mapTo : false) && profile.getBulletRpm() == profile.getEventRpm()) {
                                    break label126;
                                 }
                              }

                              var42 = false;
                              break label163;
                           }

                           var42 = true;
                        }

                        boolean rateOk = var42;
                        if (profile.getProjectilesPerEvent() != 1 || !rateOk || profile.getMaxCatchUpEvents() > 10) {
                           return expand$refuse(
                              reject,
                              member.getWeaponName()
                                 + ": profile "
                                 + profile.getId()
                                 + " ("
                                 + profile.getProjectilesPerEvent()
                                 + "/event, "
                                 + profile.getBulletRpm()
                                 + "/"
                                 + profile.getEventRpm()
                                 + " rpm, catch-up "
                                 + profile.getMaxCatchUpEvents()
                                 + ") does not match "
                                 + $i$f$mapTo
                                 + " rpm"
                           );
                        }

                        Iterator var43 = member.getGunData().get(GunProp.SHOOT_POS).getMuzzleAttachments().iterator();
                        Intrinsics.checkNotNullExpressionValue(var43, "iterator(...)");
                        Iterator var35 = var43;

                        while (var35.hasNext()) {
                           var10000 = (SeatInfo)var35.next();
                           Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
                           String muzzle = (String)var10000;
                           if (!muzzleOwners.add(muzzle)) {
                              return expand$refuse(reject, member.getWeaponName() + ": muzzle " + muzzle + " is shared");
                           }
                        }

                        if (podBank != null || primary || index == selection.getWeaponIndex()) {
                           int var36 = Math.max(profile.getMaxCatchUpEvents(), var30);
                           result.add(
                              ResolvedVehicleWeaponSchedule.copy$default(
                                 resolved,
                                 null,
                                 null,
                                 null,
                                 VehicleWeaponScheduleProfile.copy$default(
                                    profile, null, 0, 0, 0, 0, null, false, true, 0, var36, 0.0F, 0.0F, 0.0F, false, 0, 0, 64895, null
                                 ),
                                 7,
                                 null
                              )
                           );
                        }
                     }
                  }

                  return result;
               }
            } else {
               return expand$refuse(reject, "controller not aboard");
            }
         } else {
            return CollectionsKt.listOf(anchor);
         }
      }
   }

   // $VF: synthetic method
   public static List expand$default(VehicleFixedGunBanks var0, ResolvedVehicleWeaponSchedule var1, boolean var2, Function1 var3, int var4, Object var5) {
      if ((var4 & 4) != 0) {
         var3 = null;
      }

      return var0.expand(var1, var2, var3);
   }

   public final boolean permitsEvent(@NotNull VehicleWeaponSelection selection, @NotNull VehicleWeaponScheduleProfile profile) {
      Intrinsics.checkNotNullParameter(selection, "selection");
      Intrinsics.checkNotNullParameter(profile, "profile");
      GunData var10000 = selection.getVehicle().getGunData(selection.getSeatIndex(), selection.getWeaponIndex());
      if (var10000 == null) {
         return false;
      } else {
         GunData data = var10000;
         boolean isPod = AircraftGunPodGroups.INSTANCE.isPod(selection.getVehicle(), selection.getWeaponName());
         if (!isPod || data.ammo.get() > 0 && AircraftGunPodGroups.INSTANCE.equipped(selection.getVehicle()).contains(selection.getWeaponName())) {
            boolean var10 = false;
            label66: {
               int authoredRpm = data.get(GunProp.RPM).intValue();
               boolean podRocket = this.allowsPodRocketChannel$superbwarfare(isPod, data.get(GunProp.PROJECTILE).getItemId());
               label46:
               if (!this.matchesAuthoredRate$superbwarfare(profile, authoredRpm)) {
                  if (podRocket) {
                     int belt = profile.getEventRpm();
                     if ((1 <= belt ? belt <= authoredRpm : false) && profile.getBulletRpm() == profile.getEventRpm()) {
                        break label46;
                     }
                  }

                  var10 = false;
                  break label66;
               }

               var10 = true;
            }

            boolean rateOk = var10;
            if (validGun$default(this, selection, data, isPod, null, 8, null) && rateOk) {
               ProjectileBeltResolution belt = data.resolveProjectileBelt();
               if (belt.getStatus() == ProjectileBeltResolutionStatus.INVALID) {
                  return true;
               } else {
                  GunData var10001 = belt.getProjectileData();
                  if (var10001 == null) {
                     var10001 = data;
                  }

                  return this.supportedProjectile(var10001, isPod);
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   public final boolean sameDirection$superbwarfare(@NotNull Vec3 frame, @NotNull StringOrVec3 authored) {
      Intrinsics.checkNotNullParameter(frame, "frame");
      Intrinsics.checkNotNullParameter(authored, "authored");
      return Intrinsics.areEqual(authored.getVec3(), frame);
   }

   private final boolean supportedProjectile(GunData data, boolean allowPodRockets) {
      ProjectileInfo projectile = data.get(GunProp.PROJECTILE);
      if (this.allowsPodRocketChannel$superbwarfare(allowPodRockets, projectile.getItemId())) {
         return true;
      } else {
         if (projectileTypes.contains(projectile.getItemId())) {
            if (projectile.data == null) {
               return true;
            }

            JsonObject var10000 = projectile.data;
            Intrinsics.checkNotNull(projectile.data);
            if (var10000.entrySet().isEmpty()) {
               return true;
            }
         }

         return false;
      }
   }

   // $VF: synthetic method
   static boolean supportedProjectile$default(VehicleFixedGunBanks var0, GunData var1, boolean var2, int var3, Object var4) {
      if ((var3 & 2) != 0) {
         var2 = false;
      }

      return var0.supportedProjectile(var1, var2);
   }

   private final boolean validGun(VehicleWeaponSelection selection, GunData data, boolean allowPodRockets, Function1<? super String, Unit> refuse) {
      if (data.get(GunProp.PROJECTILE_AMOUNT).intValue() != 1
         || data.get(GunProp.AMMO_COST_PER_SHOOT).intValue() != 1
         || data.get(GunProp.MAGAZINE).intValue() <= 0) {
         return validGun$invalid(refuse, "not a one-round magazine gun");
      } else if (!this.supportedProjectile(data, allowPodRockets)) {
         return validGun$invalid(refuse, "projectile " + data.get(GunProp.PROJECTILE).getItemId() + " is not a gun round");
      } else {
         boolean podRocket = this.allowsPodRocketChannel$superbwarfare(allowPodRockets, data.get(GunProp.PROJECTILE).getItemId());
         ShootPos shootPos = data.get(GunProp.SHOOT_POS);
         int count = shootPos.getPositions().size();
         boolean station = selection.getVehicle().isHullParentedPassengerWeaponStation()
            && selection.getVehicle().isPassengerWeaponStationWeapon(selection.getSeatIndex(), selection.getWeaponIndex());
         String attachments = shootPos.getTransform();
         String var10000;
         if (Intrinsics.areEqual(attachments, "Vehicle")) {
            var10000 = "Vehicle";
         } else {
            if (!Intrinsics.areEqual(attachments, "WeaponStationBarrel")) {
               return validGun$invalid(refuse, "transform " + shootPos.getTransform() + " is not bankable");
            }

            if (!station) {
               return validGun$invalid(refuse, "station barrel gun on seat " + selection.getSeatIndex() + ", which does not aim the station");
            }

            var10000 = "WeaponStationBarrel";
         }

         String parent = var10000;
         if ((!shootPos.getBoundUpWithAmmoAmount() || podRocket)
            && (1 <= count ? count < 33 : false)
            && shootPos.getDirections().size() == count
            && shootPos.getMuzzleAttachments().size() == count
            && Intrinsics.areEqual(shootPos.getMuzzleDirectionAttachments(), shootPos.getMuzzleAttachments())) {
            Map attachmentsx = selection.getVehicle().computed().getAttachments();
            int index = 0;

            while (true) {
               if (index >= count) {
                  return true;
               }

               VehicleAttachmentInfo var24 = (VehicleAttachmentInfo)attachmentsx.get(shootPos.getMuzzleAttachments().get(index));
               if (var24 == null) {
                  return validGun$invalid(refuse, "no attachment " + shootPos.getMuzzleAttachments().get(index));
               }

               VehicleAttachmentInfo frame = var24;
               var10000 = shootPos.getPositions().get(index);
               Intrinsics.checkNotNullExpressionValue(var10000, "get(...)");
               Vec3 position = (Vec3)var10000;
               Vec3 direction = frame.getDirection();
               if (!Intrinsics.areEqual(frame.getParent(), parent) || !Intrinsics.areEqual(frame.getPosition(), position)) {
                  break;
               }

               if (Intrinsics.areEqual(parent, "WeaponStationBarrel")) {
                  Vec3 var10001 = frame.getDirection();
                  Object var10002 = shootPos.getDirections().get(index);
                  Intrinsics.checkNotNullExpressionValue(var10002, "get(...)");
                  if (!this.sameDirection$superbwarfare(var10001, (StringOrVec3)var10002)) {
                     break;
                  }
               }

               double var15 = position.x;
               if (Double.isInfinite(var15) || Double.isNaN(var15)) {
                  break;
               }

               var15 = position.y;
               if (Double.isInfinite(var15) || Double.isNaN(var15)) {
                  break;
               }

               var15 = position.z;
               if (Double.isInfinite(var15) || Double.isNaN(var15)) {
                  break;
               }

               var15 = direction.x;
               if (Double.isInfinite(var15) || Double.isNaN(var15)) {
                  break;
               }

               var15 = direction.y;
               if (Double.isInfinite(var15) || Double.isNaN(var15)) {
                  break;
               }

               var15 = direction.z;
               if (Double.isInfinite(var15) || Double.isNaN(var15)) {
                  break;
               }

               var15 = direction.lengthSqr();
               if (Double.isInfinite(var15) || Double.isNaN(var15) || direction.lengthSqr() <= 1.0E-12) {
                  break;
               }

               index++;
            }

            return validGun$invalid(refuse, "muzzle " + shootPos.getMuzzleAttachments().get(index) + " differs from its attachment frame");
         } else {
            return validGun$invalid(refuse, "shoot positions, directions and muzzle attachments do not line up");
         }
      }
   }

   // $VF: synthetic method
   static boolean validGun$default(VehicleFixedGunBanks var0, VehicleWeaponSelection var1, GunData var2, boolean var3, Function1 var4, int var5, Object var6) {
      if ((var5 & 4) != 0) {
         var3 = false;
      }

      if ((var5 & 8) != 0) {
         var4 = _a0 -> VehicleFixedGunBanks.validGun$lambda$5((String)_a0);
      }

      return var0.validGun(var1, var2, var3, var4);
   }

   private static final List<ResolvedVehicleWeaponSchedule> expand$refuse(Function1<? super String, Unit> $reject, String reason) {
      if ($reject != null) {
         $reject.invoke(reason);
      }

      return null;
   }

   private static final Unit expand$lambda$4(ObjectRef $invalid, String it) {
      Intrinsics.checkNotNullParameter($invalid, "$invalid");
      Intrinsics.checkNotNullParameter(it, "it");
      $invalid.element = it;
      return Unit.INSTANCE;
   }

   private static final Unit validGun$lambda$5(String it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return Unit.INSTANCE;
   }

   private static final boolean validGun$invalid(Function1<? super String, Unit> $refuse, String reason) {
      $refuse.invoke(reason);
      return false;
   }

   static {
      String[] var0 = new String[]{"superbwarfare:projectile", "superbwarfare:small_cannon_shell"};
      projectileTypes = SetsKt.setOf(var0);
      var0 = new String[]{"superbwarfare:small_rocket", "superbwarfare:medium_rocket", "berts_vehicle_pack:s8ko_rocket"};
      podRocketProjectileTypes = SetsKt.setOf(var0);
   }
}
