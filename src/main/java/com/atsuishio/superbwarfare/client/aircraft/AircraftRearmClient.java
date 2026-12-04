package com.atsuishio.superbwarfare.client.aircraft;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Arrays;
import java.util.Locale;
import java.util.UUID;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.RangesKt;
import kotlin.text.StringsKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftRearmClient {
   @NotNull
   public static final AircraftRearmClient INSTANCE = new AircraftRearmClient();
   @Nullable
   private static AircraftRearmClient.HudState state;

   private AircraftRearmClient() {
   }

   @JvmStatic
   public static final void receive(@NotNull JsonObject json) {
      Intrinsics.checkNotNullParameter(json, "json");
      JsonObject var10000 = json.getAsJsonObject("Rearm");
      if (var10000 != null) {
         JsonObject rearm = var10000;
         AircraftRearmClient var4 = INSTANCE;

         Object $this$receive_u24lambda_u240;
         try {
            int $i$a$-runCatching-AircraftRearmClient$receive$id$1 = 0;
            $this$receive_u24lambda_u240 = Result.constructor-impl(UUID.fromString(json.get("Vehicle").getAsString()));
         } catch (Throwable var9) {
            $this$receive_u24lambda_u240 = Result.constructor-impl(ResultKt.createFailure(var9));
         }

         UUID var11 = (UUID)(Result.isFailure-impl($this$receive_u24lambda_u240) ? null : $this$receive_u24lambda_u240);
         if (var11 != null) {
            UUID id = var11;
            JsonElement var12 = json.get("EntityId");
            if (var12 != null) {
               JsonElement var10 = var12;
               int $i$a$-takeIf-AircraftRearmClient$receive$entityId$1 = 0;
               JsonElement var13 = var10.isJsonPrimitive() && var10.getAsJsonPrimitive().isNumber() ? var10 : null;
               if (var13 != null) {
                  int entityId = var13.getAsInt();
                  AircraftRearmClient.HudState var14 = new AircraftRearmClient.HudState;
                  JsonElement var10004 = rearm.get("ShowPrompt");
                  boolean var15 = var10004 != null ? var10004.getAsBoolean() : false;
                  JsonElement var10005 = rearm.get("Active");
                  boolean var16 = var10005 != null ? var10005.getAsBoolean() : false;
                  JsonElement var10006 = rearm.get("Partial");
                  boolean var17 = var10006 != null ? var10006.getAsBoolean() : false;
                  JsonElement var10007 = rearm.get("TicksLeft");
                  int var18 = var10007 != null ? var10007.getAsInt() : 0;
                  JsonElement var10008 = rearm.get("TotalTicks");
                  int var19 = RangesKt.coerceAtLeast(var10008 != null ? var10008.getAsInt() : 300, 1);
                  JsonElement var10009 = rearm.get("PartialPending");
                  boolean var20 = var10009 != null ? var10009.getAsBoolean() : false;
                  JsonElement var10010 = rearm.get("Notice");
                  String var21 = var10010 != null ? var10010.getAsString() : null;
                  if (var21 == null) {
                     var21 = "";
                  }

                  JsonElement var10011 = rearm.get("Missing");
                  String var22 = var10011 != null ? var10011.getAsString() : null;
                  if (var22 == null) {
                     var22 = "";
                  }

                  var14./* $VF: Unable to resugar constructor */<init>(
                     id, entityId, var15, var16, var17, var18, var19, var20, var21, var22, System.currentTimeMillis()
                  );
                  state = var14;
                  return;
               }
            }
         }
      }
   }

   @JvmStatic
   public static final void clear() {
      state = null;
   }

   @JvmStatic
   public static final void renderHud(@NotNull GuiGraphics graphics, @NotNull VehicleEntity vehicle, int width, int height) {
      Intrinsics.checkNotNullParameter(graphics, "graphics");
      Intrinsics.checkNotNullParameter(vehicle, "vehicle");
      if (state != null) {
         AircraftRearmClient.HudState current = state;
         if (Intrinsics.areEqual(current.getVehicleId(), vehicle.getUUID()) && current.getEntityId() == vehicle.getId()) {
            Minecraft mc = Minecraft.getInstance();
            Font font = mc.font;
            int cx = width / 2;
            int baseY = height / 2 + 28;
            CharSequence nextY = AircraftArmamentKeys.REARM.getTranslatedKeyMessage().getString();
            Object var10000;
            if (StringsKt.isBlank(nextY)) {
               int $i$a$-ifBlank-AircraftRearmClient$renderHud$keyLabel$1 = 0;
               var10000 = "F";
            } else {
               var10000 = nextY;
            }

            String keyLabel = (String)var10000;
            if (current.getActive()) {
               double sec = current.getTicksLeft() / 20.0;
               double frac = RangesKt.coerceIn(1.0 - (double)current.getTicksLeft() / current.getTotalTicks(), 0.0, 1.0);
               String title = current.getPartial() ? "PARTIAL RE-ARMING" : "RE-ARMING";
               Locale left = Locale.ROOT;
               String top = "%s  %.1fs";
               Object[] barW = new Object[]{title, sec};
               var10000 = String.format(left, top, Arrays.copyOf(barW, barW.length));
               Intrinsics.checkNotNullExpressionValue(var10000, "format(...)");
               String label = (String)var10000;
               int boxW = Math.max(164, font.width(label) + 20);
               int leftx = cx - boxW / 2;
               int barWx = boxW - 16;
               graphics.fill(leftx, baseY, leftx + boxW, baseY + 26, -1206905830);
               graphics.fill(leftx, baseY, leftx + boxW, baseY + 1, -1723308);
               graphics.fill(leftx, baseY + 25, leftx + boxW, baseY + 26, 1726329940);
               graphics.drawCenteredString(font, label, cx, baseY + 4, -8054);
               int barX = leftx + 8;
               int barY = baseY + 16;
               graphics.fill(barX, barY, barX + barWx, barY + 5, -1725551562);
               int fillW = RangesKt.coerceIn((int)(barWx * frac), 0, barWx);
               int fillColor = current.getPartial() ? -1726148 : -10038918;
               if (fillW > 0) {
                  graphics.fill(barX, barY, barX + fillW, barY + 5, fillColor);
               }
            } else {
               int nextYx = baseY;
               if (current.getShowPrompt()) {
                  String prompt = "[" + keyLabel + "] Re-arm";
                  int padX = 10;
                  int pw = font.width(prompt) + padX * 2;
                  int left = cx - pw / 2;
                  graphics.fill(left, baseY, left + pw, baseY + 15, -1441786854);
                  graphics.fill(left, baseY, left + pw, baseY + 1, -1723308);
                  graphics.fill(left, baseY + 14, left + pw, baseY + 15, 1726329940);
                  graphics.drawCenteredString(font, prompt, cx, baseY + 3, -8320);
                  nextYx = baseY + 19;
               }

               if (current.getPartialPending()) {
                  if (!StringsKt.isBlank(current.getMissing())) {
                     var10000 = INSTANCE;
                     Intrinsics.checkNotNull(font);
                     String missingClip = var10000.clipText(font, current.getMissing(), width - 32);
                     INSTANCE.drawNoticePill(graphics, font, missingClip, cx, nextYx, -20364);
                     nextYx += 15;
                  }

                  String partialMsg = "Partial re-arm possible. Press [" + keyLabel + "] again to partially load your munitions.";
                  var10000 = INSTANCE;
                  Intrinsics.checkNotNull(font);
                  var10000.drawNoticePill(graphics, font, INSTANCE.clipText(font, partialMsg, width - 24), cx, nextYx, -6785);
               } else if (!StringsKt.isBlank(current.getNotice())) {
                  long ageMs = System.currentTimeMillis() - current.getReceivedMs();
                  if (ageMs < 7000L) {
                     int color = !StringsKt.startsWith$default(current.getNotice(), "Re-arm complete", false, 2, null)
                           && !StringsKt.startsWith$default(current.getNotice(), "Partial re-arm complete", false, 2, null)
                        ? (StringsKt.startsWith$default(current.getNotice(), "Re-arm cancelled", false, 2, null) ? -30080 : -13960)
                        : -8656756;
                     var10000 = INSTANCE;
                     Intrinsics.checkNotNull(font);
                     var10000.drawNoticePill(graphics, font, INSTANCE.clipText(font, current.getNotice(), width - 24), cx, nextYx, color);
                  }
               }
            }
         }
      }
   }

   private final void drawNoticePill(GuiGraphics graphics, Font font, String text, int cx, int y, int color) {
      int w = font.width(text) + 14;
      int left = cx - w / 2;
      graphics.fill(left, y, left + w, y + 13, -1726999526);
      graphics.drawCenteredString(font, text, cx, y + 2, color);
   }

   private final String clipText(Font font, String text, int maxWidth) {
      return maxWidth > 40 && font.width(text) > maxWidth ? font.plainSubstrByWidth(text, maxWidth - font.width("...")) + "..." : text;
   }

      public static final class HudState {
      @NotNull
      private final UUID vehicleId;
      private final int entityId;
      private final boolean showPrompt;
      private final boolean active;
      private final boolean partial;
      private final int ticksLeft;
      private final int totalTicks;
      private final boolean partialPending;
      @NotNull
      private final String notice;
      @NotNull
      private final String missing;
      private final long receivedMs;

      public HudState(
         @NotNull UUID vehicleId,
         int entityId,
         boolean showPrompt,
         boolean active,
         boolean partial,
         int ticksLeft,
         int totalTicks,
         boolean partialPending,
         @NotNull String notice,
         @NotNull String missing,
         long receivedMs
      ) {
         Intrinsics.checkNotNullParameter(vehicleId, "vehicleId");
         Intrinsics.checkNotNullParameter(notice, "notice");
         Intrinsics.checkNotNullParameter(missing, "missing");
         super();
         this.vehicleId = vehicleId;
         this.entityId = entityId;
         this.showPrompt = showPrompt;
         this.active = active;
         this.partial = partial;
         this.ticksLeft = ticksLeft;
         this.totalTicks = totalTicks;
         this.partialPending = partialPending;
         this.notice = notice;
         this.missing = missing;
         this.receivedMs = receivedMs;
      }

      @NotNull
      public final UUID getVehicleId() {
         return this.vehicleId;
      }

      public final int getEntityId() {
         return this.entityId;
      }

      public final boolean getShowPrompt() {
         return this.showPrompt;
      }

      public final boolean getActive() {
         return this.active;
      }

      public final boolean getPartial() {
         return this.partial;
      }

      public final int getTicksLeft() {
         return this.ticksLeft;
      }

      public final int getTotalTicks() {
         return this.totalTicks;
      }

      public final boolean getPartialPending() {
         return this.partialPending;
      }

      @NotNull
      public final String getNotice() {
         return this.notice;
      }

      @NotNull
      public final String getMissing() {
         return this.missing;
      }

      public final long getReceivedMs() {
         return this.receivedMs;
      }

      @NotNull
      public final UUID component1() {
         return this.vehicleId;
      }

      public final int component2() {
         return this.entityId;
      }

      public final boolean component3() {
         return this.showPrompt;
      }

      public final boolean component4() {
         return this.active;
      }

      public final boolean component5() {
         return this.partial;
      }

      public final int component6() {
         return this.ticksLeft;
      }

      public final int component7() {
         return this.totalTicks;
      }

      public final boolean component8() {
         return this.partialPending;
      }

      @NotNull
      public final String component9() {
         return this.notice;
      }

      @NotNull
      public final String component10() {
         return this.missing;
      }

      public final long component11() {
         return this.receivedMs;
      }

      @NotNull
      public final AircraftRearmClient.HudState copy(
         @NotNull UUID vehicleId,
         int entityId,
         boolean showPrompt,
         boolean active,
         boolean partial,
         int ticksLeft,
         int totalTicks,
         boolean partialPending,
         @NotNull String notice,
         @NotNull String missing,
         long receivedMs
      ) {
         Intrinsics.checkNotNullParameter(vehicleId, "vehicleId");
         Intrinsics.checkNotNullParameter(notice, "notice");
         Intrinsics.checkNotNullParameter(missing, "missing");
         return new AircraftRearmClient.HudState(
            vehicleId, entityId, showPrompt, active, partial, ticksLeft, totalTicks, partialPending, notice, missing, receivedMs
         );
      }

      // $VF: synthetic method
      public static AircraftRearmClient.HudState copy$default(
         AircraftRearmClient.HudState var0,
         UUID var1,
         int var2,
         boolean var3,
         boolean var4,
         boolean var5,
         int var6,
         int var7,
         boolean var8,
         String var9,
         String var10,
         long var11,
         int var13,
         Object var14
      ) {
         if ((var13 & 1) != 0) {
            var1 = var0.vehicleId;
         }

         if ((var13 & 2) != 0) {
            var2 = var0.entityId;
         }

         if ((var13 & 4) != 0) {
            var3 = var0.showPrompt;
         }

         if ((var13 & 8) != 0) {
            var4 = var0.active;
         }

         if ((var13 & 16) != 0) {
            var5 = var0.partial;
         }

         if ((var13 & 32) != 0) {
            var6 = var0.ticksLeft;
         }

         if ((var13 & 64) != 0) {
            var7 = var0.totalTicks;
         }

         if ((var13 & 128) != 0) {
            var8 = var0.partialPending;
         }

         if ((var13 & 256) != 0) {
            var9 = var0.notice;
         }

         if ((var13 & 512) != 0) {
            var10 = var0.missing;
         }

         if ((var13 & 1024) != 0) {
            var11 = var0.receivedMs;
         }

         return var0.copy(var1, var2, var3, var4, var5, var6, var7, var8, var9, var10, var11);
      }

      @NotNull
      @Override
      public String toString() {
         return "HudState(vehicleId="
            + this.vehicleId
            + ", entityId="
            + this.entityId
            + ", showPrompt="
            + this.showPrompt
            + ", active="
            + this.active
            + ", partial="
            + this.partial
            + ", ticksLeft="
            + this.ticksLeft
            + ", totalTicks="
            + this.totalTicks
            + ", partialPending="
            + this.partialPending
            + ", notice="
            + this.notice
            + ", missing="
            + this.missing
            + ", receivedMs="
            + this.receivedMs
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.vehicleId.hashCode();
         result = result * 31 + Integer.hashCode(this.entityId);
         result = result * 31 + Boolean.hashCode(this.showPrompt);
         result = result * 31 + Boolean.hashCode(this.active);
         result = result * 31 + Boolean.hashCode(this.partial);
         result = result * 31 + Integer.hashCode(this.ticksLeft);
         result = result * 31 + Integer.hashCode(this.totalTicks);
         result = result * 31 + Boolean.hashCode(this.partialPending);
         result = result * 31 + this.notice.hashCode();
         result = result * 31 + this.missing.hashCode();
         return result * 31 + Long.hashCode(this.receivedMs);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftRearmClient.HudState var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.vehicleId, var2.vehicleId)) {
            return false;
         } else if (this.entityId != var2.entityId) {
            return false;
         } else if (this.showPrompt != var2.showPrompt) {
            return false;
         } else if (this.active != var2.active) {
            return false;
         } else if (this.partial != var2.partial) {
            return false;
         } else if (this.ticksLeft != var2.ticksLeft) {
            return false;
         } else if (this.totalTicks != var2.totalTicks) {
            return false;
         } else if (this.partialPending != var2.partialPending) {
            return false;
         } else if (!Intrinsics.areEqual(this.notice, var2.notice)) {
            return false;
         } else {
            return !Intrinsics.areEqual(this.missing, var2.missing) ? false : this.receivedMs == var2.receivedMs;
         }
      }
   }
}
