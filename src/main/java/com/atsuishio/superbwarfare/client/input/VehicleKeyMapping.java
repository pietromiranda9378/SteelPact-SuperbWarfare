package com.atsuishio.superbwarfare.client.input;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import com.mojang.blaze3d.platform.InputConstants.Type;
import kotlin.jvm.JvmOverloads;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.settings.IKeyConflictContext;
import net.minecraftforge.client.settings.KeyModifier;
import org.jetbrains.annotations.NotNull;

public final class VehicleKeyMapping extends KeyMapping {
   @NotNull
   private final IKeyConflictContext inputContext;

   @JvmOverloads
   public VehicleKeyMapping(
      @NotNull String description,
      @NotNull KeyModifier modifier,
      @NotNull Type type,
      int defaultKey,
      @NotNull String category,
      @NotNull IKeyConflictContext inputContext
   ) {
      super(description, inputContext, modifier, type, defaultKey, category);
      Intrinsics.checkNotNullParameter(description, "description");
      Intrinsics.checkNotNullParameter(modifier, "modifier");
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(category, "category");
      Intrinsics.checkNotNullParameter(inputContext, "inputContext");
      this.inputContext = inputContext;
   }

   // $VF: synthetic method
   public VehicleKeyMapping(String var1, KeyModifier var2, Type var3, int var4, String var5, IKeyConflictContext var6, int var7, DefaultConstructorMarker var8) {
      if ((var7 & 32) != 0) {
         var6 = VehicleKeyConflictContext.INSTANCE;
      }

      this(var1, var2, var3, var4, var5, var6);
   }

   private final boolean modifierIsActive() {
      return this.getKeyModifier() == KeyModifier.NONE || this.getKeyModifier().isActive(this.inputContext);
   }

   public boolean isActiveAndMatches(@NotNull Key keyCode) {
      Intrinsics.checkNotNullParameter(keyCode, "keyCode");
      return !Intrinsics.areEqual(keyCode, InputConstants.UNKNOWN)
         && Intrinsics.areEqual(keyCode, this.getKey())
         && this.inputContext.isActive()
         && this.modifierIsActive();
   }

   public boolean isConflictContextAndModifierActive() {
      return this.inputContext.isActive() && this.modifierIsActive();
   }

   public final boolean claims(@NotNull Key keyCode) {
      Intrinsics.checkNotNullParameter(keyCode, "keyCode");
      return this.isActiveAndMatches(keyCode);
   }

   @JvmOverloads
   public VehicleKeyMapping(@NotNull String description, @NotNull KeyModifier modifier, @NotNull Type type, int defaultKey, @NotNull String category) {
      this(description, modifier, type, defaultKey, category, null, 32, null);
      Intrinsics.checkNotNullParameter(description, "description");
      Intrinsics.checkNotNullParameter(modifier, "modifier");
      Intrinsics.checkNotNullParameter(type, "type");
      Intrinsics.checkNotNullParameter(category, "category");
   }
}
