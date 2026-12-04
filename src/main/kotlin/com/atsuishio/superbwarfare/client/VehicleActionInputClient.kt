package com.atsuishio.superbwarfare.client

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.network.message.send.VehicleActionInputMessage
import com.atsuishio.superbwarfare.tools.MinecraftUtil
import java.util.LinkedHashMap
import java.util.UUID
import java.util.Map.Entry
import kotlin.jvm.functions.Function1
import net.minecraft.resources.ResourceLocation
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public object VehicleActionInputClient {
   private final val contexts: LinkedHashMap<ResourceLocation, com.atsuishio.superbwarfare.client.VehicleActionInputClient.ContextState> = LinkedHashMap()
   private final var sequence: Int

   @JvmOverloads
   @JvmStatic
   public fun sync(vehicle: VehicleEntity, actionId: ResourceLocation, held: Boolean, contextKey: String = "") {
      val levelIdentity: Int = System.identityHashCode(vehicle.level())
      val nextContext: java.util.Map = contexts
      val state: LinkedHashMap = LinkedHashMap()

      for (Entry entry$iv : $this$filterValues$iv.entrySet()) {
         val `value$iv`: VehicleActionInputClient.ContextState = `$i$f$getOrPut`.getValue() as VehicleActionInputClient.ContextState
         if (`value$iv`.getContext().getLevelIdentity() != levelIdentity
            || !(`value$iv`.getContext().getDimension() == vehicle.level().dimension().location().toString())
            || `value$iv`.getContext().getVehicleId() != vehicle.getId()
            || !(`value$iv`.getContext().getVehicleUuid() == vehicle.getUUID())) {
            state.put(`$i$f$getOrPut`.getKey(), `$i$f$getOrPut`.getValue())
         }
      }

      val var13: java.lang.Iterable = CollectionsKt.toList(state.keySet())
      val var15: Function1 = (Function1<ResourceLocation, Unit>(INSTANCE) {
         {
            super(1, receiver, VehicleActionInputClient::class.java, "clear", "clear(Lnet/minecraft/resources/ResourceLocation;)V", 0)
         }

         public final void invoke(ResourceLocation p0) {
            VehicleActionInputClient.clear(p0)
         }
      }) as Function1

      for (Object element$iv : var13) {
         var15.invoke(var21)
      }

      val var10003: String = vehicle.level().dimension().location().toString()
      val var10004: Int = vehicle.getId()
      val var10005: UUID = vehicle.getUUID()
      val var14: VehicleActionInputClient.Context = VehicleActionInputClient.Context(levelIdentity, var10003, var10004, var10005, actionId, contextKey)
      val var16: VehicleActionInputClient.ContextState = contexts.get(actionId)
      if (var16 != null && !(var16.getContext() == var14)) {
         contexts.remove(actionId)
         if (var16.getLastHeld()) {
            INSTANCE.send(var16.getContext(), false)
         }
      }

      val var20: java.util.Map = contexts
      val var23: Any = contexts.get(actionId)
      val var10000: Any
      if (var23 == null) {
         val var25: Any = VehicleActionInputClient.ContextState(var14, false)
         var20.put(actionId, var25)
         var10000 = var25
      } else {
         var10000 = var23
      }

      val var18: VehicleActionInputClient.ContextState = var10000 as VehicleActionInputClient.ContextState
      if ((var10000 as VehicleActionInputClient.ContextState).getLastHeld() != held) {
         INSTANCE.send(var18.getContext(), held)
         var18.setLastHeld(held)
      }
   }

   @JvmStatic
   public fun clear() {
      val var10000: java.util.Set = contexts.keySet()
      val `$this$forEach$iv`: java.lang.Iterable = CollectionsKt.toList(var10000)
      val `action$iv`: Function1 = (Function1<ResourceLocation, Unit>(INSTANCE) {
         {
            super(1, receiver, VehicleActionInputClient::class.java, "clear", "clear(Lnet/minecraft/resources/ResourceLocation;)V", 0)
         }

         public final void invoke(ResourceLocation p0) {
            VehicleActionInputClient.clear(p0)
         }
      }) as Function1

      for (Object element$iv : $this$forEach$iv) {
         `action$iv`.invoke(`element$iv`)
      }
   }

   @JvmStatic
   public fun clear(actionId: ResourceLocation) {
      val var10000: VehicleActionInputClient.ContextState = contexts.remove(actionId)
      if (var10000 != null) {
         if (var10000.getLastHeld()) {
            INSTANCE.send(var10000.getContext(), false)
         }
      }
   }

   private fun send(context: com.atsuishio.superbwarfare.client.VehicleActionInputClient.Context, held: Boolean) {
      sequence++
      val var10002: Int = context.getVehicleId()
      val var10003: String = context.getActionId().toString()
      MinecraftUtil.sendPacketToServer(VehicleActionInputMessage(var10002, var10003, sequence, held))
   }

   @JvmOverloads
   @JvmStatic
   fun sync(vehicle: VehicleEntity, actionId: ResourceLocation, held: Boolean) {
      sync$default(vehicle, actionId, held, null, 8, null)
   }

   private data class Context(val levelIdentity: Int, val dimension: String, val vehicleId: Int, val vehicleUuid: UUID, val actionId: ResourceLocation, val contextKey: String) {
      public final val levelIdentity: Int
      public final val dimension: String
      public final val vehicleId: Int
      public final val vehicleUuid: UUID
      public final val actionId: ResourceLocation
      public final val contextKey: String

      init {
         this.levelIdentity = levelIdentity
         this.dimension = dimension
         this.vehicleId = vehicleId
         this.vehicleUuid = vehicleUuid
         this.actionId = actionId
         this.contextKey = contextKey
      }

      public operator fun component1(): Int {
         return this.levelIdentity
      }

      public operator fun component2(): String {
         return this.dimension
      }

      public operator fun component3(): Int {
         return this.vehicleId
      }

      public operator fun component4(): UUID {
         return this.vehicleUuid
      }

      public operator fun component5(): ResourceLocation {
         return this.actionId
      }

      public operator fun component6(): String {
         return this.contextKey
      }

      public fun copy(
         levelIdentity: Int = this.levelIdentity,
         dimension: String = this.dimension,
         vehicleId: Int = this.vehicleId,
         vehicleUuid: UUID = this.vehicleUuid,
         actionId: ResourceLocation = this.actionId,
         contextKey: String = this.contextKey
      ): com.atsuishio.superbwarfare.client.VehicleActionInputClient.Context {
         return VehicleActionInputClient.Context(levelIdentity, dimension, vehicleId, vehicleUuid, actionId, contextKey)
      }

      public override fun toString(): String {
         return "Context(levelIdentity=${this.levelIdentity}, dimension=${this.dimension}, vehicleId=${this.vehicleId}, vehicleUuid=${this.vehicleUuid}, actionId=${this.actionId}, contextKey=${this.contextKey})"
      }

      public override fun hashCode(): Int {
         return (
                  (
                           ((Integer.hashCode(this.levelIdentity) * 31 + this.dimension.hashCode()) * 31 + Integer.hashCode(this.vehicleId)) * 31
                              + this.vehicleUuid.hashCode()
                        )
                        * 31
                     + this.actionId.hashCode()
               )
               * 31
            + this.contextKey.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleActionInputClient.Context) {
            return false
         } else {
            val var2: VehicleActionInputClient.Context = other as VehicleActionInputClient.Context
            if (this.levelIdentity != (other as VehicleActionInputClient.Context).levelIdentity) {
               return false
            } else if (!(this.dimension == var2.dimension)) {
               return false
            } else if (this.vehicleId != var2.vehicleId) {
               return false
            } else if (!(this.vehicleUuid == var2.vehicleUuid)) {
               return false
            } else if (!(this.actionId == var2.actionId)) {
               return false
            } else {
               return this.contextKey == var2.contextKey
            }
         }
      }
   }

   private data class ContextState(val context: com.atsuishio.superbwarfare.client.VehicleActionInputClient.Context, val lastHeld: Boolean) {
      public final val context: com.atsuishio.superbwarfare.client.VehicleActionInputClient.Context

      public final var lastHeld: Boolean
         internal set

      init {
         this.context = context
         this.lastHeld = lastHeld
      }

      public operator fun component1(): com.atsuishio.superbwarfare.client.VehicleActionInputClient.Context {
         return this.context
      }

      public operator fun component2(): Boolean {
         return this.lastHeld
      }

      public fun copy(context: com.atsuishio.superbwarfare.client.VehicleActionInputClient.Context = this.context, lastHeld: Boolean = this.lastHeld): com.atsuishio.superbwarfare.client.VehicleActionInputClient.ContextState {
         return VehicleActionInputClient.ContextState(context, lastHeld)
      }

      public override fun toString(): String {
         return "ContextState(context=${this.context}, lastHeld=${this.lastHeld})"
      }

      public override fun hashCode(): Int {
         return this.context.hashCode() * 31 + Boolean.hashCode(this.lastHeld)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleActionInputClient.ContextState) {
            return false
         } else {
            val var2: VehicleActionInputClient.ContextState = other as VehicleActionInputClient.ContextState
            if (!(this.context == (other as VehicleActionInputClient.ContextState).context)) {
               return false
            } else {
               return this.lastHeld == var2.lastHeld
            }
         }
      }
   }
}
