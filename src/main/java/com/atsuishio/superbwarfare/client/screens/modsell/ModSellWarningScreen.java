package com.atsuishio.superbwarfare.client.screens.modsell;

import com.atsuishio.superbwarfare.config.client.EnvironmentChecksumConfig;
import com.atsuishio.superbwarfare.tools.MinecraftUtil;
import java.net.InetAddress;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.Charsets;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.multiplayer.WarningScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public final class ModSellWarningScreen extends WarningScreen {
   @NotNull
   public static final ModSellWarningScreen.Companion Companion = new ModSellWarningScreen.Companion(null);
   @NotNull
   private final Screen lastScreen;
   @NotNull
   private static final String ENVIRONMENT_CHECKSUM = Companion.generateEnvironmentHash();

   public ModSellWarningScreen(@NotNull Screen lastScreen) {
      Intrinsics.checkNotNullParameter(lastScreen, "lastScreen");
      super(
         (Component)Component.literal(TranslationRecord.INSTANCE.get(TranslationRecord.INSTANCE.getTITLE())).withStyle(ChatFormatting.BOLD),
         (Component)Component.literal(TranslationRecord.INSTANCE.get(TranslationRecord.INSTANCE.getCONTENT())),
         (Component)Component.literal(TranslationRecord.INSTANCE.get(TranslationRecord.INSTANCE.getCHECK())),
         (Component)Component.literal(TranslationRecord.INSTANCE.get(TranslationRecord.INSTANCE.getTITLE()))
            .withStyle(ChatFormatting.BOLD)
            .append("\n")
            .append((Component)Component.literal(TranslationRecord.INSTANCE.get(TranslationRecord.INSTANCE.getCONTENT())))
      );
      this.lastScreen = lastScreen;
   }

   @NotNull
   public final Screen getLastScreen() {
      return this.lastScreen;
   }

   protected void initButtons(int yOffset) {
      AbstractButton proceedButton = this.createProceedButton(yOffset);
      this.addRenderableWidget((GuiEventListener)proceedButton);
      this.addRenderableWidget(
         (GuiEventListener)Button.builder(CommonComponents.GUI_BACK, ModSellWarningScreen::initButtons$lambda$0)
            .bounds(super.width / 2 - 155 + 160, 100 + yOffset, 150, 20)
            .build()
      );
   }

   private final AbstractButton createProceedButton(int yOffset) {
      Button var10000 = Button.builder(CommonComponents.GUI_PROCEED, ModSellWarningScreen::createProceedButton$lambda$1)
         .bounds(super.width / 2 - 155, 100 + yOffset, 150, 20)
         .build();
      Intrinsics.checkNotNullExpressionValue(var10000, "build(...)");
      return (AbstractButton)var10000;
   }

   private static final void initButtons$lambda$0(ModSellWarningScreen this$0, Button it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      MinecraftUtil.getMc().setScreen(this$0.lastScreen);
   }

   private static final void createProceedButton$lambda$1(ModSellWarningScreen this$0, Button it) {
      Intrinsics.checkNotNullParameter(this$0, "this$0");
      if (this$0.stopShowing != null) {
         Checkbox var10000 = this$0.stopShowing;
         Intrinsics.checkNotNull(this$0.stopShowing);
         if (var10000.selected()) {
            EnvironmentChecksumConfig.ENVIRONMENT_CHECKSUM.set(ENVIRONMENT_CHECKSUM);
            EnvironmentChecksumConfig.ENVIRONMENT_CHECKSUM.save();
         }
      }

      MinecraftUtil.getMc().setScreen((Screen)(new JoinMultiplayerScreen(this$0.lastScreen)));
   }

      public static final class Companion {
      private Companion() {
      }

      @NotNull
      public final String getENVIRONMENT_CHECKSUM() {
         return ModSellWarningScreen.ENVIRONMENT_CHECKSUM;
      }

      @NotNull
      public final String generateEnvironmentHash() {
         String[] var2 = new String[]{
            System.getProperty("os.name"),
            System.getProperty("os.arch"),
            System.getProperty("java.vm.version"),
            System.getProperty("java.home"),
            System.getProperty("user.name"),
            this.getHostName(),
            "stupidNoPayWarningChecksum"
         };
         List environmentInfo = CollectionsKt.listOf(var2);
         return this.sha256(CollectionsKt.joinToString$default(environmentInfo, "|", null, null, 0, null, null, 62, null));
      }

      private final String getHostName() {
         try {
            String var10000 = InetAddress.getLocalHost().getHostName();
            Intrinsics.checkNotNullExpressionValue(var10000, "getHostName(...)");
            return var10000;
         } catch (Exception var2) {
            System.err.println(var2.getMessage());
            return "error";
         }
      }

      private final String sha256(String input) {
         try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] var10001 = input.getBytes(Charsets.UTF_8);
            Intrinsics.checkNotNullExpressionValue(var10001, "getBytes(...)");
            byte[] hash = digest.digest(var10001);
            String var10000 = HexFormat.of().formatHex(hash);
            Intrinsics.checkNotNullExpressionValue(var10000, "formatHex(...)");
            return var10000;
         } catch (Exception var5) {
            System.err.println(var5.getMessage());
            return "";
         }
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
