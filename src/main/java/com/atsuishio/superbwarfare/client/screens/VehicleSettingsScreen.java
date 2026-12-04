package com.atsuishio.superbwarfare.client.screens;

import com.atsuishio.superbwarfare.Mod;
import com.atsuishio.superbwarfare.api.vehicle.VehicleSettingsCategory;
import com.atsuishio.superbwarfare.client.camera.FixedWingDynamicCamera;
import com.atsuishio.superbwarfare.client.input.FixedWingJoystickSensitivity;
import com.atsuishio.superbwarfare.client.input.FixedWingPitchControl;
import com.atsuishio.superbwarfare.client.input.VehicleSettings;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.Triple;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.math.MathKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.OptionsScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent.Init.Post;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import org.jetbrains.annotations.NotNull;

public final class VehicleSettingsScreen extends Screen {
   @NotNull
   private final Screen parent;
   @NotNull
   private List<? extends FormattedCharSequence> panel;
   private int seenRevision;

   public VehicleSettingsScreen(@NotNull Screen parent) {
      super((Component)Component.literal("Vehicle Settings"));
      Intrinsics.checkNotNullParameter(parent, "parent");
      this.parent = parent;
      this.panel = CollectionsKt.emptyList();
      this.seenRevision = -1;
   }

   protected void init() {
      VehicleSettings.INSTANCE.initialize();
      this.seenRevision = VehicleSettings.INSTANCE.getRevision();
      VehicleSettings.Status status = VehicleSettings.INSTANCE.getStatus();
      boolean ready = status instanceof VehicleSettings.Status.Ready;
      List var10001;
      if (status instanceof VehicleSettings.Status.Obsolete) {
         var10001 = super.font
            .split(
               (FormattedText)Component.literal(
                  CollectionsKt.joinToString$default(
                        ((VehicleSettings.Status.Obsolete)status).getFiles(), "\n", null, null, 0, null, VehicleSettingsScreen::init$lambda$0, 30, null
                     )
                     + "\nVehicle sound levels are NOT applied until this is done."
               ),
               super.width - 32
            );
         Intrinsics.checkNotNullExpressionValue(var10001, "split(...)");
      } else if (status instanceof VehicleSettings.Status.ReadError) {
         var10001 = super.font
            .split(
               (FormattedText)Component.literal(((VehicleSettings.Status.ReadError)status).getMessage() + "\nVehicle sound levels are NOT applied."),
               super.width - 32
            );
         Intrinsics.checkNotNullExpressionValue(var10001, "split(...)");
      } else {
         var10001 = CollectionsKt.emptyList();
      }

      this.panel = var10001;
      VehicleSettingsScreenLayout.Layout layout = VehicleSettingsScreenLayout.INSTANCE.place(super.width, super.height, this.panel.size(), ready);
      VehicleSettingsMenuLayout.Box var10000 = layout.getAction();
      if (var10000 != null) {
         VehicleSettingsMenuLayout.Box box = var10000;
         int $i$a$_let_VehicleSettingsScreen$init$2 = 0;
         if (status instanceof VehicleSettings.Status.Obsolete) {
            Button var21 = (Button)this.addRenderableWidget(
               (GuiEventListener)Button.builder(
                     (Component)Component.literal("Discard old files and start from default sound levels"), VehicleSettingsScreen::init$lambda$3$lambda$1
                  )
                  .bounds(box.getX(), box.getY(), box.getWidth(), box.getHeight())
                  .tooltip(
                     Tooltip.create(
                        (Component)Component.literal("Renames each old file to <name>.discarded and creates berts_vehicle_pack_vehicle_settings.json.")
                     )
                  )
                  .build()
            );
         } else {
            Button var22 = (Button)this.addRenderableWidget(
               (GuiEventListener)Button.builder((Component)Component.literal("Retry reading settings"), VehicleSettingsScreen::init$lambda$3$lambda$2)
                  .bounds(box.getX(), box.getY(), box.getWidth(), box.getHeight())
                  .build()
            );
         }
      } else {
         var10000 = null;
      }

      if (ready) {
         Iterator done = ((Iterable)VehicleSettingsCategory.getEntries()).iterator();
         int var5 = 0;

         while (done.hasNext()) {
            int index = var5++;
            VehicleSettingsCategory category = (VehicleSettingsCategory)done.next();

            String name = switch (category) {
               case LAND -> "Land";
               case PLANE -> "Plane";
               case HELICOPTER -> "Helicopter";
               default -> throw new NoWhenBranchMatchedException();
            };
            Pair invert = layout.getLevels().get(index);
            VehicleSettingsMenuLayout.Box engine = (VehicleSettingsMenuLayout.Box)invert.component1();
            VehicleSettingsMenuLayout.Box firing = (VehicleSettingsMenuLayout.Box)invert.component2();
            this.addRenderableWidget(
               (GuiEventListener)(
                  new LevelSlider(
                     engine.getX(),
                     engine.getY(),
                     engine.getWidth(),
                     name + " Engine",
                     VehicleSettings.INSTANCE.engineVolume(category),
                     _a0 -> VehicleSettingsScreen.init$lambda$4(category, _a0)
                  )
               )
            );
            this.addRenderableWidget(
               (GuiEventListener)(
                  new LevelSlider(
                     firing.getX(),
                     firing.getY(),
                     firing.getWidth(),
                     name + " Firing",
                     VehicleSettings.INSTANCE.firingVolume(category),
                     _a0 -> VehicleSettingsScreen.init$lambda$5(category, _a0)
                  )
               )
            );
         }

         var10000 = layout.getEffects();
         Intrinsics.checkNotNull(var10000);
         VehicleSettingsMenuLayout.Box effects = var10000;
         ((LevelSlider)this.addRenderableWidget(
               (GuiEventListener)(
                  new LevelSlider(
                     effects.getX(),
                     effects.getY(),
                     effects.getWidth(),
                     "Aircraft Effects",
                     VehicleSettings.INSTANCE.aircraftEffectsVolume(),
                     (Function1<? super Float, Unit>)(new Function1<Float, Unit>() {
                        public final void invoke(float p0) {
                           ((VehicleSettings)(VehicleSettings.INSTANCE)).setAircraftEffectsVolume(p0);
                        }

                        // $VF: synthetic method
                        // $VF: bridge method
                        public Object invoke(Object p1) {
                           this.invoke(((Number)p1).floatValue());
                           return Unit.INSTANCE;
                        }
                     })
                  )
               )
            ))
            .setTooltip(
               Tooltip.create(
                  (Component)Component.literal("Planes and helicopters: sonic boom, flare release, touchdown, lock tones, crash, dive siren, flyby.")
               )
            );
      }

      Triple var26 = layout.getPlane();
      if (var26 != null) {
         Triple var15 = var26;
         int $i$a$_let_VehicleSettingsScreen$init$6 = 0;
         VehicleSettingsMenuLayout.Box sensitivity = (VehicleSettingsMenuLayout.Box)var15.component1();
         VehicleSettingsMenuLayout.Box invert = (VehicleSettingsMenuLayout.Box)var15.component2();
         VehicleSettingsMenuLayout.Box camera = (VehicleSettingsMenuLayout.Box)var15.component3();
         this.addRenderableWidget((GuiEventListener)this.planeSlider(sensitivity, false));
         this.addRenderableWidget(
            (GuiEventListener)Button.builder(this.invertLabel(), VehicleSettingsScreen::init$lambda$7$lambda$6)
               .bounds(invert.getX(), invert.getY(), invert.getWidth(), invert.getHeight())
               .build()
         );
         AbstractWidget var27 = (AbstractWidget)this.addRenderableWidget((GuiEventListener)this.planeSlider(camera, true));
      }

      VehicleSettingsMenuLayout.Box done = layout.getDone();
      this.addRenderableWidget(
         (GuiEventListener)Button.builder(CommonComponents.GUI_DONE, VehicleSettingsScreen::init$lambda$8)
            .bounds(done.getX(), done.getY(), done.getWidth(), done.getHeight())
            .build()
      );
   }

   private final Component invertLabel() {
      MutableComponent var10000 = Component.literal("Plane: invert pointing pitch: " + (FixedWingPitchControl.isInverted() ? "ON" : "OFF"));
      Intrinsics.checkNotNullExpressionValue(var10000, "literal(...)");
      return (Component)var10000;
   }

   private final AbstractWidget planeSlider(VehicleSettingsMenuLayout.Box box, final boolean camera) {
      int var3 = box.getX();
      int var4 = box.getY();
      int var5 = box.getWidth();
      int var6 = box.getHeight();
      MutableComponent var7 = Component.empty();
      double var8 = camera ? FixedWingDynamicCamera.getStrength() : (FixedWingJoystickSensitivity.get() - 0.1) / 1.9;
      return (AbstractWidget)(new AbstractSliderButton(var3, var4, var5, var6, var7, var8) {
         {
            this.updateMessage();
         }

         protected void updateMessage() {
            MutableComponent var10001;
            if (camera) {
               var10001 = Component.literal("Plane: dynamic camera: " + MathKt.roundToInt(super.value * 100) + "%");
            } else {
               Locale var1 = Locale.ROOT;
               String var2 = "%.2f";
               Object[] var3x = new Object[]{0.1 + super.value * 1.9};
               String var4x = String.format(var1, var2, Arrays.copyOf(var3x, var3x.length));
               Intrinsics.checkNotNullExpressionValue(var4x, "format(...)");
               var10001 = Component.literal("Plane: joystick sensitivity: " + var4x);
            }

            this.setMessage((Component)var10001);
         }

         protected void applyValue() {
            if (camera) {
               FixedWingDynamicCamera.setStrength(MathKt.roundToInt(super.value * 100) / 100.0);
            } else {
               FixedWingJoystickSensitivity.setAndSave(0.1 + super.value * 1.9);
            }
         }
      });
   }

   public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      Intrinsics.checkNotNullParameter(graphics, "graphics");
      if (this.seenRevision != VehicleSettings.INSTANCE.getRevision()) {
         this.rebuildWidgets();
      }

      this.renderBackground(graphics);
      graphics.drawCenteredString(super.font, super.title, super.width / 2, 15, 16777215);
      int y = VehicleSettingsScreenLayout.INSTANCE.top(super.height);

      for (FormattedCharSequence line : this.panel) {
         graphics.drawCenteredString(super.font, line, super.width / 2, y, 16733525);
         y += 10;
      }

      String var10000 = VehicleSettings.INSTANCE.getSaveFailure();
      if (var10000 != null) {
         String it = var10000;
         int $i$a$_let_VehicleSettingsScreen$render$1 = 0;
         graphics.drawCenteredString(super.font, super.font.plainSubstrByWidth(it, super.width - 16), super.width / 2, super.height - 38, 16733525);
      }

      super.render(graphics, mouseX, mouseY, partialTick);
   }

   public void removed() {
      VehicleSettings.INSTANCE.saveLevelsIfChanged();
   }

   public void onClose() {
      if (super.minecraft != null) {
         super.minecraft.setScreen(this.parent);
      }
   }

   private static final CharSequence init$lambda$0(VehicleSettings.ObsoleteFile it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return "config/" + it.getName() + ": " + it.getLabel() + ", not read";
   }

   private static final void init$lambda$3$lambda$1(VehicleSettingsScreen this$0, Button it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      VehicleSettings.INSTANCE.discardObsoleteFiles();
      this$0.rebuildWidgets();
   }

   private static final void init$lambda$3$lambda$2(VehicleSettingsScreen this$0, Button it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      VehicleSettings.INSTANCE.retry();
      this$0.rebuildWidgets();
   }

   private static final Unit init$lambda$4(VehicleSettingsCategory $category, float it) {
      Intrinsics.checkNotNullParameter($category, "$category");
      VehicleSettings.INSTANCE.setEngineVolume($category, it);
      return Unit.INSTANCE;
   }

   private static final Unit init$lambda$5(VehicleSettingsCategory $category, float it) {
      Intrinsics.checkNotNullParameter($category, "$category");
      VehicleSettings.INSTANCE.setFiringVolume($category, it);
      return Unit.INSTANCE;
   }

   private static final void init$lambda$7$lambda$6(VehicleSettingsScreen this$0, Button button) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      FixedWingPitchControl.setAndSave(!FixedWingPitchControl.isInverted());
      button.setMessage(this$0.invertLabel());
   }

   private static final void init$lambda$8(VehicleSettingsScreen this$0, Button it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      this$0.onClose();
   }

   @EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
         public static final class VehicleSettingsMenuSubscriber {
      @NotNull
      public static final VehicleSettingsScreen.VehicleSettingsMenuSubscriber INSTANCE = new VehicleSettingsScreen.VehicleSettingsMenuSubscriber();

      private VehicleSettingsMenuSubscriber() {
      }

      @SubscribeEvent
      public final void onVehicleSettingsMenuInit(@NotNull Post event) {
         Intrinsics.checkNotNullParameter(event, "event");
         Screen placement = event.getScreen();
         OptionsScreen var10000 = placement instanceof OptionsScreen ? (OptionsScreen)placement : null;
         if ((placement instanceof OptionsScreen ? (OptionsScreen)placement : null) != null) {
            OptionsScreen screen = var10000;
            List var25 = event.getListenersList();
            Intrinsics.checkNotNullExpressionValue(var25, "getListenersList(...)");
            Iterable $this$filterIsInstance$iv = var25;
            int $i$f$filterIsInstance = 0;
            var destination$iv$iv = new ArrayList();
            int $i$f$filterIsInstanceTo = 0;

            for (Object element$iv$iv : $this$filterIsInstance$iv) {
               if (element$iv$iv instanceof AbstractWidget) {
                  destination$iv$iv.add(element$iv$iv);
               }
            }

            List widgets = (List)destination$iv$iv;
            Iterable var20 = widgets;
            int var16 = screen.height;
            int var15 = screen.width;
            VehicleSettingsMenuLayout var14 = VehicleSettingsMenuLayout.INSTANCE;
            int $i$f$map = 0;
            var destination$iv$ivx = new ArrayList(CollectionsKt.collectionSizeOrDefault(var20, 10));
            int $i$f$mapTo = 0;

            for (Object item$iv$iv : var20) {
               AbstractWidget it = (AbstractWidget)item$iv$iv;
               int $i$a$_map_VehicleSettingsScreen$VehicleSettingsMenuSubscriber$onVehicleSettingsMenuInit$placement$1 = 0;
               destination$iv$ivx.add(new VehicleSettingsMenuLayout.Box(it.getX(), it.getY(), it.getWidth(), it.getHeight()));
            }

            List var17 = (List)destination$iv$ivx;
            VehicleSettingsMenuLayout.Placement placementx = var14.place(var15, var16, var17);
            if (!placementx.getProblems().isEmpty()) {
               Mod.LOGGER
                  .error(
                     "Vehicle Settings button on the Options screen ({}x{}): {}",
                     screen.width,
                     screen.height,
                     CollectionsKt.joinToString$default(placementx.getProblems(), "; ", null, null, 0, null, null, 62, null)
                  );
            }

            VehicleSettingsMenuLayout.Box box = placementx.getBox();
            event.addListener(
               (GuiEventListener)Button.builder(
                     (Component)Component.literal("Vehicle Settings..."),
                     VehicleSettingsScreen._a0 -> VehicleSettingsMenuSubscriber.onVehicleSettingsMenuInit$lambda$1(screen, _a0)
                  )
                  .bounds(box.getX(), box.getY(), box.getWidth(), box.getHeight())
                  .build()
            );
         }
      }

      private static final void onVehicleSettingsMenuInit$lambda$1(OptionsScreen $screen, Button it) {
         Intrinsics.checkNotNullParameter($screen, "$screen");
         Minecraft.getInstance().setScreen(new VehicleSettingsScreen((Screen)$screen));
      }
   }

   // $VF: synthetic class
      public class WhenMappings {
      // $VF: synthetic field
      public static final int[] $EnumSwitchMapping$0;

      static {
         int[] var0 = new int[VehicleSettingsCategory.values().length];

         try {
            var0[VehicleSettingsCategory.LAND.ordinal()] = 1;
         } catch (NoSuchFieldError var4) {
         }

         try {
            var0[VehicleSettingsCategory.PLANE.ordinal()] = 2;
         } catch (NoSuchFieldError var3) {
         }

         try {
            var0[VehicleSettingsCategory.HELICOPTER.ordinal()] = 3;
         } catch (NoSuchFieldError var2) {
         }

         $EnumSwitchMapping$0 = var0;
      }
   }
}
