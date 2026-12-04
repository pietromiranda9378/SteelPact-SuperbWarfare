package com.atsuishio.superbwarfare.client.screens

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.api.vehicle.VehicleSettingsCategory
import com.atsuishio.superbwarfare.client.camera.FixedWingDynamicCamera
import com.atsuishio.superbwarfare.client.input.FixedWingJoystickSensitivity
import com.atsuishio.superbwarfare.client.input.FixedWingPitchControl
import com.atsuishio.superbwarfare.client.input.VehicleSettings
import com.atsuishio.superbwarfare.client.screens.VehicleSettingsMenuLayout.Box
import java.util.ArrayList
import java.util.Arrays
import java.util.Locale
import kotlin.jvm.functions.Function1
import kotlin.math.MathKt
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.GuiGraphics
import net.minecraft.client.gui.components.AbstractSliderButton
import net.minecraft.client.gui.components.AbstractWidget
import net.minecraft.client.gui.components.Button
import net.minecraft.client.gui.components.Tooltip
import net.minecraft.client.gui.components.events.GuiEventListener
import net.minecraft.client.gui.screens.OptionsScreen
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.CommonComponents
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.FormattedText
import net.minecraft.network.chat.MutableComponent
import net.minecraft.util.FormattedCharSequence
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.ScreenEvent.Init.Post
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber

public class VehicleSettingsScreen(parent: Screen) : Screen(Component.literal("Vehicle Settings") as Component) {
   private final val parent: Screen
   private final var panel: List<FormattedCharSequence>
   private final var seenRevision: Int

   init {
      this.parent = parent
      this.panel = CollectionsKt.emptyList()
      this.seenRevision = -1
   }

   protected open fun init() {
      VehicleSettings.INSTANCE.initialize()
      this.seenRevision = VehicleSettings.INSTANCE.getRevision()
      val status: VehicleSettings.Status = VehicleSettings.INSTANCE.getStatus()
      val ready: Boolean = status is VehicleSettings.Status.Ready
      val var10001: java.util.List
      if (status is VehicleSettings.Status.Obsolete) {
         var10001 = this.font
            .split(
               Component.literal(
                  "${CollectionsKt.joinToString$default(
                     (status as VehicleSettings.Status.Obsolete).getFiles(), "\n", null, null, 0, null, VehicleSettingsScreen::init$lambda$0, 30, null
                  )}\nVehicle sound levels are NOT applied until this is done."
               ) as FormattedText,
               this.width - 32
            )
      } else if (status is VehicleSettings.Status.ReadError) {
         var10001 = this.font
            .split(
               Component.literal("${(status as VehicleSettings.Status.ReadError).getMessage()}\nVehicle sound levels are NOT applied.") as FormattedText,
               this.width - 32
            )
      } else {
         var10001 = CollectionsKt.emptyList()
      }

      this.panel = var10001
      val layout: VehicleSettingsScreenLayout.Layout = VehicleSettingsScreenLayout.INSTANCE.place(this.width, this.height, this.panel.size(), ready)
      var var10000: VehicleSettingsMenuLayout.Box = layout.getAction()
      if (var10000 != null) {
         if (status is VehicleSettings.Status.Obsolete) {
            val var21: Button = this.addRenderableWidget(
               Button.builder(
                     Component.literal("Discard old files and start from default sound levels") as Component, VehicleSettingsScreen::init$lambda$3$lambda$1
                  )
                  .bounds(var10000.getX(), var10000.getY(), var10000.getWidth(), var10000.getHeight())
                  .tooltip(
                     Tooltip.create(
                        Component.literal("Renames each old file to <name>.discarded and creates berts_vehicle_pack_vehicle_settings.json.") as Component
                     )
                  )
                  .build() as GuiEventListener
            ) as Button
         } else {
            val var22: Button = this.addRenderableWidget(
               Button.builder(Component.literal("Retry reading settings") as Component, VehicleSettingsScreen::init$lambda$3$lambda$2)
                  .bounds(var10000.getX(), var10000.getY(), var10000.getWidth(), var10000.getHeight())
                  .build() as GuiEventListener
            ) as Button
         }
      }

      if (ready) {
         val done: java.util.Iterator = (VehicleSettingsCategory.getEntries() as java.lang.Iterable).iterator()
         var var5: Int = 0

         while (done.hasNext()) {
            val var14: Int = var5++
            val var16: VehicleSettingsCategory = done.next() as VehicleSettingsCategory
            var var24: java.lang.String
            switch (VehicleSettingsScreen.WhenMappings.$EnumSwitchMapping$0[category.ordinal()]) {
               case 1:
                  var24 = "Land"
                  break
               case 2:
                  var24 = "Plane"
                  break
               case 3:
                  var24 = "Helicopter"
                  break
               default:
                  throw NoWhenBranchMatchedException()
            }

            val invert: Pair = layout.getLevels().get(var14)
            val camera: VehicleSettingsMenuLayout.Box = invert.component1() as VehicleSettingsMenuLayout.Box
            val firing: VehicleSettingsMenuLayout.Box = invert.component2() as VehicleSettingsMenuLayout.Box
            this.addRenderableWidget(
               (
                  LevelSlider(
                     camera.getX(),
                     camera.getY(),
                     camera.getWidth(),
                     "$var24 Engine",
                     VehicleSettings.INSTANCE.engineVolume(var16),
                     VehicleSettingsScreen::init$lambda$4
                  )
               ) as GuiEventListener
            )
            this.addRenderableWidget(
               (
                  LevelSlider(
                     firing.getX(),
                     firing.getY(),
                     firing.getWidth(),
                     "$var24 Firing",
                     VehicleSettings.INSTANCE.firingVolume(var16),
                     VehicleSettingsScreen::init$lambda$5
                  )
               ) as GuiEventListener
            )
         }

         var10000 = layout.getEffects()
         (this.addRenderableWidget(
               (
                  LevelSlider(
                     var10000.getX(),
                     var10000.getY(),
                     var10000.getWidth(),
                     "Aircraft Effects",
                     VehicleSettings.INSTANCE.aircraftEffectsVolume(),
                     (Function1<java.lang.Float, Unit>(VehicleSettings.INSTANCE) {
                        {
                           super(1, receiver, VehicleSettings::class.java, "setAircraftEffectsVolume", "setAircraftEffectsVolume(F)V", 0)
                        }

                        public final void invoke(float p0) {
                           (this.receiver as VehicleSettings).setAircraftEffectsVolume(p0)
                        }
                     }) as (java.lang.Float?) -> Unit
                  )
               ) as GuiEventListener
            ) as LevelSlider)
            .setTooltip(
               Tooltip.create(
                  Component.literal("Planes and helicopters: sonic boom, flare release, touchdown, lock tones, crash, dive siren, flyby.") as Component
               )
            )
      }

      val var26: Triple = layout.getPlane()
      if (var26 != null) {
         val var18: VehicleSettingsMenuLayout.Box = var26.component1() as VehicleSettingsMenuLayout.Box
         val var19: VehicleSettingsMenuLayout.Box = var26.component2() as VehicleSettingsMenuLayout.Box
         val var20: VehicleSettingsMenuLayout.Box = var26.component3() as VehicleSettingsMenuLayout.Box
         this.addRenderableWidget(this.planeSlider(var18, false) as GuiEventListener)
         this.addRenderableWidget(
            Button.builder(this.invertLabel(), VehicleSettingsScreen::init$lambda$7$lambda$6)
               .bounds(var19.getX(), var19.getY(), var19.getWidth(), var19.getHeight())
               .build() as GuiEventListener
         )
         val var27: AbstractWidget = this.addRenderableWidget(this.planeSlider(var20, true) as GuiEventListener) as AbstractWidget
      }

      val var13: VehicleSettingsMenuLayout.Box = layout.getDone()
      this.addRenderableWidget(
         Button.builder(CommonComponents.GUI_DONE, VehicleSettingsScreen::init$lambda$8)
            .bounds(var13.getX(), var13.getY(), var13.getWidth(), var13.getHeight())
            .build() as GuiEventListener
      )
   }

   private fun invertLabel(): Component {
      val var10000: MutableComponent = Component.literal("Plane: invert pointing pitch: ${if (FixedWingPitchControl.isInverted()) "ON" else "OFF"}")
      return var10000 as Component
   }

   private fun planeSlider(box: Box, camera: Boolean): AbstractWidget {
      return (
         AbstractSliderButton(
            camera,
            box.getX(),
            box.getY(),
            box.getWidth(),
            box.getHeight(),
            Component.empty(),
            if (camera) FixedWingDynamicCamera.getStrength() else (FixedWingJoystickSensitivity.get() - 0.1) / 1.9
         ) {
            {
               super(
                  `$super_call_param$1`,
                  `$super_call_param$2`,
                  `$super_call_param$3`,
                  `$super_call_param$4`,
                  `$super_call_param$5` as Component,
                  `$super_call_param$6`
               )
               this.$camera = `$camera`
               this.updateMessage()
            }

            protected void updateMessage() {
               val var10001: MutableComponent
               if (this.$camera) {
                  var10001 = Component.literal("Plane: dynamic camera: ${MathKt.roundToInt(super.value * 100.toDouble())}%")
               } else {
                  val var1: Locale = Locale.ROOT
                  val var3: Array<Any> = new Object[]{0.1 + super.value * 1.9}
                  val var4: java.lang.String = java.lang.String.format(var1, "%.2f", Arrays.copyOf(var3, var3.length))
                  var10001 = Component.literal("Plane: joystick sensitivity: $var4")
               }

               this.setMessage(var10001 as Component)
            }

            protected void applyValue() {
               if (this.$camera) {
                  FixedWingDynamicCamera.setStrength(MathKt.roundToInt.toDouble()(super.value * 100.toDouble()) / 100.0)
               } else {
                  FixedWingJoystickSensitivity.setAndSave(0.1 + super.value * 1.9)
               }
            }
         }
      ) as AbstractWidget
   }

   public open fun render(graphics: GuiGraphics, mouseX: Int, mouseY: Int, partialTick: Float) {
      if (this.seenRevision != VehicleSettings.INSTANCE.getRevision()) {
         this.rebuildWidgets()
      }

      this.renderBackground(graphics)
      graphics.drawCenteredString(this.font, this.title, this.width / 2, 15, 16777215)
      var y: Int = VehicleSettingsScreenLayout.INSTANCE.top(this.height)

      for (FormattedCharSequence line : this.panel) {
         graphics.drawCenteredString(this.font, line, this.width / 2, y, 16733525)
         y += 10
      }

      val var10000: java.lang.String = VehicleSettings.INSTANCE.getSaveFailure()
      if (var10000 != null) {
         graphics.drawCenteredString(this.font, this.font.plainSubstrByWidth(var10000, this.width - 16), this.width / 2, this.height - 38, 16733525)
      }

      super.render(graphics, mouseX, mouseY, partialTick)
   }

   public open fun removed() {
      VehicleSettings.INSTANCE.saveLevelsIfChanged()
   }

   public open fun onClose() {
      if (this.minecraft != null) {
         this.minecraft.setScreen(this.parent)
      }
   }

   @JvmStatic
   fun `init$lambda$0`(it: VehicleSettings.ObsoleteFile): java.lang.CharSequence {
      return "config/${it.getName()}: ${it.getLabel()}, not read"
   }

   @JvmStatic
   fun `init$lambda$3$lambda$1`(`this$0`: VehicleSettingsScreen, it: Button) {
      VehicleSettings.INSTANCE.discardObsoleteFiles()
      `this$0`.rebuildWidgets()
   }

   @JvmStatic
   fun `init$lambda$3$lambda$2`(`this$0`: VehicleSettingsScreen, it: Button) {
      VehicleSettings.INSTANCE.retry()
      `this$0`.rebuildWidgets()
   }

   @JvmStatic
   fun `init$lambda$4`(`$category`: VehicleSettingsCategory, it: Float): Unit {
      VehicleSettings.INSTANCE.setEngineVolume(`$category`, it)
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `init$lambda$5`(`$category`: VehicleSettingsCategory, it: Float): Unit {
      VehicleSettings.INSTANCE.setFiringVolume(`$category`, it)
      return Unit.INSTANCE
   }

   @JvmStatic
   fun `init$lambda$7$lambda$6`(`this$0`: VehicleSettingsScreen, button: Button) {
      FixedWingPitchControl.setAndSave(!FixedWingPitchControl.isInverted())
      button.setMessage(`this$0`.invertLabel())
   }

   @JvmStatic
   fun `init$lambda$8`(`this$0`: VehicleSettingsScreen, it: Button) {
      `this$0`.onClose()
   }

   @EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
      public object VehicleSettingsMenuSubscriber {
      @SubscribeEvent
      public fun onVehicleSettingsMenuInit(event: Post) {
         val placement: Screen = event.getScreen()
         val var10000: OptionsScreen = placement as? OptionsScreen
         if ((placement as? OptionsScreen) != null) {
            val var25: java.util.List = event.getListenersList()
            val var18: java.lang.Iterable = var25
            val `$this$mapTo$iv$iv`: java.util.Collection = ArrayList()

            for (Object element$iv$iv : $this$filterIsInstance$iv) {
               if (`element$iv$iv` is AbstractWidget) {
                  `$this$mapTo$iv$iv`.add(`element$iv$iv`)
               }
            }

            val var20: java.lang.Iterable = `$this$mapTo$iv$iv` as java.util.List
            val var16: Int = var10000.height
            val var15: Int = var10000.width
            val var14: VehicleSettingsMenuLayout = VehicleSettingsMenuLayout.INSTANCE
            val `destination$iv$ivx`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(var20, 10))

            for (Object item$iv$iv : var20) {
               `destination$iv$ivx`.add(
                  VehicleSettingsMenuLayout.Box(
                     (`item$iv$iv` as AbstractWidget).getX(),
                     (`item$iv$iv` as AbstractWidget).getY(),
                     (`item$iv$iv` as AbstractWidget).getWidth(),
                     (`item$iv$iv` as AbstractWidget).getHeight()
                  )
               )
            }

            val var19: VehicleSettingsMenuLayout.Placement = var14.place(var15, var16, `destination$iv$ivx` as MutableList<VehicleSettingsMenuLayout.Box>)
            if (!var19.getProblems().isEmpty()) {
               Mod.LOGGER
                  .error(
                     "Vehicle Settings button on the Options screen ({}x{}): {}",
                     var10000.width,
                     var10000.height,
                     CollectionsKt.joinToString$default(var19.getProblems(), "; ", null, null, 0, null, null, 62, null)
                  )
            }

            val var21: VehicleSettingsMenuLayout.Box = var19.getBox()
            event.addListener(
               Button.builder(
                     Component.literal("Vehicle Settings...") as Component,
                     VehicleSettingsScreen.VehicleSettingsMenuSubscriber::onVehicleSettingsMenuInit$lambda$1
                  )
                  .bounds(var21.getX(), var21.getY(), var21.getWidth(), var21.getHeight())
                  .build() as GuiEventListener
            )
         }
      }

      @JvmStatic
      fun `onVehicleSettingsMenuInit$lambda$1`(`$screen`: OptionsScreen, it: Button) {
         Minecraft.getInstance().setScreen(VehicleSettingsScreen(`$screen` as Screen))
      }
   }
}
