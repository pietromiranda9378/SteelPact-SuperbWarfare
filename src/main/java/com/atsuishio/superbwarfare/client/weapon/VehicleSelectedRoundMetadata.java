package com.atsuishio.superbwarfare.client.weapon;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleSelectedRoundMetadata {
   @NotNull
   public static final VehicleSelectedRoundMetadata INSTANCE = new VehicleSelectedRoundMetadata();

   private VehicleSelectedRoundMetadata() {
   }

   @Nullable
   public final String designationKey(@Nullable JsonObject selectedOverride, @Nullable String baseWeaponName) {
      if (selectedOverride != null) {
         JsonElement var10000 = selectedOverride.get("Name");
         if (var10000 != null) {
            JsonElement value = var10000;
            if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isString()) {
               String var7 = value.getAsString();
               Intrinsics.checkNotNullExpressionValue(var7, "getAsString(...)");
               String var4 = StringsKt.trim(var7).toString();
               int $i$a$_takeIf_VehicleSelectedRoundMetadata$designationKey$1 = 0;
               return var4.length() > 0 && !Intrinsics.areEqual(var4, baseWeaponName != null ? StringsKt.trim(baseWeaponName).toString() : null) ? var4 : null;
            }

            return null;
         }
      }

      return null;
   }

   @Nullable
   public final String separateDesignation(@Nullable String localizedDesignation, @Nullable String localizedType) {
      if (localizedDesignation != null) {
         String var10000 = StringsKt.trim(localizedDesignation).toString();
         if (var10000 != null) {
            String var6 = var10000;
            int $i$a$_takeIf_VehicleSelectedRoundMetadata$separateDesignation$designation$1 = 0;
            var10000 = var6.length() > 0 ? var6 : null;
            if (var10000 != null) {
               String designation = var10000;
               if (localizedType != null) {
                  var10000 = StringsKt.trim(localizedType).toString();
                  if (var10000 != null) {
                     String it = var10000;
                     int $i$a$_takeIf_VehicleSelectedRoundMetadata$separateDesignation$type$1 = 0;
                     var10000 = it.length() > 0 ? it : null;
                     if (var10000 != null) {
                        String type = var10000;
                        if (StringsKt.equals(designation, type, true)) {
                           return null;
                        }

                        String suffix = " " + type;
                        if (StringsKt.endsWith(designation, suffix, true)) {
                           var6 = StringsKt.trim(StringsKt.dropLast(designation, suffix.length())).toString();
                           $i$a$_takeIf_VehicleSelectedRoundMetadata$separateDesignation$designation$1 = 0;
                           var10000 = var6.length() > 0 ? var6 : null;
                        } else {
                           var10000 = designation;
                        }

                        return var10000;
                     }
                  }
               }

               return designation;
            }
         }
      }

      return null;
   }
}
