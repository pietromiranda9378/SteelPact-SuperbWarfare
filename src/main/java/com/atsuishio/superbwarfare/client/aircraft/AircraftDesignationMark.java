package com.atsuishio.superbwarfare.client.aircraft;

import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3d;

public final class AircraftDesignationMark {
   @NotNull
   public static final AircraftDesignationMark.Companion Companion = new AircraftDesignationMark.Companion(null);
   @NotNull
   private final Vec3 position;
   @Nullable
   private final Integer entityId;
   @Nullable
   private final Vec3 offset;
   public static final int MAX_MARKS = 16;

   public AircraftDesignationMark(@NotNull Vec3 position, @Nullable Integer entityId, @Nullable Vec3 offset) {
      super();
      Intrinsics.checkNotNullParameter(position, "position");
      this.position = position;
      this.entityId = entityId;
      this.offset = offset;
   }

   // $VF: synthetic method
   public AircraftDesignationMark(Vec3 var1, Integer var2, Vec3 var3, int var4, DefaultConstructorMarker var5) {
      this(var1, ((var4 & 2) != 0 ? (null) : var2), ((var4 & 4) != 0 ? (null) : var3));
   }

   @NotNull
   public final Vec3 getPosition() {
      return this.position;
   }

   @Nullable
   public final Integer getEntityId() {
      return this.entityId;
   }

   @Nullable
   public final Vec3 getOffset() {
      return this.offset;
   }

   @NotNull
   public final Vec3 display(@Nullable Level level, float partial) {
      if (this.entityId == null) {
         return this.position;
      } else {
         int id = this.entityId;
         if (this.offset == null) {
            return this.position;
         } else {
            Vec3 local = this.offset;
            Entity var7 = level != null ? level.getEntity(id) : null;
            VehicleEntity var10000 = var7 instanceof VehicleEntity ? (VehicleEntity)var7 : null;
            if ((var7 instanceof VehicleEntity ? (VehicleEntity)var7 : null) == null) {
               return this.position;
            } else {
               VehicleEntity vehicle = var10000;
               if (!vehicle.isRemoved() && vehicle.isAlive() && !Float.isInfinite(partial) && !Float.isNaN(partial)) {
                  boolean var15 = false;
                  Vec3 var8;
                  label72: {
                     Vector3d w = vehicle.getVehicleTransform(partial).transformPosition(new Vector3d(local.x, local.y, local.z));
                     var8 = new Vec3(w.x, w.y, w.z);
                     int $i$a$_takeIf_AircraftDesignationMark$display$1 = 0;
                     double var11 = var8.x;
                     if (!Double.isInfinite(var11) && !Double.isNaN(var11)) {
                        var11 = var8.y;
                        if (!Double.isInfinite(var11) && !Double.isNaN(var11)) {
                           var11 = var8.z;
                           if (!Double.isInfinite(var11) && !Double.isNaN(var11)) {
                              var15 = true;
                              break label72;
                           }
                        }
                     }

                     var15 = false;
                  }

                  Vec3 var16 = var15 ? var8 : null;
                  if ((var15 ? var8 : null) == null) {
                     var16 = this.position;
                  }

                  return var16;
               } else {
                  return this.position;
               }
            }
         }
      }
   }

   @NotNull
   public final Vec3 component1() {
      return this.position;
   }

   @Nullable
   public final Integer component2() {
      return this.entityId;
   }

   @Nullable
   public final Vec3 component3() {
      return this.offset;
   }

   @NotNull
   public final AircraftDesignationMark copy(@NotNull Vec3 position, @Nullable Integer entityId, @Nullable Vec3 offset) {
      Intrinsics.checkNotNullParameter(position, "position");
      return new AircraftDesignationMark(position, entityId, offset);
   }

   // $VF: synthetic method
   public static AircraftDesignationMark copy$default(AircraftDesignationMark var0, Vec3 var1, Integer var2, Vec3 var3, int var4, Object var5) {
      if ((var4 & 1) != 0) {
         var1 = var0.position;
      }

      if ((var4 & 2) != 0) {
         var2 = var0.entityId;
      }

      if ((var4 & 4) != 0) {
         var3 = var0.offset;
      }

      return var0.copy(var1, var2, var3);
   }

   @NotNull
   @Override
   public String toString() {
      return "AircraftDesignationMark(position=" + this.position + ", entityId=" + this.entityId + ", offset=" + this.offset + ")";
   }

   @Override
   public int hashCode() {
      int result = this.position.hashCode();
      result = result * 31 + (this.entityId == null ? 0 : this.entityId.hashCode());
      return result * 31 + (this.offset == null ? 0 : this.offset.hashCode());
   }

   @Override
   public boolean equals(@Nullable Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof AircraftDesignationMark var2)) {
         return false;
      } else if (!Intrinsics.areEqual(this.position, var2.position)) {
         return false;
      } else {
         return !Intrinsics.areEqual(this.entityId, var2.entityId) ? false : Intrinsics.areEqual(this.offset, var2.offset);
      }
   }

         public static final class Companion {
      private Companion() {
      }

      @Nullable
      public final Integer designated(@NotNull List<AircraftDesignationMark> before, @NotNull List<AircraftDesignationMark> after) {
         Intrinsics.checkNotNullParameter(before, "before");
         Intrinsics.checkNotNullParameter(after, "after");
         if (after.isEmpty()) {
            return null;
         } else if (before.isEmpty()) {
            return 0;
         } else if (after.size() > before.size()) {
            return after.size() - 1;
         } else if (after.size() < before.size()) {
            return null;
         } else {
            Iterable $this$firstOrNull$iv = (Iterable)CollectionsKt.getIndices(after);
            int $i$f$firstOrNull = 0;
            Iterator var5 = $this$firstOrNull$iv.iterator();

            Object var10000;
            while (true) {
               if (var5.hasNext()) {
                  Object element$iv = var5.next();
                  int it = ((Number)element$iv).intValue();
                  int $i$a$_firstOrNull_AircraftDesignationMark$Companion$designated$1 = 0;
                  if (Intrinsics.areEqual(((AircraftDesignationMark)before.get(it)).getPosition(), ((AircraftDesignationMark)after.get(it)).getPosition())) {
                     continue;
                  }

                  var10000 = element$iv;
                  break;
               }

               var10000 = null;
               break;
            }

            return (Integer)var10000;
         }
      }

      @NotNull
      public final List<AircraftDesignationMark> decode(@NotNull JsonObject json) {
         Intrinsics.checkNotNullParameter(json, "json");
         JsonElement var10000 = json.get("Marks");
         if (var10000 != null) {
            JsonElement $i$f$map = var10000;
            int $i$a$_takeUnless_AircraftDesignationMark$Companion$decode$raw$1 = 0;
            var10000 = !$i$f$map.isJsonNull() ? $i$f$map : null;
            if (var10000 != null) {
               JsonElement raw = var10000;
               if (!raw.isJsonArray() || raw.getAsJsonArray().size() > 16) {
                  String var21 = "Failed requirement.";
                  throw new IllegalArgumentException(var21.toString());
               }

               JsonArray var32 = raw.getAsJsonArray();
               Intrinsics.checkNotNullExpressionValue(var32, "getAsJsonArray(...)");
               Iterable $this$map$iv = (Iterable)var32;
               int $i$f$mapx = 0;
               var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
               int $i$f$mapTo = 0;

               for (Object item$iv$iv : $this$map$iv) {
                  Object var35 = null;
                  Vec3 var38 = null;
                  JsonElement element = (JsonElement)item$iv$iv;
                  int $i$a$_map_AircraftDesignationMark$Companion$decode$1 = 0;
                  if (!element.isJsonObject()) {
                     String var24 = "Failed requirement.";
                     throw new IllegalArgumentException(var24.toString());
                  }

                  Vec3 position;
                  JsonObject mark;
                  label87: {
                     mark = element.getAsJsonObject();
                     position = AircraftArmamentSnapshot.Companion.vector(mark.get("P"), 3.0E7);
                     var10000 = mark.get("E");
                     if (var10000 != null) {
                        JsonElement var14 = var10000;
                        int $i$a$_takeUnless_AircraftDesignationMark$Companion$decode$1$entity$1 = 0;
                        var10000 = !var14.isJsonNull() ? var14 : null;
                        if (var10000 != null) {
                           JsonElement it = var10000;
                           $i$a$_takeUnless_AircraftDesignationMark$Companion$decode$1$entity$1 = 0;
                           if (!it.isJsonPrimitive() || !it.getAsJsonPrimitive().isNumber()) {
                              String var30 = "Failed requirement.";
                              throw new IllegalArgumentException(var30.toString());
                           }

                           var35 = it.getAsInt();
                           break label87;
                        }
                     }

                     var35 = null;
                  }

                  Integer entity;
                  label76: {
                     entity = ((Integer)var35);
                     var10000 = mark.get("O");
                     if (var10000 != null) {
                        JsonElement var26 = var10000;
                        int $i$a$_takeUnless_AircraftDesignationMark$Companion$decode$1$offset$1 = 0;
                        var10000 = !var26.isJsonNull() ? var26 : null;
                        if (var10000 != null) {
                           JsonElement it = var10000;
                           $i$a$_takeUnless_AircraftDesignationMark$Companion$decode$1$offset$1 = 0;
                           var38 = AircraftArmamentSnapshot.Companion.vector(it, 4096.0);
                           break label76;
                        }
                     }

                     var38 = null;
                  }

                  Vec3 offset = var38;
                  if (entity == null != (offset == null)) {
                     String var25 = "Failed requirement.";
                     throw new IllegalArgumentException(var25.toString());
                  }

                  destination$iv$iv.add(new AircraftDesignationMark(position, entity, offset));
               }

               List var39 = Collections.unmodifiableList((List)destination$iv$iv);
               Intrinsics.checkNotNullExpressionValue(var39, "unmodifiableList(...)");
               return var39;
            }
         }

         return CollectionsKt.emptyList();
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }
}
