package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.client.radar.ClientVehicleRadar;
import com.atsuishio.superbwarfare.client.vehicle.VehicleTerminalKeys;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModKeyMappings;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

/**
 * Compact 2D corner PPI radar HUD for radar-equipped aircraft, helicopters, SAMs, and SPAAs.
 */
@OnlyIn(Dist.CLIENT)
public final class VehicleRadarHudOverlay implements IGuiOverlay {
    public static final VehicleRadarHudOverlay INSTANCE = new VehicleRadarHudOverlay();
    public static final String ID = "vehicle_radar_hud";

    private static final int SIZE = 80;

    private VehicleRadarHudOverlay() {
    }

    public String getID() {
        return ID;
    }

    @Override
    public void render(ForgeGui gui, GuiGraphics g, float partialTick, int screenWidth, int screenHeight) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen != null) {
            return;
        }
        LocalPlayer player = mc.player;
        if (player == null || !(player.getVehicle() instanceof VehicleEntity vehicle) || vehicle.isWreck()) {
            return;
        }
        if (!ClientVehicleRadar.hasRadar(vehicle)) {
            return;
        }
        double scale = ClientVehicleRadar.getActiveScale(vehicle);
        List<ClientVehicleRadar.Contact> contacts = ClientVehicleRadar.scan(vehicle, partialTick);

        // Anchor cleanly in middle-right so bottom-left vehicle hull/stats/health HUD,
        // top-right minimap/weapon info, and bottom-right ammo/weapon slots never overlap.
        int x = Math.max(8, screenWidth - SIZE - 10);
        int y = Math.max(18, Math.min(screenHeight - 120 - SIZE, (screenHeight - SIZE) / 2));
        int cx = x + SIZE / 2;
        int cy = y + SIZE / 2;
        int radius = SIZE / 2 - 4;

        // Scope backing & border
        g.fill(x - 2, y - 12, x + SIZE + 2, y + SIZE + 11, 0xB8081410);
        drawBorder(g, x - 2, y - 12, SIZE + 4, SIZE + 23, 0xCC22C55E);

        // Header
        Font font = mc.font;
        String hdr = "RDR " + ClientVehicleRadar.formatScale(scale) + " " + ClientVehicleRadar.getModeLabel();
        drawScaledCentered(g, font, hdr, cx, y - 9, 0xFF4ADE80, SIZE);

        // Crosshairs & rings
        g.fill(cx - radius, cy, cx + radius + 1, cy + 1, 0x5522C55E);
        g.fill(cx, cy - radius, cx + 1, cy + radius + 1, 0x5522C55E);
        drawCircle(g, cx, cy, radius, 0x9922C55E);
        drawCircle(g, cx, cy, radius / 2, 0x5522C55E);

        // Sweep line
        double sweepRad = Math.toRadians(ClientVehicleRadar.sweepAngleDeg() - 90.0);
        drawLine(g, cx, cy, cx + (int) Math.round(Math.cos(sweepRad) * radius), cy + (int) Math.round(Math.sin(sweepRad) * radius), 0xCC4ADE80);

        // Self marker
        g.fill(cx - 1, cy - 1, cx + 2, cy + 2, 0xFFFFFFFF);

        // Contacts (nose up)
        for (ClientVehicleRadar.Contact c : contacts) {
            double norm = Math.min(1.0, c.distance / scale);
            double rad = Math.toRadians(c.relAzDeg - 90.0);
            int bx = cx + (int) Math.round(Math.cos(rad) * norm * radius);
            int by = cy + (int) Math.round(Math.sin(rad) * norm * radius);
            int color = switch (c.kind) {
                case "AIR" -> 0xFF38BDF8;
                case "HELI" -> 0xFFFACC15;
                case "SAM" -> 0xFFFB7185;
                default -> 0xFF4ADE80;
            };
            g.fill(bx - 1, by - 1, bx + 2, by + 2, color);
        }

        // Footer key hints
        String hKey = VehicleTerminalKeys.OPEN.getKey().getDisplayName().getString().toUpperCase(java.util.Locale.ROOT);
        String rKey = ModKeyMappings.RADAR_CYCLE_RANGE.getKey().getDisplayName().getString().toUpperCase(java.util.Locale.ROOT);
        String footer = "[" + hKey + "] TERM [" + rKey + "] RNG";
        drawScaledCentered(g, font, footer, cx, y + SIZE + 2, 0xCCBBF7D0, SIZE);
    }

    private static void drawScaledCentered(GuiGraphics g, Font font, String text, int cx, int y, int col, int maxWidth) {
        int tw = font.width(text);
        float scale = tw > maxWidth ? Math.max(0.6F, (float) maxWidth / (float) tw) : 1.0F;
        g.pose().pushPose();
        g.pose().translate(cx, y, 0.0F);
        g.pose().scale(scale, scale, 1.0F);
        g.drawString(font, text, -tw / 2, 0, col, false);
        g.pose().popPose();
    }

    public static void drawBorder(GuiGraphics g, int x, int y, int w, int h, int col) {
        g.fill(x, y, x + w, y + 1, col);
        g.fill(x, y + h - 1, x + w, y + h, col);
        g.fill(x, y, x + 1, y + h, col);
        g.fill(x + w - 1, y, x + w, y + h, col);
    }

    public static void drawCircle(GuiGraphics g, int cx, int cy, int r, int col) {
        int steps = Math.max(24, r * 2);
        for (int i = 0; i < steps; i++) {
            double a = (Math.PI * 2.0 * i) / steps;
            int px = cx + (int) Math.round(Math.cos(a) * r);
            int py = cy + (int) Math.round(Math.sin(a) * r);
            g.fill(px, py, px + 1, py + 1, col);
        }
    }

    public static void drawLine(GuiGraphics g, int x0, int y0, int x1, int y1, int col) {
        int dx = x1 - x0;
        int dy = y1 - y0;
        int steps = Math.max(Math.abs(dx), Math.abs(dy));
        if (steps == 0) {
            g.fill(x0, y0, x0 + 1, y0 + 1, col);
            return;
        }
        for (int i = 0; i <= steps; i++) {
            int px = x0 + (dx * i) / steps;
            int py = y0 + (dy * i) / steps;
            g.fill(px, py, px + 1, py + 1, col);
        }
    }
}
