package com.atsuishio.superbwarfare.client.vehicle

import com.atsuishio.superbwarfare.Mod
import com.mojang.blaze3d.platform.InputConstants
import com.mojang.blaze3d.platform.InputConstants.Key
import com.mojang.blaze3d.platform.InputConstants.Type
import java.lang.reflect.Method
import net.minecraft.client.Minecraft
import net.minecraft.client.player.LocalPlayer
import net.minecraft.world.entity.player.Player
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.InputEvent.MouseButton.Pre
import net.minecraftforge.eventbus.api.EventPriority
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object VehicleTerminalInput {
   private final var warned: Boolean

   private final val api: com.atsuishio.superbwarfare.client.vehicle.VehicleTerminalInput.Api? by LazyKt.lazy(VehicleTerminalInput::api_delegate$lambda$0)
      private final get() {
         return api$delegate.getValue() as VehicleTerminalInput.Api
      }


   private fun warn(failure: Throwable) {
      if (!warned) {
         warned = true
         Mod.LOGGER.warn("FFA vehicle terminal integration unavailable", failure)
      }
   }

   public fun controlsActive(): Boolean {
      val mc: Minecraft = Minecraft.getInstance()
      if (mc.player == null) {
         return false
      } else {
         val player: LocalPlayer = mc.player
         if (mc.screen == null && mc.isWindowActive() && player.isAlive() && !player.isSpectator() && player.isPassenger()) {
            val var10000: VehicleTerminalInput.Api = this.getApi()
            if (var10000 == null) {
               return false
            } else {
               val bridge: VehicleTerminalInput.Api = var10000

               var var4: Boolean
               try {
                  var4 = bridge.getCanOpen().invoke(null, player) == true
               } catch (var6: ReflectiveOperationException) {
                  this.warn(var6)
                  var4 = false
               } catch (var7: LinkageError) {
                  this.warn(var7)
                  var4 = false
               }

               return var4
            }
         } else {
            return false
         }
      }
   }

   private fun press(input: Key, action: Int): Boolean {
      if (action == 1 && VehicleTerminalKeys.OPEN.isActiveAndMatches(input)) {
         var var3: Boolean
         try {
            val var10000: VehicleTerminalInput.Api = this.getApi()
            if (var10000 != null) {
               val var7: Method = var10000.getRequestOpen()
               if (var7 != null) {
                  var7.invoke(null)
               }
            }

            var3 = true
         } catch (var5: ReflectiveOperationException) {
            this.warn(var5)
            var3 = false
         } catch (var6: LinkageError) {
            this.warn(var6)
            var3 = false
         }

         return var3
      } else {
         return false
      }
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public fun key(event: net.minecraftforge.client.event.InputEvent.Key) {
      val var10001: Key = InputConstants.getKey(event.getKey(), event.getScanCode())
      this.press(var10001, event.getAction())
   }

   @SubscribeEvent(priority = EventPriority.LOWEST)
   public fun mouse(event: Pre) {
      val var10001: Key = Type.MOUSE.getOrCreate(event.getButton())
      if (this.press(var10001, event.getAction())) {
         event.setCanceled(true)
      }
   }

   @JvmStatic
   fun `api_delegate$lambda$0`(): VehicleTerminalInput.Api {
      var type: VehicleTerminalInput.Api
      try {
         val var6: Class = Class.forName("dev.ballistics.client.VehicleTerminalClient")
         val var10002: Method = var6.getMethod("canOpen", Player.class)
         val var10003: Method = var6.getMethod("requestOpen")
         type = VehicleTerminalInput.Api(var10002, var10003)
      } catch (var3: ClassNotFoundException) {
         type = null
      } catch (var4: ReflectiveOperationException) {
         INSTANCE.warn(var4)
         type = null
      } catch (var5: LinkageError) {
         INSTANCE.warn(var5)
         type = null
      }

      return type
   }

   private data class Api(val canOpen: Method, val requestOpen: Method) {
      public final val canOpen: Method
      public final val requestOpen: Method

      init {
         this.canOpen = canOpen
         this.requestOpen = requestOpen
      }

      public operator fun component1(): Method {
         return this.canOpen
      }

      public operator fun component2(): Method {
         return this.requestOpen
      }

      public fun copy(canOpen: Method = this.canOpen, requestOpen: Method = this.requestOpen): com.atsuishio.superbwarfare.client.vehicle.VehicleTerminalInput.Api {
         return VehicleTerminalInput.Api(canOpen, requestOpen)
      }

      public override fun toString(): String {
         return "Api(canOpen=${this.canOpen}, requestOpen=${this.requestOpen})"
      }

      public override fun hashCode(): Int {
         return this.canOpen.hashCode() * 31 + this.requestOpen.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is VehicleTerminalInput.Api) {
            return false
         } else {
            val var2: VehicleTerminalInput.Api = other as VehicleTerminalInput.Api
            if (!(this.canOpen == (other as VehicleTerminalInput.Api).canOpen)) {
               return false
            } else {
               return this.requestOpen == var2.requestOpen
            }
         }
      }
   }
}
