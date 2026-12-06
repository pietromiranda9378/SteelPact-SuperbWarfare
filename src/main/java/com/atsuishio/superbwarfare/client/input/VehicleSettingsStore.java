package com.atsuishio.superbwarfare.client.input;

import com.atsuishio.superbwarfare.api.vehicle.VehicleSettingsCategory;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.file.CopyOption;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.EnumMap;
import java.util.Iterator;
import kotlin.collections.MapsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class VehicleSettingsStore {
   @NotNull
   public static final VehicleSettingsStore.Companion Companion = new VehicleSettingsStore.Companion(null);
   @NotNull
   private final EnumMap<VehicleSettingsCategory, Float> engine;
   @NotNull
   private final EnumMap<VehicleSettingsCategory, Float> firing;
   private float effects;
   @NotNull
   public static final String FORMAT = "bvp-vehicle-settings";
   public static final int VERSION = 2;
   public static final int CONTROLS_VERSION = 1;
   public static final float MAX_LEVEL = 2.0F;

   private VehicleSettingsStore(EnumMap<VehicleSettingsCategory, Float> engine, EnumMap<VehicleSettingsCategory, Float> firing, float effects) {
      this.engine = engine;
      this.firing = firing;
      this.effects = effects;
   }

   public final float engineVolume(@NotNull VehicleSettingsCategory category) {
      Intrinsics.checkNotNullParameter(category, "category");
      Object var10000 = MapsKt.getValue(this.engine, category);
      Intrinsics.checkNotNullExpressionValue(var10000, "getValue(...)");
      return ((Number)var10000).floatValue();
   }

   public final float firingVolume(@NotNull VehicleSettingsCategory category) {
      Intrinsics.checkNotNullParameter(category, "category");
      Object var10000 = MapsKt.getValue(this.firing, category);
      Intrinsics.checkNotNullExpressionValue(var10000, "getValue(...)");
      return ((Number)var10000).floatValue();
   }

   public final float getAircraftEffectsVolume() {
      return this.effects;
   }

   public final void setEngineVolume(@NotNull VehicleSettingsCategory category, float value) {
      Intrinsics.checkNotNullParameter(category, "category");
      this.engine.put(category, Companion.level(value));
   }

   public final void setFiringVolume(@NotNull VehicleSettingsCategory category, float value) {
      Intrinsics.checkNotNullParameter(category, "category");
      this.firing.put(category, Companion.level(value));
   }

   public final void setAircraftEffectsVolume(float value) {
      this.effects = Companion.level(value);
   }

   public final void save(@NotNull Path path) {
      Intrinsics.checkNotNullParameter(path, "path");
      JsonObject root = new JsonObject();
      root.addProperty("format", "bvp-vehicle-settings");
      root.addProperty("version", 2);
      root.addProperty("aircraftEffectsVolume", this.effects);
      JsonObject categories = new JsonObject();

      for (VehicleSettingsCategory category : VehicleSettingsCategory.getEntries()) {
         JsonObject page = new JsonObject();
         page.addProperty("engineVolume", (Number)MapsKt.getValue(this.engine, category));
         page.addProperty("firingVolume", (Number)MapsKt.getValue(this.firing, category));
         categories.add(category.name(), (JsonElement)page);
      }

      root.add("categories", (JsonElement)categories);
      try {
         Files.createDirectories(path.toAbsolutePath().getParent());
         Path temporary = path.resolveSibling(path.getFileName() + ".tmp");
         Files.writeString(temporary, new GsonBuilder().setPrettyPrinting().create().toJson((JsonElement)root));
         CopyOption[] var8 = new CopyOption[]{StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE};
         Files.move(temporary, path, var8);
      } catch (java.io.IOException e) {
         throw new java.io.UncheckedIOException(e);
      }
   }

   // $VF: synthetic method
   public VehicleSettingsStore(EnumMap engine, EnumMap firing, float effects, DefaultConstructorMarker $constructor_marker) {
      this(engine, firing, effects);
   }

         public static final class Companion {
      private Companion() {
      }

      private final float level(float value) {
         if (Float.isInfinite(value) || Float.isNaN(value) || (0.0F <= value ? !(value <= 2.0F) : true)) {
            int $i$a$_require_VehicleSettingsStore$Companion$level$1 = 0;
            String var4 = "Sound level " + value + " is outside 0..2.0";
            throw new IllegalArgumentException(var4.toString());
         } else {
            return value;
         }
      }

      @NotNull
      public final VehicleSettingsStore create() {
         EnumMap engine = new EnumMap<>(VehicleSettingsCategory.class);
         EnumMap firing = new EnumMap<>(VehicleSettingsCategory.class);

         for (VehicleSettingsCategory category : VehicleSettingsCategory.getEntries()) {
            engine.put(category, 1.0F);
            firing.put(category, 1.0F);
         }

         return new VehicleSettingsStore(engine, firing, 1.0F, null);
      }

      @Nullable
      public final Integer formatVersion(@NotNull Path path) {
         Intrinsics.checkNotNullParameter(path, "path");
         try {
            if (Files.size(path) > 1048576L) {
               int $i$a$_require_VehicleSettingsStore$Companion$formatVersion$1 = 0;
               String var9 = path.getFileName() + " is larger than 1 MiB";
               throw new IllegalArgumentException(var9.toString());
            } else {
               JsonElement root = JsonParser.parseString(Files.readString(path));
            if (!root.isJsonObject()) {
               return null;
            } else {
               String var13;
               label52: {
                  JsonElement var10000 = root.getAsJsonObject().get("format");
                  if (var10000 != null) {
                     JsonElement var5 = var10000;
                     int $i$a$_takeIf_VehicleSettingsStore$Companion$formatVersion$format$1 = 0;
                     JsonElement var12 = var5.isJsonPrimitive() ? var5 : null;
                     if (var12 != null) {
                        var13 = var12.getAsString();
                        break label52;
                     }
                  }

                  var13 = null;
               }

               String format = var13;
               JsonElement var14 = root.getAsJsonObject().get("version");
               JsonElement var15;
               if (var14 != null) {
                  JsonElement var10 = var14;
                  int $i$a$_takeIf_VehicleSettingsStore$Companion$formatVersion$version$1 = 0;
                  var15 = var10.isJsonPrimitive() && var10.getAsJsonPrimitive().isNumber() ? var10 : null;
               } else {
                  var15 = null;
               }

               JsonElement version = var15;
               return Intrinsics.areEqual(format, "bvp-vehicle-settings") && version != null ? version.getAsInt() : null;
            }
         }
         } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
         }
      }

      @NotNull
      public final VehicleSettingsStore load(@NotNull Path path) {
         Intrinsics.checkNotNullParameter(path, "path");
         try {
            if (Files.size(path) > 1048576L) {
               int $i$a$_require_VehicleSettingsStore$Companion$load$1 = 0;
               String var16 = path.getFileName() + " is larger than 1 MiB";
               throw new IllegalArgumentException(var16.toString());
            } else {
               Object var29 = null;
               boolean var30 = false;
               JsonObject root;
               String var26;
               label92: {
                  root = JsonParser.parseString(Files.readString(path)).getAsJsonObject();
               JsonElement var10000 = root.get("format");
               if (var10000 != null) {
                  JsonElement categories = var10000;
                  int $i$a$_takeIf_VehicleSettingsStore$Companion$load$format$1 = 0;
                  JsonElement var25 = categories.isJsonPrimitive() ? categories : null;
                  if (var25 != null) {
                     var26 = var25.getAsString();
                     break label92;
                  }
               }

               var26 = null;
            }

            String format;
            label86: {
               format = var26;
               JsonElement var27 = root.get("version");
               if (var27 != null) {
                  JsonElement it = var27;
                  int $i$a$_takeIf_VehicleSettingsStore$Companion$load$version$1 = 0;
                  JsonElement var28 = it.isJsonPrimitive() ? it : null;
                  if (var28 != null) {
                     var29 = var28.getAsInt();
                     break label86;
                  }
               }

               var29 = null;
            }

            Integer version;
            label80: {
               version = ((Integer)var29);
               if (Intrinsics.areEqual(format, "bvp-vehicle-settings")) {
                  byte store = 2;
                  if (version != null && version == store) {
                     var30 = true;
                     break label80;
                  }
               }

               var30 = false;
            }

            if (!var30) {
               int $i$a$_require_VehicleSettingsStore$Companion$load$2 = 0;
               String var20 = path.getFileName()
                  + " has format '"
                  + format
                  + "' version "
                  + version
                  + "; this build reads only 'bvp-vehicle-settings' version 2";
               throw new IllegalArgumentException(var20.toString());
            } else {
               VehicleSettingsStore store = this.create();
               Intrinsics.checkNotNull(root);
               store.effects = this.level(this.number(root, "aircraftEffectsVolume"));
               JsonElement var31 = root.get("categories");
               if (var31 != null) {
                  JsonElement var23 = var31;
                  int $i$a$_takeIf_VehicleSettingsStore$Companion$load$categories$1 = 0;
                  JsonElement var32 = var23.isJsonObject() ? var23 : null;
                  if (var32 != null) {
                     JsonObject var33 = var32.getAsJsonObject();
                     if (var33 != null) {
                        JsonObject categories = var33;
                        Iterator var21 = VehicleSettingsCategory.getEntries().iterator();

                        VehicleSettingsCategory category;
                        while (true) {
                           if (!var21.hasNext()) {
                              return store;
                           }

                           category = (VehicleSettingsCategory)var21.next();
                           JsonElement var34 = categories.get(category.name());
                           if (var34 == null) {
                              break;
                           }

                           JsonElement var12 = var34;
                           int $i$a$_takeIf_VehicleSettingsStore$Companion$load$page$1 = 0;
                           JsonElement var35 = var12.isJsonObject() ? var12 : null;
                           if (var35 == null) {
                              break;
                           }

                           JsonObject var36 = var35.getAsJsonObject();
                           if (var36 == null) {
                              break;
                           }

                           JsonObject page = var36;
                           store.engine.put(category, this.level(this.number(page, "engineVolume")));
                           store.firing.put(category, this.level(this.number(page, "firingVolume")));
                        }

                        throw new IllegalArgumentException(path.getFileName() + " has no '" + category.name() + "' entry");
                     }
                  }
               }

               throw new IllegalArgumentException(path.getFileName() + " has no 'categories' object");
            }
         }
         } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
         }
      }

      private final float number(JsonObject owner, String name) {
         JsonElement value = owner.get(name);
         if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
            int $i$a$_require_VehicleSettingsStore$Companion$number$1 = 0;
            String var5 = "'" + name + "' is not a number";
            throw new IllegalArgumentException(var5.toString());
         } else {
            return value.getAsFloat();
         }
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
