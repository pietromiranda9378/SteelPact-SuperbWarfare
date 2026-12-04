package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingAoaLimiter;
import com.atsuishio.superbwarfare.api.vehicle.flight.FixedWingFlightStrategy;
import com.atsuishio.superbwarfare.api.vehicle.flight.VehicleFlightStrategy;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModKeyMappings;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.gui.Font;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public final class AoaLimitOverlay extends CommonOverlay {
   @NotNull
   public static final AoaLimitOverlay INSTANCE = new AoaLimitOverlay();
   private static final int AMBER = -19420;
   private static final int PANEL = -1944378320;
   private static final float Y_FRACTION = 0.64F;

   private AoaLimitOverlay() {
      super("aoa_limit");
   }

   @Override
   public void render(@NotNull RenderContext $this$render) {
      Intrinsics.checkNotNullParameter($this$render, "<this>");
      if ($this$render.getMc().screen == null && ModKeyMappings.FIXED_WING_AOA_LIMIT_OVERRIDE.isDown()) {
         Entity text = $this$render.getPlayer().getVehicle();
         VehicleEntity var10000 = text instanceof VehicleEntity ? (VehicleEntity)text : null;
         if ((text instanceof VehicleEntity ? (VehicleEntity)text : null) != null) {
            VehicleEntity vehicle = var10000;
            if (vehicle.isFixedWingFlightVehicle() && vehicle.getSeatIndex((Entity)$this$render.getPlayer()) == 0 && !vehicle.isWreck()) {
               VehicleFlightStrategy font = vehicle.resolveVehicleFlightStrategy();
               FixedWingFlightStrategy var10 = font instanceof FixedWingFlightStrategy ? (FixedWingFlightStrategy)font : null;
               if ((font instanceof FixedWingFlightStrategy ? (FixedWingFlightStrategy)font : null) != null) {
                  FixedWingFlightStrategy strategy = var10;
                  if (FixedWingAoaLimiter.fitted(strategy.getHandling())) {
                     String textx = "AOA LIMIT OFF";
                     Font fontx = $this$render.getMc().font;
                     int x = ($this$render.getW() - fontx.width(textx)) / 2;
                     int y = (int)($this$render.getH() * 0.64F);
                     $this$render.getGuiGraphics().fill(x - 3, y - 3, x + fontx.width(textx) + 3, y + fontx.lineHeight + 1, -1944378320);
                     $this$render.getGuiGraphics().drawString(fontx, textx, x, y, -19420, false);
                  }
               }
            }
         }
      }
   }
}
