package com.atsuishio.superbwarfare.client.overlay;

import com.atsuishio.superbwarfare.api.aircraft.AircraftCountermeasures;
import com.atsuishio.superbwarfare.data.vehicle.subdata.AircraftCountermeasureDefinition;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModKeyMappings;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public final class IncomingMissileOverlay extends CommonOverlay {
   @NotNull
   public static final IncomingMissileOverlay INSTANCE = new IncomingMissileOverlay();
   private static final int RED = -46518;
   private static final int WHITE = -1380364;
   private static final int GREY = -8551024;
   private static final int AMBER = -12443;
   private static final int GREEN = -11731094;
   private static final int GREEN_FILL = -1339852234;
   private static final int PANEL = -1944378320;
   private static final int PAD = 3;
   private static final int GAP = 4;
   private static final float TOP_FRACTION = 0.1F;
   private static final float WARNING_FRACTION = 0.2F;
   private static final float WARNING_SCALE = 2.0F;
   private static final int PANEL_MARGIN = 8;
   private static final int ROW_HEIGHT = 13;
   private static long warningSince;

   private IncomingMissileOverlay() {
      super("incoming_missile");
   }

   public final int panelBottom(@NotNull VehicleEntity vehicle) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      AircraftCountermeasureDefinition var10000 = AircraftCountermeasures.Companion.definition(vehicle);
      if (var10000 == null) {
         return 0;
      } else {
         AircraftCountermeasureDefinition equipment = var10000;
         int rows = (equipment.getFlares() ? 1 : 0) + (equipment.getChaff() ? 1 : 0);
         return rows == 0 ? 0 : 8 + (rows + 1) * 13 + 1;
      }
   }

   @Override
   public void render(@NotNull RenderContext $this$render) {
      Intrinsics.checkNotNullParameter($this$render, "<this>");
      Entity equipment = $this$render.getPlayer().getVehicle();
      VehicleEntity var10000 = equipment instanceof VehicleEntity ? (VehicleEntity)equipment : null;
      if ((equipment instanceof VehicleEntity ? (VehicleEntity)equipment : null) != null) {
         VehicleEntity vehicle = var10000;
         int flags = vehicle.getIncomingMissileWarning();
         AircraftCountermeasureDefinition equipmentx = AircraftCountermeasures.Companion.definition(vehicle);
         if (equipmentx != null) {
            this.aircraft($this$render, vehicle, flags, equipmentx.getFlares(), equipmentx.getChaff());
         } else {
            warningSince = 0L;
            if ((flags & 1) != 0) {
               Font font = $this$render.getMc().font;
               GuiGraphics g = $this$render.getGuiGraphics();
               String decoyKey = ModKeyMappings.RELEASE_DECOY.getKey().getDisplayName().getString();
               ArrayList buttons = new ArrayList(2);
               ArrayList missing = new ArrayList(2);
               boolean needsSmoke = (flags & 2) != 0;
               if (vehicle.hasDecoy()) {
                  buttons.add(
                     new IncomingMissileOverlay.Button(
                        "SMOKE [" + decoyKey + "]", vehicle.getDecoyReady() ? "READY" : "RELOAD", vehicle.getDecoyReady(), needsSmoke
                     )
                  );
               } else if (needsSmoke) {
                  missing.add("NO SMOKE");
               }

               if ((flags & 4) != 0) {
                  missing.add("NO FLARES");
               }

               if ((flags & 8) != 0) {
                  missing.add("NO CHAFF");
               }

               if (missing.isEmpty()) {
                  var $this$none$iv = buttons;
                  int $i$f$none = 0;
                  boolean var40;
                  if ($this$none$iv instanceof Collection && ((Collection)$this$none$iv).isEmpty()) {
                     var40 = true;
                  } else {
                     Iterator note = $this$none$iv.iterator();

                     while (true) {
                        if (!note.hasNext()) {
                           var40 = true;
                           break;
                        }

                        Object element$iv = note.next();
                        IncomingMissileOverlay.Button it = (IncomingMissileOverlay.Button)element$iv;
                        int $i$a$-none-IncomingMissileOverlay$render$1 = 0;
                        if (it.getEffective()) {
                           var40 = false;
                           break;
                        }
                     }
                  }

                  if (var40) {
                     missing.add("DECOYS INEFFECTIVE");
                  }
               }

               String title = "MISSILE";
               ArrayList cells = new ArrayList();
               cells.add(TuplesKt.to(font.width(title) + 6, null));
               Iterator var41 = buttons.iterator();
               Intrinsics.checkNotNullExpressionValue(var41, "iterator(...)");
               Iterator var28 = var41;

               while (var28.hasNext()) {
                  var10000 = (VehicleEntity)var28.next();
                  Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
                  IncomingMissileOverlay.Button button = (IncomingMissileOverlay.Button)var10000;
                  cells.add(TuplesKt.to(font.width(button.getText() + " " + button.getStatus()) + 6, button));
               }

               String note = CollectionsKt.joinToString$default(missing, "  ", null, null, 0, null, null, 62, null);
               Iterable var32 = cells;
               int top = 0;

               for (Object pulse : var32) {
                  Pair it = (Pair)pulse;
                  int $i$a$-sumOfInt-IncomingMissileOverlay$render$total$1 = 0;
                  int var24 = ((Number)it.getFirst()).intValue();
                  top += var24;
               }

               int total = top + 4 * (cells.size() - 1) + (note.length() == 0 ? 0 : 4 + font.width(note));
               int height = font.lineHeight + 6 - 1;
               top = (int)($this$render.getH() * 0.1F);
               int x = $this$render.getW() / 2 - total / 2;
               float pulse = 0.5F + 0.5F * (float)Math.sin(System.currentTimeMillis() / 1000.0 * Math.PI * 2.0);
               Iterator var43 = cells.iterator();
               Intrinsics.checkNotNullExpressionValue(var43, "iterator(...)");
               Iterator var38 = var43;

               while (var38.hasNext()) {
                  var10000 = (VehicleEntity)var38.next();
                  Intrinsics.checkNotNullExpressionValue(var10000, "next(...)");
                  Pair var39 = (Pair)var10000;
                  int width = ((Number)var39.component1()).intValue();
                  IncomingMissileOverlay.Button button = (IncomingMissileOverlay.Button)var39.component2();
                  g.fill(x, top, x + width, top + height, -1944378320);
                  if (button == null) {
                     this.outline(g, x, top, width, height, this.blend(-46518, -7722454, 1.0F - pulse));
                     g.drawString(font, title, x + 3, top + 3, -46518, false);
                  } else {
                     this.outline(g, x, top, width, height, button.getEffective() ? -46518 : -8551024);
                     g.drawString(font, button.getText(), x + 3, top + 3, button.getEffective() ? -1380364 : -8551024, false);
                     g.drawString(font, button.getStatus(), x + 3 + font.width(button.getText() + " "), top + 3, button.getReady() ? -1380364 : -12443, false);
                  }

                  x += width + 4;
               }

               if (note.length() > 0) {
                  g.drawString(font, note, x, top + 3, -46518, true);
               }
            }
         }
      }
   }

   private final void aircraft(RenderContext $this$aircraft, VehicleEntity vehicle, int flags, boolean flares, boolean chaff) {
      int threat = vehicle.getAircraftThreatLevel();
      boolean radarLock = threat > 0;
      boolean incoming = AircraftCountermeasureHud.INSTANCE.incoming(flags, threat);
      long now = System.currentTimeMillis();
      if (!radarLock && !incoming) {
         warningSince = 0L;
      } else if (warningSince == 0L) {
         warningSince = now;
      }

      Font font = $this$aircraft.getMc().font;
      GuiGraphics g = $this$aircraft.getGuiGraphics();
      boolean unlimited = AircraftCountermeasures.Companion.hasUnlimitedSupply(vehicle, (Player)$this$aircraft.getPlayer());
      Pair cartridges = vehicle.getCountermeasureCartridges();
      AircraftCountermeasureHud var10000 = AircraftCountermeasureHud.INSTANCE;
      int var10003;
      if (!flares) {
         var10003 = 0;
      } else if (cartridges != null) {
         var10003 = ((Number)cartridges.getFirst()).intValue();
      } else {
         Object var10005 = ModItems.FLARE_AMMUNITION.get();
         Intrinsics.checkNotNullExpressionValue(var10005, "get(...)");
         var10003 = this.stock(vehicle, (Item)var10005);
      }

      int var10004;
      if (!chaff) {
         var10004 = 0;
      } else if (cartridges != null) {
         var10004 = ((Number)cartridges.getSecond()).intValue();
      } else {
         Object var10006 = ModItems.CHAFF_AMMUNITION.get();
         Intrinsics.checkNotNullExpressionValue(var10006, "get(...)");
         var10004 = this.stock(vehicle, (Item)var10006);
      }

      int var56 = vehicle.getFlareCooldownTicks();
      int var10007 = vehicle.getChaffCooldownTicks();
      boolean var10008 = vehicle.isChaffEmitting();
      String var10009 = ModKeyMappings.RELEASE_DECOY.getTranslatedKeyMessage().getString();
      Intrinsics.checkNotNullExpressionValue(var10009, "getString(...)");
      String var10010 = ModKeyMappings.RELEASE_CHAFF.getTranslatedKeyMessage().getString();
      Intrinsics.checkNotNullExpressionValue(var10010, "getString(...)");
      List rows = AircraftCountermeasureHud.rows$default(
         var10000,
         flares,
         chaff,
         var10003,
         var10004,
         unlimited,
         var56,
         var10007,
         var10008,
         var10009,
         var10010,
         incoming && AircraftCountermeasureHud.INSTANCE.respondFlare(flags),
         incoming && AircraftCountermeasureHud.INSTANCE.respondChaff(flags, threat),
         cartridges != null ? 1 : 2,
         0,
         8192,
         null
      );
      if (!rows.isEmpty()) {
         Iterator textWidth = rows.iterator();
         if (!textWidth.hasNext()) {
            throw new NoSuchElementException();
         }

         AircraftCountermeasureHud.Row it = (AircraftCountermeasureHud.Row)textWidth.next();
         int $i$a$-maxOf-IncomingMissileOverlay$aircraft$width$1 = 0;
         int var35 = font.width(aircraft$left(it)) + 12 + font.width(aircraft$right(it));

         while (textWidth.hasNext()) {
            AircraftCountermeasureHud.Row itx = (AircraftCountermeasureHud.Row)textWidth.next();
            int $i$a$-maxOf-IncomingMissileOverlay$aircraft$width$1x = 0;
            $i$a$-maxOf-IncomingMissileOverlay$aircraft$width$1 = font.width(aircraft$left(itx)) + 12 + font.width(aircraft$right(itx));
            if (var35 < $i$a$-maxOf-IncomingMissileOverlay$aircraft$width$1) {
               var35 = $i$a$-maxOf-IncomingMissileOverlay$aircraft$width$1;
            }
         }

         int width = var35 + 6;
         int x1 = $this$aircraft.getW() - 8;
         int x0 = x1 - width;
         boolean flash = AircraftCountermeasureHud.INSTANCE.flashOn(now);
         Iterator var40 = rows.iterator();
         int var43 = 0;

         while (var40.hasNext()) {
            int index = var43++;
            AircraftCountermeasureHud.Row row = (AircraftCountermeasureHud.Row)var40.next();
            int y0 = 8 + index * 13;
            int y1 = y0 + 13 - 1;
            boolean lit = row.getRespond() && flash;
            g.fill(x0, y0, x1, y1, lit ? -1339852234 : -1944378320);
            if (row.getRespond()) {
               this.outline(g, x0, y0, width, y1 - y0, -11731094);
            }

            int textY = y0 + (12 - font.lineHeight) / 2 + 1;
            g.drawString(font, row.getLabel(), x0 + 3, textY, row.getRespond() ? -11731094 : -1380364, true);
            g.drawString(font, " [" + row.getKeyLabel() + "]", x0 + 3 + font.width(row.getLabel()), textY, lit ? -1380364 : -8551024, true);
            String var54 = row.getCooldown();
            if (var54 == null) {
               var54 = row.getStatus();
            }

            String status = var54;
            int statusColor = Intrinsics.areEqual(row.getStatus(), "ACTIVE")
               ? -11731094
               : (row.getCooldown() == null && Intrinsics.areEqual(row.getStatus(), "READY") ? -1380364 : -12443);
            int statusX = x1 - 3 - font.width(status);
            g.drawString(font, status, statusX, textY, statusColor, true);
            g.drawString(font, row.getAmmo(), statusX - 8 - font.width(row.getAmmo()), textY, -1380364, true);
         }

         AircraftCountermeasures.Program program = vehicle.getCountermeasureProgram();
         String progKey = ModKeyMappings.CYCLE_COUNTERMEASURE_PROGRAM.getTranslatedKeyMessage().getString();
         int progY0 = 8 + rows.size() * 13;
         int progY1 = progY0 + 13 - 1;
         int progTextY = progY0 + (12 - font.lineHeight) / 2 + 1;
         g.fill(x0, progY0, x1, progY1, -1944378320);
         g.drawString(font, "CM", x0 + 3, progTextY, -8551024, true);
         g.drawString(font, " [" + progKey + "]", x0 + 3 + font.width("CM"), progTextY, -8551024, true);
         String progLabel = program.getShortLabel();
         int progColor = program == AircraftCountermeasures.Program.SINGLE ? -1380364 : -12443;
         g.drawString(font, progLabel, x1 - 3 - font.width(progLabel), progTextY, progColor, true);
      }

      String var55 = AircraftCountermeasureHud.INSTANCE.warning(radarLock, incoming, now - warningSince);
      if (var55 != null) {
         String text = var55;
         int color = Intrinsics.areEqual(text, "INCOMING") ? -46518 : -12443;
         float textWidth = font.width(text) * 2.0F;
         float cx = $this$aircraft.getW() / 2.0F;
         float top = $this$aircraft.getH() * 0.2F;
         g.pose().pushPose();
         g.pose().translate(cx - textWidth / 2, top, 0.0F);
         g.pose().scale(2.0F, 2.0F, 1.0F);
         int boxWidth = font.width(text) + 6;
         g.fill(-3, -3, boxWidth - 3, font.lineHeight + 3 - 1, -1944378320);
         this.outline(g, -3, -3, boxWidth, font.lineHeight + 6 - 1, color);
         g.drawString(font, text, 0, 0, color, true);
         g.pose().popPose();
         List var49 = CollectionsKt.createListBuilder();
         int $i$a$-buildList-IncomingMissileOverlay$aircraft$missing$1 = 0;
         if (incoming && AircraftCountermeasureHud.INSTANCE.respondFlare(flags) && !flares) {
            var49.add("NO FLARES");
         }

         if (incoming && AircraftCountermeasureHud.INSTANCE.respondChaff(flags, threat) && !chaff) {
            var49.add("NO CHAFF");
         }

         String missing = CollectionsKt.joinToString$default(CollectionsKt.build(var49), "  ", null, null, 0, null, null, 62, null);
         if (missing.length() > 0) {
            g.drawString(font, missing, (int)(cx - font.width(missing) / 2.0F), (int)(top + (font.lineHeight + 3) * 2.0F + 3), -46518, true);
         }
      }
   }

   private final int stock(VehicleEntity vehicle, Item item) {
      Iterable var3 = (Iterable)RangesKt.until(0, vehicle.getInventory().getSlots());
      int var4 = 0;
      Iterator var5 = var3.iterator();

      while (var5.hasNext()) {
         int var6 = ((IntIterator)var5).nextInt();
         int $i$a$-sumOfInt-IncomingMissileOverlay$stock$1 = 0;
         ItemStack var9 = vehicle.getInventory().getStackInSlot(var6);
         int $i$a$-takeIf-IncomingMissileOverlay$stock$1$1 = 0;
         ItemStack var10000 = var9.is(item) ? var9 : null;
         int var13 = var10000 != null ? var10000.getCount() : 0;
         var4 += var13;
      }

      return var4;
   }

   private final void outline(GuiGraphics g, int x, int y, int width, int height, int color) {
      g.fill(x, y, x + width, y + 1, color);
      g.fill(x, y + height - 1, x + width, y + height, color);
      g.fill(x, y, x + 1, y + height, color);
      g.fill(x + width - 1, y, x + width, y + height, color);
   }

   private final int blend(int a, int b, float t) {
      return blend$channel(a, b, t, 24) | blend$channel(a, b, t, 16) | blend$channel(a, b, t, 8) | blend$channel(a, b, t, 0);
   }

   private static final String aircraft$left(AircraftCountermeasureHud.Row row) {
      return row.getLabel() + " [" + row.getKeyLabel() + "]";
   }

   private static final String aircraft$right(AircraftCountermeasureHud.Row row) {
      String var10000 = row.getAmmo();
      String var10001 = row.getCooldown();
      if (var10001 == null) {
         var10001 = row.getStatus();
      }

      return var10000 + "  " + var10001;
   }

   private static final int blend$channel(int $a, int $b, float $t, int shift) {
      int ca = $a >>> shift & 0xFF;
      int cb = $b >>> shift & 0xFF;
      return RangesKt.coerceIn((int)(ca + (cb - ca) * $t), 0, 255) << shift;
   }

      private static final class Button {
      @NotNull
      private final String text;
      @NotNull
      private final String status;
      private final boolean ready;
      private final boolean effective;

      public Button(@NotNull String text, @NotNull String status, boolean ready, boolean effective) {
         Intrinsics.checkNotNullParameter(text, "text");
         Intrinsics.checkNotNullParameter(status, "status");
         super();
         this.text = text;
         this.status = status;
         this.ready = ready;
         this.effective = effective;
      }

      @NotNull
      public final String getText() {
         return this.text;
      }

      @NotNull
      public final String getStatus() {
         return this.status;
      }

      public final boolean getReady() {
         return this.ready;
      }

      public final boolean getEffective() {
         return this.effective;
      }
   }
}
