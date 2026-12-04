package com.atsuishio.superbwarfare.client.weapon

import com.atsuishio.superbwarfare.api.projectile.ProjectileCombatDescriptor
import com.atsuishio.superbwarfare.api.projectile.ProjectileHullDamageClass
import com.atsuishio.superbwarfare.api.projectile.ProjectileProfiles
import com.atsuishio.superbwarfare.api.projectile.ResolvedProjectileProfile
import com.atsuishio.superbwarfare.data.gun.AmmoConsumer
import com.atsuishio.superbwarfare.data.gun.GunData
import com.atsuishio.superbwarfare.data.gun.GunProp
import com.atsuishio.superbwarfare.data.gun.NominalBallisticsDescriptor
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.MutableComponent
import net.minecraft.resources.ResourceLocation

public data class VehicleSelectedRoundSnapshot(ammoIndex: Int, roundId: ResourceLocation?, type: ProjectileHullDamageClass?, designation: Component?) {
   public final val ammoIndex: Int
   public final val roundId: ResourceLocation?
   public final val type: ProjectileHullDamageClass?
   public final val designation: Component?

   init {
      this.ammoIndex = ammoIndex
      this.roundId = roundId
      this.type = type
      this.designation = designation
   }

   public operator fun component1(): Int {
      return this.ammoIndex
   }

   public operator fun component2(): ResourceLocation? {
      return this.roundId
   }

   public operator fun component3(): ProjectileHullDamageClass? {
      return this.type
   }

   public operator fun component4(): Component? {
      return this.designation
   }

   public fun copy(
      ammoIndex: Int = this.ammoIndex,
      roundId: ResourceLocation? = this.roundId,
      type: ProjectileHullDamageClass? = this.type,
      designation: Component? = this.designation
   ): VehicleSelectedRoundSnapshot {
      return VehicleSelectedRoundSnapshot(ammoIndex, roundId, type, designation)
   }

   public override fun toString(): String {
      return "VehicleSelectedRoundSnapshot(ammoIndex=${this.ammoIndex}, roundId=${this.roundId}, type=${this.type}, designation=${this.designation})"
   }

   public override fun hashCode(): Int {
      return (
               (Integer.hashCode(this.ammoIndex) * 31 + (if (this.roundId == null) 0 else this.roundId.hashCode())) * 31
                  + (if (this.type == null) 0 else this.type.hashCode())
            )
            * 31
         + (if (this.designation == null) 0 else this.designation.hashCode())
   }

   public override operator fun equals(other: Any?): Boolean {
      if (this === other) {
         return true
      } else if (other !is VehicleSelectedRoundSnapshot) {
         return false
      } else {
         val var2: VehicleSelectedRoundSnapshot = other as VehicleSelectedRoundSnapshot
         if (this.ammoIndex != (other as VehicleSelectedRoundSnapshot).ammoIndex) {
            return false
         } else if (!(this.roundId == var2.roundId)) {
            return false
         } else if (this.type != var2.type) {
            return false
         } else {
            return this.designation == var2.designation
         }
      }
   }

      public companion object {
      public fun capture(data: GunData): VehicleSelectedRoundSnapshot? {
         val consumers: java.util.List = data.get(GunProp.AMMO_CONSUMER)
         val index: Int = data.selectedAmmoType.get()
         val var10000: AmmoConsumer = CollectionsKt.getOrNull(consumers, index) as AmmoConsumer
         if (var10000 == null) {
            return null
         } else {
            var name: java.lang.String
            run label35@{
               name = VehicleSelectedRoundMetadata.INSTANCE.designationKey(var10000.getOverride(), data.getDefault().getName())
               val combat: NominalBallisticsDescriptor = data.get(GunProp.NOMINAL_BALLISTICS)
               if (combat != null) {
                  val var8: java.lang.String = combat.getProjectileProfile()
                  if (var8 != null) {
                     var22 = ResourceLocation.tryParse(var8)
                     return@label35
                  }
               }

               var22 = null
            }

            val var23: ResolvedProjectileProfile = ProjectileProfiles.resolve(var22)
            val var20: ProjectileCombatDescriptor = if (var23 != null) var23.getCombat() else null
            var var24: Int = index
            val var10001: ResourceLocation = if (var20 != null) var20.getRoundId() else null
            val var10002: ProjectileHullDamageClass = if (var20 != null) var20.getHullDamageClass() else null
            val var10003: MutableComponent
            if (name != null) {
               val var15: MutableComponent = Component.translatable(name, new Object[]{""})
               var24 = index
               var10003 = var15
            } else {
               var10003 = null
            }

            return VehicleSelectedRoundSnapshot(var24, var10001, var10002, var10003 as Component)
         }
      }
   }
}
