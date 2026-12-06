package com.atsuishio.superbwarfare.client.screens;

import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.util.Locale;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.ScreenEvent.Init.Post;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.LoadingModList;
import net.minecraftforge.fml.loading.moddiscovery.ModFileInfo;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@OnlyIn(Dist.CLIENT)
public final class SnapshotWarningScreen extends Screen {
   @NotNull
   public static final SnapshotWarningScreen.Companion Companion = new SnapshotWarningScreen.Companion(null);
   @NotNull
   private final Screen lastScreen;
   @NotNull
   private MultiLineLabel message;
   private int freezeTicks;
   @Nullable
   private AbstractButton button;
   private static boolean firstTimeStart;

   public SnapshotWarningScreen(@NotNull Screen lastScreen) {
      super((Component)Component.translatable("warning.superbwarfare.title.snapshot").withStyle(ChatFormatting.BOLD));
      Intrinsics.checkNotNullParameter(lastScreen, "lastScreen");
      this.lastScreen = lastScreen;
      MultiLineLabel var10001 = MultiLineLabel.EMPTY;
      Intrinsics.checkNotNullExpressionValue(MultiLineLabel.EMPTY, "EMPTY");
      this.message = var10001;
      this.freezeTicks = 100;
   }

   @NotNull
   public final Screen getLastScreen() {
      return this.lastScreen;
   }

   public final void initButtons(int yOffset) {
      this.button = this.createProceedButton(yOffset);
      AbstractButton var10001 = this.button;
      Intrinsics.checkNotNull(this.button);
      this.addRenderableWidget(var10001);
      if (this.button != null) {
         this.button.active = false;
      }
   }

   protected void init() {
      super.init();
      this.message = MultiLineLabel.create(super.font, (FormattedText)Component.translatable("warning.superbwarfare.content.snapshot"), super.width - 100);
      int i = (this.message.getLineCount() + 1) * 18;
      this.initButtons(i);
   }

   public void tick() {
      super.tick();
      if (this.button != null) {
         this.button.setMessage((Component)Component.translatable("gui.proceed").append(" (" + this.freezeTicks / 20 + "s)"));
      }

      if (this.freezeTicks > 0) {
         this.freezeTicks += -1;
      } else if (this.button != null) {
         this.button.active = true;
      }
   }

   private final AbstractButton createProceedButton(int yOffset) {
      Button var10000 = Button.builder(
            (Component)Component.translatable("gui.proceed").append(" (" + this.freezeTicks / 20 + "s)"), _a0 -> SnapshotWarningScreen.createProceedButton$lambda$0(this, _a0)
         )
         .bounds(super.width / 2 - 75, 100 + yOffset, 150, 20)
         .build();
      Intrinsics.checkNotNullExpressionValue(var10000, "build(...)");
      return (AbstractButton)var10000;
   }

   public void render(@NotNull GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
      Intrinsics.checkNotNullParameter(pGuiGraphics, "pGuiGraphics");
      this.renderBackground(pGuiGraphics);
      pGuiGraphics.drawString(super.font, super.title, (super.width - super.font.width((FormattedText)super.title)) / 2, 30, 16777215);
      int i = super.width / 2 - this.message.getWidth() / 2;
      this.message.renderLeftAligned(pGuiGraphics, i, 70, 18, 16777215);
      super.render(pGuiGraphics, pMouseX, pMouseY, pPartialTick);
   }

   public void onClose() {
      MinecraftUtil.getMc().setScreen(this.lastScreen);
   }

   private static final void createProceedButton$lambda$0(SnapshotWarningScreen this$0, Button it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      MinecraftUtil.getMc().setScreen(this$0.lastScreen);
   }

   @EventBusSubscriber(Dist.CLIENT)
      public static final class Companion {
      private Companion() {
      }

      public final boolean getFirstTimeStart() {
         return SnapshotWarningScreen.firstTimeStart;
      }

      public final void setFirstTimeStart(boolean var1) {
         SnapshotWarningScreen.firstTimeStart = var1;
      }

      @SubscribeEvent(priority = EventPriority.HIGH)
      public static void __sub_onTitleScreenOpen_1(@NotNull Post event) {
         Companion.onTitleScreenOpen(event);
      }

      public final void onTitleScreenOpen(@NotNull Post event) {
         Intrinsics.checkNotNullParameter(event, "event");
         if (FMLEnvironment.production) {
            if (!this.getFirstTimeStart() && event.getScreen() instanceof TitleScreen) {
               DefaultArtifactVersion var10000 = this.getVersion();
               if (var10000 != null) {
                  DefaultArtifactVersion version = var10000;
                  String var3 = version.toString();
                  Intrinsics.checkNotNullExpressionValue(var3, "toString(...)");
                  String var4 = var3.toLowerCase(Locale.ROOT);
                  Intrinsics.checkNotNullExpressionValue(var4, "toLowerCase(...)");
                  if (StringsKt.contains(var4, "snapshot", false)) {
                     Minecraft var5 = MinecraftUtil.getMc();
                     Screen var10003 = event.getScreen();
                     Intrinsics.checkNotNullExpressionValue(var10003, "getScreen(...)");
                     var5.setScreen(new SnapshotWarningScreen(var10003));
                     this.setFirstTimeStart(true);
                  }
               }
            }
         }
      }

      @Nullable
      public final DefaultArtifactVersion getVersion() {
         ModFileInfo var10000 = LoadingModList.get().getModFileById("superbwarfare");
         if (var10000 == null) {
            return null;
         } else {
            ModFileInfo modFile = var10000;
            return new DefaultArtifactVersion(modFile.versionString());
         }
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
