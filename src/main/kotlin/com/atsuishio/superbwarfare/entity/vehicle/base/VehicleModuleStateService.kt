package com.atsuishio.superbwarfare.entity.vehicle.base

import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleAdapter
import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleDefinition
import com.atsuishio.superbwarfare.api.vehicle.module.VehicleModuleState
import java.util.ArrayList
import java.util.LinkedHashMap
import java.util.Map.Entry
import net.minecraft.nbt.CompoundTag
import net.minecraft.nbt.Tag
import net.minecraft.resources.ResourceLocation

internal class VehicleModuleStateService(access: VehicleModuleStateAccess) {
   private final val access: VehicleModuleStateAccess
   private final val states: LinkedHashMap<ResourceLocation, com.atsuishio.superbwarfare.entity.vehicle.base.VehicleModuleStateService.StoredState>
   private final var snapshotCache: String?

   init {
      this.access = access
      this.states = new LinkedHashMap<>()
   }

   public fun getDefinition(id: ResourceLocation): VehicleModuleDefinition? {
      val var10000: VehicleModuleDefinition = this.access.providedDefinition(id)
      if (var10000 != null) {
         return var10000
      } else {
         val adapter: VehicleModuleAdapter = LEGACY_MODULES.get(id)
         if (adapter != null) {
            return VehicleModuleDefinition(id, this.maximum(this.access.legacyMaximum(adapter)), adapter)
         } else {
            val var7: VehicleModuleStateService.StoredState = this.states.get(id)
            return if (var7 != null) VehicleModuleDefinition(id, this.maximum(var7.getMaxHealth()), null, 4, null) else null
         }
      }
   }

   public fun getState(id: ResourceLocation): VehicleModuleState? {
      this.ensureClientSnapshot()
      val var10000: VehicleModuleDefinition = this.access.definition(id)
      if (var10000 == null) {
         return null
      } else if (var10000.getAdapter() != VehicleModuleAdapter.GENERIC) {
         return this.legacyState(var10000)
      } else {
         val stored: VehicleModuleStateService.StoredState = this.states.get(id)
         val var5: VehicleModuleState
         if (stored == null) {
            val maxHealth: Float = var10000.getMaxHealth()
            var5 = VehicleModuleState(id, maxHealth, maxHealth, false)
         } else {
            var5 = VehicleModuleState(
               id,
               stored.getMaxHealth(),
               RangesKt.coerceIn(stored.getHealth(), 0.0F, stored.getMaxHealth()),
               stored.getDestroyed() || stored.getHealth() <= 0.0F
            )
         }

         return var5
      }
   }

   public fun getStates(): List<VehicleModuleState> {
      this.ensureClientSnapshot()
      val result: ArrayList = ArrayList(this.states.size() + LEGACY_MODULES.size())
      var var10000: java.util.Set = LEGACY_MODULES.keySet()
      var `$this$mapNotNullTo$iv`: java.lang.Iterable = var10000
      var var3: VehicleModuleStateAccess = this.access

      for (Object element$iv$iv : $this$mapNotNullTo$iv) {
         val var26: VehicleModuleState = var3.state(`element$iv$iv` as ResourceLocation)
         if (var26 != null) {
            result.add(var26)
         }
      }

      var10000 = this.states.keySet()
      `$this$mapNotNullTo$iv` = var10000
      var3 = this.access

      for (Object element$iv$ivx : $this$mapNotNullTo$iv) {
         val var28: VehicleModuleState = var3.state(`element$iv$ivx` as ResourceLocation)
         if (var28 != null) {
            result.add(var28)
         }
      }

      return CollectionsKt.toList(result)
   }

   public fun damage(id: ResourceLocation, damage: Double): VehicleModuleState? {
      val var10000: VehicleModuleState = this.access.state(id)
      if (var10000 == null) {
         return null
      } else if (!this.access.isClientSide() && !var10000.getDestroyed()) {
         val nextHealth: Float = RangesKt.coerceAtLeast.toFloat()(
            var10000.getHealth().toDouble()
               - (
                  if (!java.lang.Double.isInfinite(damage) && !java.lang.Double.isNaN(damage))
                     RangesKt.coerceAtLeast(damage, 0.0)
                     else
                     java.lang.Double.MAX_VALUE
               ),
            0.0
         )
         return this.access.setState(id, nextHealth.toDouble(), var10000.getDestroyed() || nextHealth <= 0.0F)
      } else {
         return var10000
      }
   }

   public fun setHealth(id: ResourceLocation, health: Double): VehicleModuleState? {
      val var10000: VehicleModuleState = this.access.state(id)
      if (var10000 == null) {
         return null
      } else {
         val var7: java.lang.Float = var10000.getMaxHealth()
         val it: Float = var7.floatValue()
         val var14: Boolean = !java.lang.Float.isInfinite(it) && !java.lang.Float.isNaN(it) && it >= 0.0F
         val boundedHealth: Float = this.boundedHealth(health, if ((if (var14) var7 else null) != null) if (var14) var7 else null else 1.0F)
         return this.access
            .setState(id, boundedHealth.toDouble(), !(boundedHealth >= var10000.getMaxHealth()) && (var10000.getDestroyed() || boundedHealth <= 0.0F))
      }
   }

   public fun setState(id: ResourceLocation, health: Double, destroyed: Boolean): VehicleModuleState? {
      val var10000: VehicleModuleDefinition = this.access.definition(id)
      if (var10000 == null) {
         return null
      } else {
         val var12: VehicleModuleState = this.access.state(id)
         if (var12 == null) {
            return null
         } else if (this.access.isClientSide()) {
            return var12
         } else {
            val maxHealth: Float = this.maximum(var12.getMaxHealth())
            val healthValue: Float = this.boundedHealth(health, maxHealth)
            val effectiveDestroyed: Boolean = healthValue <= 0.0F || destroyed && healthValue < maxHealth
            if (var10000.getAdapter() === VehicleModuleAdapter.GENERIC) {
               this.states.put(id, VehicleModuleStateService.StoredState(maxHealth, healthValue, effectiveDestroyed))
               this.syncGenericStates()
            } else {
               val rawMaximum: Float = this.maximum(this.access.legacyMaximum(var10000.getAdapter()))
               this.access
                  .writeLegacyState(
                     var10000.getAdapter(),
                     RangesKt.coerceIn(healthValue / this.maximum(var10000.getMaxHealth()) * rawMaximum, 0.0F, rawMaximum),
                     effectiveDestroyed
                  )
            }

            return this.access.state(id)
         }
      }
   }

   public fun invalidateClientSnapshot() {
      this.snapshotCache = null
   }

   public fun readAdditionalSaveData(compound: CompoundTag) {
      this.states.clear()
      if (compound.contains("SBWModuleStates")) {
         val savedStates: CompoundTag = compound.getCompound("SBWModuleStates")

         for (java.lang.String rawId : savedStates.getAllKeys()) {
            val var10000: ResourceLocation = ResourceLocation.tryParse(rawId)
            if (var10000 != null) {
               val tag: CompoundTag = savedStates.getCompound(rawId)
               val healthValue: java.lang.Float = tag.getFloat("MaxHealth")
               val var11: Float = healthValue.floatValue()
               val var21: java.lang.Float = if (!java.lang.Float.isInfinite(var11) && !java.lang.Float.isNaN(var11) && var11 > 0.0F) healthValue else null
               val var22: Float
               if (var21 != null) {
                  var22 = var21
               } else {
                  val var23: VehicleModuleDefinition = this.access.definition(var10000)
                  val var24: java.lang.Float = if (var23 != null) var23.getMaxHealth() else null
                  var22 = var24 ?: 1.0F
               }

               var maxHealth: Float
               var storedHealth: Float
               label104: {
                  val current: java.lang.Float = var22
                  val itx: Float = current.floatValue()
                  val var25: java.lang.Float = if (!java.lang.Float.isInfinite(itx) && !java.lang.Float.isNaN(itx) && itx > 0.0F) current else null
                  maxHealth = var25 ?: 1.0F
                  storedHealth = this.boundedHealth(tag.getFloat("Health").toDouble(), maxHealth)
                  val var26: VehicleModuleDefinition = this.access.definition(var10000)
                  if (var26 != null) {
                     val var13: java.lang.Float = var26.getMaxHealth()
                     val itxx: Float = var13.floatValue()
                     val var27: java.lang.Float = if (!java.lang.Float.isInfinite(itxx) && !java.lang.Float.isNaN(itxx) && itxx > 0.0F) var13 else null
                     if (var27 != null) {
                        var28 = var27
                        break label104
                     }
                  }

                  var28 = maxHealth
               }

               this.states
                  .put(
                     var10000,
                     VehicleModuleStateService.StoredState(
                        var28,
                        if (var28 != maxHealth) storedHealth / maxHealth * var28 else storedHealth,
                        tag.getBoolean("Destroyed") || (if (var28 != maxHealth) storedHealth / maxHealth * var28 else storedHealth) <= 0.0F
                     )
                  )
            }
         }
      }

      this.syncGenericStates()
   }

   public fun writeAdditionalSaveData(compound: CompoundTag) {
      if (!this.states.isEmpty()) {
         val savedStates: CompoundTag = CompoundTag()

         for (Entry var4 : this.states.entrySet()) {
            val id: ResourceLocation = var4.getKey() as ResourceLocation
            val state: VehicleModuleStateService.StoredState = var4.getValue() as VehicleModuleStateService.StoredState
            if (!(state.getHealth() >= state.getMaxHealth()) || state.getDestroyed()) {
               val tag: CompoundTag = CompoundTag()
               tag.putFloat("MaxHealth", state.getMaxHealth())
               tag.putFloat("Health", state.getHealth())
               tag.putBoolean("Destroyed", state.getDestroyed())
               savedStates.put(id.toString(), tag as Tag)
            }
         }

         if (!savedStates.isEmpty()) {
            compound.put("SBWModuleStates", savedStates as Tag)
         }
      }
   }

   private fun legacyState(definition: VehicleModuleDefinition): VehicleModuleState {
      val raw: LegacyVehicleModuleState = this.access.legacyState(definition.getAdapter())
      val rawMaximum: Float = this.maximum(this.access.legacyMaximum(definition.getAdapter()))
      val logicalMaximum: Float = definition.getMaxHealth()
      val logicalHealth: Float = RangesKt.coerceIn(this.boundedHealth(raw.getHealth().toDouble(), rawMaximum) / rawMaximum * logicalMaximum, 0.0F, logicalMaximum)
      return VehicleModuleState(definition.getId(), logicalMaximum, logicalHealth, raw.getDestroyed() || logicalHealth <= 0.0F)
   }

   private fun ensureClientSnapshot() {
      if (this.access.isClientSide()) {
         val payload: java.lang.String = this.access.snapshot()
         if (!(this.snapshotCache == payload)) {
            this.states.clear()
            if (!StringsKt.isBlank(payload)) {
               for (java.lang.String encoded : StringsKt.split$default(payload, new char[]{';'}, false, 0, 6, null)) {
                  val fields: java.util.List = StringsKt.split$default(var14, new char[]{','}, false, 4, 2, null)
                  if (fields.size() == 4) {
                     val var19: ResourceLocation = ResourceLocation.tryParse(fields.get(0) as java.lang.String)
                     if (var19 != null) {
                        val var20: java.lang.Float = StringsKt.toFloatOrNull(fields.get(1) as java.lang.String)
                        if (var20 != null) {
                           val it: Float = var20.floatValue()
                           val var21: java.lang.Float = if (!java.lang.Float.isInfinite(it) && !java.lang.Float.isNaN(it) && it > 0.0F) var20 else null
                           if (var21 != null) {
                              val maxHealth: Float = var21
                              val var8: java.lang.Float = StringsKt.toFloatOrNull(fields.get(2) as java.lang.String)
                              if (var8 != null) {
                                 val itx: Float = var8.floatValue()
                                 val var16: java.lang.Float = if (!java.lang.Float.isInfinite(itx) && !java.lang.Float.isNaN(itx)) var8 else null
                                 if (var16 != null) {
                                    val healthValue: Float = RangesKt.coerceIn(var16, 0.0F, maxHealth)
                                    this.states
                                       .put(
                                          var19, VehicleModuleStateService.StoredState(maxHealth, healthValue, fields.get(3) == "1" || healthValue <= 0.0F)
                                       )
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }

            this.snapshotCache = payload
         }
      }
   }

   private fun syncGenericStates() {
      if (!this.access.isClientSide()) {
         val var10000: java.util.Set = this.states.entrySet()
         val payload: java.lang.String = CollectionsKt.joinToString$default(
            CollectionsKt.sortedWith(var10000, new VehicleModuleStateService$syncGenericStates$$inlined$sortedBy$1()),
            ";",
            null,
            null,
            0,
            null,
            VehicleModuleStateService::syncGenericStates$lambda$10,
            30,
            null
         )
         this.snapshotCache = payload
         this.access.publishSnapshot(payload)
      }
   }

   private fun maximum(value: Float): Float {
      return if (!java.lang.Float.isInfinite(value) && !java.lang.Float.isNaN(value)) RangesKt.coerceAtLeast(value, 1.0F) else 1.0F
   }

   private fun boundedHealth(value: Double, maximum: Float): Float {
      return if (!java.lang.Double.isInfinite(value) && !java.lang.Double.isNaN(value)) RangesKt.coerceIn.toFloat()(value, 0.0, maximum.toDouble()) else 0.0F
   }

   @JvmStatic
   fun `syncGenericStates$lambda$10`(var0: Entry): java.lang.CharSequence {
      var var10000: Any = var0.getKey()
      val id: ResourceLocation = var10000 as ResourceLocation
      var10000 = var0.getValue()
      return "$id,${(var10000 as VehicleModuleStateService.StoredState).getMaxHealth()},${(var10000 as VehicleModuleStateService.StoredState).getHealth()},${if ((var10000 as VehicleModuleStateService.StoredState)
            .getDestroyed())
         1
         else
         0}"
   }

   public companion object {
      public const val MODULE_STATES_TAG: String
      public const val MODULE_MAX_HEALTH_TAG: String
      public const val MODULE_HEALTH_TAG: String
      public const val MODULE_DESTROYED_TAG: String
      private final val LEGACY_MODULES: LinkedHashMap<ResourceLocation, VehicleModuleAdapter>
   }

   private data class StoredState(maxHealth: Float, health: Float, destroyed: Boolean) {
      public final val maxHealth: Float
      public final val health: Float
      public final val destroyed: Boolean

      init {
         this.maxHealth = maxHealth
         this.health = health
         this.destroyed = destroyed
      }

      public operator fun component1(): Float {
         return this.maxHealth
      }

      public operator fun component2(): Float {
         return this.health
      }

      public operator fun component3(): Boolean {
         return this.destroyed
      }

      public fun copy(maxHealth: Float = this.maxHealth, health: Float = this.health, destroyed: Boolean = this.destroyed): com.atsuishio.superbwarfare.entity.vehicle.base.VehicleModuleStateService.StoredState {
         return VehicleModuleStateService.StoredState(maxHealth, health, destroyed)
      }

      public override fun toString(): String {
         return "StoredState(maxHealth=${this.maxHealth}, health=${this.health}, destroyed=${this.destroyed})"
      }

      public override fun hashCode(): Int {
         return (java.lang.Float.hashCode(this.maxHealth) * 31 + java.lang.Float.hashCode(this.health)) * 31 + java.lang.Boolean.hashCode(this.destroyed)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleModuleStateService.StoredState) {
            return false
         } else {
            val var2: VehicleModuleStateService.StoredState = other as VehicleModuleStateService.StoredState
            if (java.lang.Float.compare(this.maxHealth, (other as VehicleModuleStateService.StoredState).maxHealth) != 0) {
               return false
            } else if (java.lang.Float.compare(this.health, var2.health) != 0) {
               return false
            } else {
               return this.destroyed == var2.destroyed
            }
         }
      }
   }
}
