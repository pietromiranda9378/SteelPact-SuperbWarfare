package com.atsuishio.superbwarfare.entity.vehicle.base;

import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import org.jetbrains.annotations.NotNull;

public enum AimPresentationAdmissionReason {
   ADMIT_EXACT("presentation.aim.admit_exact"),
   ADMIT_HELD("presentation.aim.admit_held"),
   ADMIT_BLEND("presentation.aim.admit_blend"),
   ADMIT_REBOUND("presentation.aim.admit_rebound"),
   REJECT_APPLICABILITY("presentation.aim.reject_applicability"),
   REJECT_WEAPON("presentation.aim.reject_weapon"),
   REJECT_AIM("presentation.aim.reject_aim"),
   REJECT_MODE("presentation.aim.reject_mode"),
   REJECT_CHASSIS("presentation.aim.reject_chassis"),
   REJECT_PARENT("presentation.aim.reject_parent"),
   REJECT_PARENT_TIME("presentation.aim.reject_parent_time"),
   REJECT_ATTACHMENTS("presentation.aim.reject_attachments"),
   REJECT_DIRECTION("presentation.aim.reject_direction"),
   REJECT_MUZZLE("presentation.aim.reject_muzzle");

   @NotNull
   private final String metricName;
   // $VF: synthetic field
   private static final EnumEntries $ENTRIES = EnumEntriesKt.enumEntries(values());

   private AimPresentationAdmissionReason(String metricName) {
      this.metricName = metricName;
   }

   @NotNull
   public final String getMetricName() {
      return this.metricName;
   }

   @NotNull
   public static EnumEntries<AimPresentationAdmissionReason> getEntries() {
      return $ENTRIES;
   }

   // $VF: synthetic method
   private static final AimPresentationAdmissionReason[] $values() {
      return new AimPresentationAdmissionReason[]{
         ADMIT_EXACT,
         ADMIT_HELD,
         ADMIT_BLEND,
         ADMIT_REBOUND,
         REJECT_APPLICABILITY,
         REJECT_WEAPON,
         REJECT_AIM,
         REJECT_MODE,
         REJECT_CHASSIS,
         REJECT_PARENT,
         REJECT_PARENT_TIME,
         REJECT_ATTACHMENTS,
         REJECT_DIRECTION,
         REJECT_MUZZLE
      };
   }
}
