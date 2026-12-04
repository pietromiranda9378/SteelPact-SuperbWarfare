package com.atsuishio.superbwarfare.client.screens;

import com.atsuishio.superbwarfare.api.vehicle.weapon.VehicleBeltSelection;
import com.atsuishio.superbwarfare.data.gun.GunData;
import com.atsuishio.superbwarfare.data.gun.GunProp;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModKeyMappings;
import com.atsuishio.superbwarfare.network.message.send.VehicleBeltSelectMessage;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleBeltScreen extends Screen {
   @NotNull
   private static final VehicleBeltScreen.Companion Companion = new VehicleBeltScreen.Companion(null);
   @NotNull
   private final VehicleEntity vehicle;
   private final int seat;
   @NotNull
   private final ArrayList<VehicleBeltScreen.Row> rows;
   private int page;
   @Nullable
   private Checkbox save;
   @Deprecated
   public static final int ROW_HEIGHT = 84;
   @NotNull
   private static final Regex SUFFIX = new Regex("(.+)( #\\d+)");

   public VehicleBeltScreen(@NotNull VehicleEntity vehicle, int seat) {
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      super((Component)Component.literal("Belts"));
      this.vehicle = vehicle;
      this.seat = seat;
      this.rows = new ArrayList<>();
   }

   protected void init() {
      this.clearSetupInput();
      if (this.rows.isEmpty()) {
         for (String weapon : VehicleBeltSelection.beltGuns(this.vehicle, this.seat)) {
            GunData var10000 = this.vehicle.getGunData(weapon);
            if (var10000 != null) {
               GunData data = var10000;
               List belts = VehicleBeltSelection.belts(data);
               int $i$f$indexOfFirst = 0;
               int index$iv = 0;
               Iterator index$ivx = belts.iterator();

               while (true) {
                  if (!index$ivx.hasNext()) {
                     var29 = -1;
                     break;
                  }

                  Object item$iv = index$ivx.next();
                  VehicleBeltSelection.Belt it = (VehicleBeltSelection.Belt)item$iv;
                  int $i$a$-indexOfFirst-VehicleBeltScreen$init$primary$1 = 0;
                  if (it.getIndex() == data.selectedAmmoType.get()) {
                     var29 = index$iv;
                     break;
                  }

                  index$iv++;
               }

               int primary = RangesKt.coerceAtLeast(var29, 0);
               index$iv = 0;
               int index$ivxx = 0;
               Iterator var24 = belts.iterator();

               while (true) {
                  if (!var24.hasNext()) {
                     var30 = -1;
                     break;
                  }

                  Object item$iv = var24.next();
                  VehicleBeltSelection.Belt it = (VehicleBeltSelection.Belt)item$iv;
                  int $i$a$-indexOfFirst-VehicleBeltScreen$init$secondary$1 = 0;
                  if (it.getIndex() == VehicleBeltSelection.secondary(data)) {
                     var30 = index$ivxx;
                     break;
                  }

                  index$ivxx++;
               }

               int secondary;
               label83: {
                  secondary = var30;
                  String var31 = data.getDefault().getName();
                  if (var31 != null) {
                     String var25 = var31;
                     int $i$a$-takeIf-VehicleBeltScreen$init$key$1 = 0;
                     var32 = !StringsKt.isBlank(var25) ? var25 : null;
                     if (var32 != null) {
                        break label83;
                     }
                  }

                  var32 = data.get(GunProp.NAME);
                  if (var32 == null) {
                     var32 = weapon;
                  }
               }

               String key = var32;
               ArrayList var33 = this.rows;
               String var10004 = Component.translatable(key).getString();
               Intrinsics.checkNotNullExpressionValue(var10004, "getString(...)");
               var33.add(new VehicleBeltScreen.Row(weapon, var10004, belts, primary, secondary, primary, secondary, VehicleBeltSelection.configured(data)));
            }
         }
      }

      int perPage = this.rowsPerPage();
      this.page = RangesKt.coerceIn(this.page, 0, Math.max(0, (this.rows.size() - 1) / perPage));
      int left = super.width / 2 - 160;
      int y = 40;

      for (VehicleBeltScreen.Row row : CollectionsKt.take(CollectionsKt.drop(this.rows, this.page * perPage), perPage)) {
         this.addRenderableWidget(
            (GuiEventListener)Button.builder((Component)Component.literal("<"), VehicleBeltScreen::init$lambda$3).bounds(left + 70, y + 12, 20, 20).build()
         );
         this.addRenderableWidget(
            (GuiEventListener)Button.builder((Component)Component.literal(">"), VehicleBeltScreen::init$lambda$4).bounds(left + 300, y + 12, 20, 20).build()
         );
         this.addRenderableWidget(
            (GuiEventListener)Button.builder((Component)Component.literal("<"), VehicleBeltScreen::init$lambda$5).bounds(left + 70, y + 46, 20, 20).build()
         );
         this.addRenderableWidget(
            (GuiEventListener)Button.builder((Component)Component.literal(">"), VehicleBeltScreen::init$lambda$6).bounds(left + 300, y + 46, 20, 20).build()
         );
         y += 84;
      }

      int bottom = super.height - 30;
      if (this.rows.size() > perPage) {
         ((Button)this.addRenderableWidget(
               (GuiEventListener)Button.builder((Component)Component.literal("Previous guns"), VehicleBeltScreen::init$lambda$7)
                  .bounds(left, bottom - 26, 155, 20)
                  .build()
            ))
            .active = this.page > 0;
         ((Button)this.addRenderableWidget(
               (GuiEventListener)Button.builder((Component)Component.literal("More guns"), VehicleBeltScreen::init$lambda$8)
                  .bounds(left + 165, bottom - 26, 155, 20)
                  .build()
            ))
            .active = (this.page + 1) * perPage < this.rows.size();
      }

      boolean checked = this.save != null ? this.save.selected() : false;
      this.save = (Checkbox)this.addRenderableWidget(
         (GuiEventListener)(new Checkbox(left, bottom - 2, 150, 20, (Component)Component.literal("Save for this vehicle"), checked))
      );
      this.addRenderableWidget(
         (GuiEventListener)Button.builder((Component)Component.literal("Apply"), VehicleBeltScreen::init$lambda$9).bounds(left + 165, bottom, 75, 20).build()
      );
      this.addRenderableWidget(
         (GuiEventListener)Button.builder(CommonComponents.GUI_CANCEL, VehicleBeltScreen::init$lambda$10).bounds(left + 245, bottom, 75, 20).build()
      );
   }

   private final int rowsPerPage() {
      return Math.max(1, (super.height - 110) / 84);
   }

   private final void step(VehicleBeltScreen.Row row, boolean primary, int by) {
      int n = row.getBelts().size();
      if (primary) {
         row.setPrimary(Math.floorMod(row.getPrimary() + by, n));
      } else {
         row.setSecondary(Math.floorMod(row.getSecondary() + 1 + by, n + 1) - 1);
      }
   }

   private final void apply() {
      if (super.minecraft != null && super.minecraft.player != null) {
         LocalPlayer player = super.minecraft.player;
         if (player.getVehicle() == this.vehicle
            && this.vehicle.getSeatIndex((Entity)player) == this.seat
            && player.isAlive()
            && !this.vehicle.isRemoved()
            && !this.vehicle.isWreck()) {
            var $this$any$iv = this.rows;
            int $i$f$any = 0;
            boolean var10000;
            if ($this$any$iv instanceof Collection && ((Collection)$this$any$iv).isEmpty()) {
               var10000 = false;
            } else {
               label88: {
                  for (Object element$iv : $this$any$iv) {
                     VehicleBeltScreen.Row it = (VehicleBeltScreen.Row)element$iv;
                     int $i$a$-any-VehicleBeltScreen$apply$1 = 0;
                     if (!this.vehicle.getWeaponIds(this.seat).contains(it.getWeapon())) {
                        var10000 = true;
                        break label88;
                     }
                  }

                  var10000 = false;
               }
            }

            if (!var10000) {
               if (!VehicleBeltSelection.canEdit(this.vehicle)) {
                  return;
               }

               boolean keep = this.save != null ? this.save.selected() : false;
               Iterator var12 = this.rows.iterator();
               Intrinsics.checkNotNullExpressionValue(var12, "iterator(...)");
               Iterator var9 = var12;

               while (var9.hasNext()) {
                  Object var13 = var9.next();
                  Intrinsics.checkNotNullExpressionValue(var13, "next(...)");
                  VehicleBeltScreen.Row row = (VehicleBeltScreen.Row)var13;
                  if (!row.getConfigured() || keep || row.getPrimary() != row.getLoadedPrimary() || row.getSecondary() != row.getLoadedSecondary()) {
                     VehicleBeltSelection.Belt var14 = (VehicleBeltSelection.Belt)CollectionsKt.getOrNull(row.getBelts(), row.getSecondary());
                     int secondary = var14 != null ? var14.getIndex() : -1;
                     MinecraftUtil.sendPacketToServer(
                        new VehicleBeltSelectMessage(row.getWeapon(), row.getBelts().get(row.getPrimary()).getIndex(), secondary, keep)
                     );
                  }
               }

               this.onClose();
               return;
            }
         }

         this.onClose();
      }
   }

   private final void clearSetupInput() {
      KeyMapping[] var2 = new KeyMapping[]{ModKeyMappings.VEHICLE_CYCLE_AMMO, ModKeyMappings.VEHICLE_BELT_MENU, ModKeyMappings.FIRE_MODE};
      KeyMapping[] var1 = var2;
      int var5 = 0;

      for (int var3 = var2.length; var5 < var3; var5++) {
         KeyMapping mapping = var1[var5];

         while (mapping.consumeClick()) {
         }

         mapping.setDown(false);
      }
   }

   public void removed() {
      this.clearSetupInput();
      super.removed();
   }

   public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      Intrinsics.checkNotNullParameter(graphics, "graphics");
      this.renderBackground(graphics);
      graphics.drawCenteredString(super.font, super.title, super.width / 2, 12, 16777215);
      boolean stopped = VehicleBeltSelection.canEdit(this.vehicle);
      graphics.drawCenteredString(
         super.font,
         (Component)Component.literal(
            stopped ? "Primary is loaded now; the cycle-ammo key swaps to the secondary belt" : "The vehicle is moving: stop on the ground to apply"
         ),
         super.width / 2,
         24,
         stopped ? 10526880 : 16736352
      );
      int left = super.width / 2 - 160;
      int y = 40;
      int perPage = this.rowsPerPage();

      for (VehicleBeltScreen.Row row : CollectionsKt.take(CollectionsKt.drop(this.rows, this.page * perPage), perPage)) {
         VehicleBeltSelection.Belt s;
         String var18;
         GuiGraphics var10000;
         Font var10001;
         label37: {
            graphics.drawString(super.font, row.getName(), left, y, 16777215);
            VehicleBeltSelection.Belt p = row.getBelts().get(row.getPrimary());
            graphics.drawString(super.font, "Primary", left, y + 18, 12632256);
            graphics.drawCenteredString(super.font, this.display(p.getName()), left + 195, y + 18, 16769152);
            s = (VehicleBeltSelection.Belt)CollectionsKt.getOrNull(row.getBelts(), row.getSecondary());
            graphics.drawString(super.font, this.trim(this.sequence(p)), left + 8, y + 34, 13684944);
            graphics.drawString(super.font, "Secondary", left, y + 52, 12632256);
            var10000 = graphics;
            var10001 = super.font;
            if (s != null) {
               var18 = s.getName();
               if (var18 != null) {
                  String p0 = var18;
                  Font var16 = var10001;
                  int $i$a$-let-VehicleBeltScreen$render$1 = 0;
                  String var17 = this.display(p0);
                  var10000 = graphics;
                  var10001 = var16;
                  var18 = var17;
                  if (var17 != null) {
                     break label37;
                  }
               }
            }

            var18 = "None";
         }

         var10000.drawCenteredString(var10001, var18, left + 195, y + 52, s == null ? 8421504 : 16769152);
         if (s != null) {
            graphics.drawString(super.font, this.trim(this.sequence(s)), left + 8, y + 68, 13684944);
         }

         y += 84;
      }

      super.render(graphics, mouseX, mouseY, partialTick);
   }

   private final String display(String name) {
      MatchResult var10000 = SUFFIX.matchEntire(name);
      if (var10000 == null) {
         String var3 = Component.translatable(name).getString();
         Intrinsics.checkNotNullExpressionValue(var3, "getString(...)");
         return var3;
      } else {
         MatchResult m = var10000;
         return Component.translatable((String)m.getGroupValues().get(1)).getString() + m.getGroupValues().get(2);
      }
   }

   private final String sequence(VehicleBeltSelection.Belt belt) {
      Iterable $this$map$iv = belt.getRounds();
      int $i$f$map = 0;
      var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
      int $i$f$mapTo = 0;

      for (Object item$iv$iv : $this$map$iv) {
         VehicleBeltSelection.BeltRound it = (VehicleBeltSelection.BeltRound)item$iv$iv;
         int $i$a$-map-VehicleBeltScreen$sequence$1 = 0;
         destination$iv$iv.add(VehicleBeltSelection.BeltRound.copy$default(it, 0, this.display(it.getLabel()), null, 5, null));
      }

      return VehicleBeltSelection.sequenceText((List<VehicleBeltSelection.BeltRound>)destination$iv$iv);
   }

   private final String trim(String text) {
      int room = super.width - (super.width / 2 - 152) - 8;
      return super.font.width(text) <= room ? text : super.font.plainSubstrByWidth(text, room - super.font.width("...")) + "...";
   }

   public boolean isPauseScreen() {
      return false;
   }

   private static final void init$lambda$3(VehicleBeltScreen this$0, VehicleBeltScreen.Row $row, Button it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($row, "$row");
      this$0.step($row, true, -1);
   }

   private static final void init$lambda$4(VehicleBeltScreen this$0, VehicleBeltScreen.Row $row, Button it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($row, "$row");
      this$0.step($row, true, 1);
   }

   private static final void init$lambda$5(VehicleBeltScreen this$0, VehicleBeltScreen.Row $row, Button it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($row, "$row");
      this$0.step($row, false, -1);
   }

   private static final void init$lambda$6(VehicleBeltScreen this$0, VehicleBeltScreen.Row $row, Button it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      Intrinsics.checkNotNullParameter($row, "$row");
      this$0.step($row, false, 1);
   }

   private static final void init$lambda$7(VehicleBeltScreen this$0, Button it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      int var2 = this$0.page;
      this$0.page = var2 + -1;
      this$0.rebuildWidgets();
   }

   private static final void init$lambda$8(VehicleBeltScreen this$0, Button it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      int var2 = this$0.page++;
      this$0.rebuildWidgets();
   }

   private static final void init$lambda$9(VehicleBeltScreen this$0, Button it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      this$0.apply();
   }

   private static final void init$lambda$10(VehicleBeltScreen this$0, Button it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      this$0.onClose();
   }

      private static final class Companion {
      private Companion() {
      }

      @NotNull
      public final Regex getSUFFIX() {
         return VehicleBeltScreen.SUFFIX;
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      private static final class Row {
      @NotNull
      private final String weapon;
      @NotNull
      private final String name;
      @NotNull
      private final List<VehicleBeltSelection.Belt> belts;
      private int primary;
      private int secondary;
      private final int loadedPrimary;
      private final int loadedSecondary;
      private final boolean configured;

      public Row(
         @NotNull String weapon,
         @NotNull String name,
         @NotNull List<VehicleBeltSelection.Belt> belts,
         int primary,
         int secondary,
         int loadedPrimary,
         int loadedSecondary,
         boolean configured
      ) {
         Intrinsics.checkNotNullParameter(weapon, "weapon");
         Intrinsics.checkNotNullParameter(name, "name");
         Intrinsics.checkNotNullParameter(belts, "belts");
         super();
         this.weapon = weapon;
         this.name = name;
         this.belts = belts;
         this.primary = primary;
         this.secondary = secondary;
         this.loadedPrimary = loadedPrimary;
         this.loadedSecondary = loadedSecondary;
         this.configured = configured;
      }

      @NotNull
      public final String getWeapon() {
         return this.weapon;
      }

      @NotNull
      public final String getName() {
         return this.name;
      }

      @NotNull
      public final List<VehicleBeltSelection.Belt> getBelts() {
         return this.belts;
      }

      public final int getPrimary() {
         return this.primary;
      }

      public final void setPrimary(int var1) {
         this.primary = <set-?>;
      }

      public final int getSecondary() {
         return this.secondary;
      }

      public final void setSecondary(int var1) {
         this.secondary = <set-?>;
      }

      public final int getLoadedPrimary() {
         return this.loadedPrimary;
      }

      public final int getLoadedSecondary() {
         return this.loadedSecondary;
      }

      public final boolean getConfigured() {
         return this.configured;
      }
   }
}
