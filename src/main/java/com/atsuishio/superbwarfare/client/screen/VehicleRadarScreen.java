package com.atsuishio.superbwarfare.client.screen;

import com.atsuishio.superbwarfare.client.overlay.VehicleRadarHudOverlay;
import com.atsuishio.superbwarfare.client.radar.ClientVehicleRadar;
import com.atsuishio.superbwarfare.client.vehicle.VehicleTerminalKeys;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Interactive native 2D Vehicle Radar Terminal opened with the vehicle_terminal bind (default H).
 */
@OnlyIn(Dist.CLIENT)
public final class VehicleRadarScreen extends Screen {
    private final VehicleEntity vehicle;

    public VehicleRadarScreen(VehicleEntity vehicle) {
        super(Component.literal("Radar Terminal"));
        this.vehicle = vehicle;
    }

    @Override
    protected void init() {
        int panelW = 396;
        int panelH = 228;
        int left = (this.width - panelW) / 2;
        int top = (this.height - panelH) / 2;

        this.addRenderableWidget(Button.builder(
                Component.literal("RANGE: " + ClientVehicleRadar.formatScale(ClientVehicleRadar.getActiveScale(this.vehicle))),
                btn -> {
                    ClientVehicleRadar.cycleRange();
                    btn.setMessage(Component.literal("RANGE: " + ClientVehicleRadar.formatScale(ClientVehicleRadar.getActiveScale(this.vehicle))));
                })
            .bounds(left + 218, top + panelH - 28, 86, 20)
            .build());

        this.addRenderableWidget(Button.builder(
                Component.literal("MODE: " + ClientVehicleRadar.getModeLabel()),
                btn -> {
                    ClientVehicleRadar.toggleMode();
                    btn.setMessage(Component.literal("MODE: " + ClientVehicleRadar.getModeLabel()));
                })
            .bounds(left + 308, top + panelH - 28, 80, 20)
            .build());

        this.addRenderableWidget(Button.builder(
                Component.literal("X"),
                btn -> this.onClose())
            .bounds(left + panelW - 22, top + 4, 18, 16)
            .build());
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (VehicleTerminalKeys.OPEN.matches(keyCode, scanCode)) {
            this.onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g);
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.player.getVehicle() != this.vehicle || this.vehicle.isWreck()) {
            this.onClose();
            return;
        }

        int panelW = 396;
        int panelH = 228;
        int left = (this.width - panelW) / 2;
        int top = (this.height - panelH) / 2;

        g.fill(left, top, left + panelW, top + panelH, 0xEE07120F);
        VehicleRadarHudOverlay.drawBorder(g, left, top, panelW, panelH, 0xFF22C55E);

        String title = "RADAR TERMINAL — " + this.vehicle.getName().getString()
            + " | " + ClientVehicleRadar.formatScale(ClientVehicleRadar.getActiveScale(this.vehicle))
            + " " + ClientVehicleRadar.getModeLabel();
        g.drawString(this.font, title, left + 10, top + 8, 0xFF4ADE80, true);
        g.fill(left + 1, top + 22, left + panelW - 1, top + 23, 0x8822C55E);

        // Large PPI Scope
        int scopeR = 88;
        int cx = left + 110;
        int cy = top + 122;
        g.fill(cx - scopeR - 4, cy - scopeR - 4, cx + scopeR + 4, cy + scopeR + 4, 0xAA040A08);
        VehicleRadarHudOverlay.drawCircle(g, cx, cy, scopeR, 0xAA22C55E);
        VehicleRadarHudOverlay.drawCircle(g, cx, cy, (scopeR * 2) / 3, 0x5522C55E);
        VehicleRadarHudOverlay.drawCircle(g, cx, cy, scopeR / 3, 0x4422C55E);
        g.fill(cx - scopeR, cy, cx + scopeR + 1, cy + 1, 0x5522C55E);
        g.fill(cx, cy - scopeR, cx + 1, cy + scopeR + 1, 0x5522C55E);

        double sweepRad = Math.toRadians(ClientVehicleRadar.sweepAngleDeg() - 90.0);
        VehicleRadarHudOverlay.drawLine(g, cx, cy,
            cx + (int) Math.round(Math.cos(sweepRad) * scopeR),
            cy + (int) Math.round(Math.sin(sweepRad) * scopeR),
            0xDD4ADE80);
        g.fill(cx - 2, cy - 2, cx + 2, cy + 2, 0xFFFFFFFF);

        double scale = ClientVehicleRadar.getActiveScale(this.vehicle);
        List<ClientVehicleRadar.Contact> contacts = ClientVehicleRadar.scan(this.vehicle, partialTick);
        for (ClientVehicleRadar.Contact c : contacts) {
            double norm = Math.min(1.0, c.distance / scale);
            double rad = Math.toRadians(c.relAzDeg - 90.0);
            int bx = cx + (int) Math.round(Math.cos(rad) * norm * scopeR);
            int by = cy + (int) Math.round(Math.sin(rad) * norm * scopeR);
            int col = switch (c.kind) {
                case "AIR" -> 0xFF38BDF8;
                case "HELI" -> 0xFFFACC15;
                case "SAM" -> 0xFFFB7185;
                default -> 0xFF4ADE80;
            };
            g.fill(bx - 2, by - 2, bx + 2, by + 2, col);
        }

        // Contact list
        int tx = left + 216;
        int ty = top + 30;
        g.drawString(this.font, "CONTACTS (" + contacts.size() + ")", tx, ty, 0xFF86EFAC, false);
        ty += 12;
        g.drawString(this.font, "TYPE  BRG   DIST   ALT", tx, ty, 0xFF94A3B8, false);
        ty += 11;
        int shown = Math.min(11, contacts.size());
        for (int i = 0; i < shown; i++) {
            ClientVehicleRadar.Contact c = contacts.get(i);
            int col = switch (c.kind) {
                case "AIR" -> 0xFF38BDF8;
                case "HELI" -> 0xFFFACC15;
                case "SAM" -> 0xFFFB7185;
                default -> 0xFF4ADE80;
            };
            String row = String.format(java.util.Locale.ROOT, "%-4s %03d° %5dm %+4dm",
                c.kind,
                (int) Math.round(c.bearingDeg) % 360,
                (int) Math.round(c.distance),
                (int) Math.round(c.altDiff));
            g.drawString(this.font, row, tx, ty + i * 11, col, false);
        }
        if (contacts.isEmpty()) {
            g.drawString(this.font, "NO TARGETS IN RANGE", tx, ty + 6, 0xFF64748B, false);
        }

        super.render(g, mouseX, mouseY, partialTick);
    }
}
