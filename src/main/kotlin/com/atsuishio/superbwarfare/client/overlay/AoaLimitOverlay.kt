package com.atsuishio.superbwarfare.client.overlay

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingAoaLimiter
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingFlightStrategy
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightStrategy
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.init.ModKeyMappings
import net.minecraft.client.gui.Font
import net.minecraft.world.entity.Entity
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.api.distmarker.OnlyIn

@OnlyIn(Dist.CLIENT)
public object AoaLimitOverlay : CommonOverlay("aoa_limit") {
   private const val AMBER: Int = -19420
   private const val PANEL: Int = -1944378320
   private const val Y_FRACTION: Float = 0.64F

   public override fun RenderContext.render() {
      if (`$this$render`.getMc().screen == null && ModKeyMappings.FIXED_WING_AOA_LIMIT_OVERRIDE.isDown()) {
         val text: Entity = `$this$render`.getPlayer().getVehicle()
         val var10000: VehicleEntity = text as? VehicleEntity
         if ((text as? VehicleEntity) != null) {
            if (var10000.isFixedWingFlightVehicle() && var10000.getSeatIndex(`$this$render`.getPlayer() as Entity) == 0 && !var10000.isWreck()) {
               val font: VehicleFlightStrategy = var10000.resolveVehicleFlightStrategy()
               val var10: FixedWingFlightStrategy = font as? FixedWingFlightStrategy
               if ((font as? FixedWingFlightStrategy) != null) {
                  if (FixedWingAoaLimiter.fitted(var10.getHandling())) {
                     val var9: Font = `$this$render`.getMc().font
                     val x: Int = (`$this$render`.getW() - var9.width("AOA LIMIT OFF")) / 2
                     val y: Int = (int)(`$this$render`.getH() * 0.64F)
                     `$this$render`.getGuiGraphics().fill(x - 3, y - 3, x + var9.width("AOA LIMIT OFF") + 3, y + var9.lineHeight + 1, -1944378320)
                     `$this$render`.getGuiGraphics().drawString(var9, "AOA LIMIT OFF", x, y, -19420, false)
                  }
               }
            }
         }
      }
   }
}
