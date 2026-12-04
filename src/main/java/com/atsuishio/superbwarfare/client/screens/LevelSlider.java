package com.atsuishio.superbwarfare.client.screens;

import kotlin.Unit;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.math.MathKt;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.NotNull;

final class LevelSlider extends AbstractSliderButton {
   @NotNull
   private final String label;
   @NotNull
   private final Function1<Float, Unit> apply;

   public LevelSlider(int x, int y, int width, @NotNull String label, float initial, @NotNull Function1<? super Float, Unit> apply) {
      super(x, y, width, 20, (Component)Component.empty(), initial / 2.0F);
      Intrinsics.checkNotNullParameter(label, "label");
      Intrinsics.checkNotNullParameter(apply, "apply");
      this.label = label;
      this.apply = (Function1<Float,Unit>)(Object)(Function1<Float,Unit>)(Object)(apply);
      this.updateMessage();
   }

   private final float level() {
      return MathKt.roundToInt(super.value * 2.0F * 20) / 20.0F;
   }

   protected void updateMessage() {
      this.setMessage((Component)Component.literal(this.label + ": " + MathKt.roundToInt(this.level() * 100) + "%"));
   }

   protected void applyValue() {
      this.apply.invoke(this.level());
   }
}
