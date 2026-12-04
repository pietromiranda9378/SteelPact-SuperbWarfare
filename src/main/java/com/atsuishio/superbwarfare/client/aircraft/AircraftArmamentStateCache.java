package com.atsuishio.superbwarfare.client.aircraft;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class AircraftArmamentStateCache {
   @NotNull
   public static final AircraftArmamentStateCache.Companion Companion = new AircraftArmamentStateCache.Companion(null);
   @NotNull
   private final LinkedHashMap<UUID, AircraftArmamentStateCache.Entry> entries = new LinkedHashMap<>();
   public static final int MAX_ENTRIES = 512;

   public final int getSize() {
      return this.entries.size();
   }

   @Nullable
   public final AircraftArmamentStateCache.Entry get(@NotNull UUID id) {
      Intrinsics.checkNotNullParameter(id, "id");
      return this.entries.get(id);
   }

   public final void clear() {
      this.entries.clear();
   }

   @Nullable
   public final AircraftArmamentStateCache.Entry receive(@NotNull JsonObject json) {
      Intrinsics.checkNotNullParameter(json, "json");
      AircraftArmamentStateCache.ReceiveResult var2 = this.receiveResult(json);
      return (var2 instanceof AircraftArmamentStateCache.ReceiveResult.Accepted ? (AircraftArmamentStateCache.ReceiveResult.Accepted)var2 : null) != null
         ? (var2 instanceof AircraftArmamentStateCache.ReceiveResult.Accepted ? (AircraftArmamentStateCache.ReceiveResult.Accepted)var2 : null).getEntry()
         : null;
   }

   @NotNull
   public final AircraftArmamentStateCache.ReceiveResult receiveResult(@NotNull JsonObject json) {
      Intrinsics.checkNotNullParameter(json, "json");
      UUID vehicleId = null;

      try {
         JsonElement var40 = json.get("Vehicle");
         if (var40 != null) {
            JsonElement result = var40;
            int $i$a$_takeIf_AircraftArmamentStateCache$receiveResult$rawId$1 = 0;
            var40 = result.isJsonPrimitive() && result.getAsJsonPrimitive().isString() ? result : null;
            if (var40 != null) {
               String var42 = var40.getAsString();
               if (var42 != null) {
                  String rawId = var42;
                  UUID id = UUID.fromString(rawId);
                  vehicleId = id;
                  AircraftArmamentStateCache.Entry previous = this.entries.get(id);
                  AircraftArmamentStateCache.Entry var50;
                  if (json.has("Definition")) {
                     Object var48 = null;
                     AircraftArmamentSnapshot.DecodeResult decoded = AircraftArmamentSnapshot.Companion.decodeResult(json);
                     if (decoded instanceof AircraftArmamentSnapshot.DecodeResult.Invalid) {
                        return new AircraftArmamentStateCache.ReceiveResult.Rejected(id, ((AircraftArmamentSnapshot.DecodeResult.Invalid)decoded).getReason());
                     }

                     Intrinsics.checkNotNull(
                        decoded, "null cannot be cast to non-null type com.atsuishio.superbwarfare.client.aircraft.AircraftArmamentSnapshot.DecodeResult.Ok"
                     );
                     AircraftArmamentSnapshot snapshot = ((AircraftArmamentSnapshot.DecodeResult.Ok)decoded).getSnapshot();
                     Long var43 = this.revision(json, "CatalogueRevision");
                     long catalogue = var43 != null ? var43 : 0L;
                     Long var44 = this.revision(json, "PointRevision");
                     long pointRevision = var44 != null ? var44 : 0L;
                     if (previous != null
                        && (
                           catalogue < previous.getCatalogueRevision()
                              || catalogue == previous.getCatalogueRevision() && snapshot.getRevision() < previous.getSnapshot().getRevision()
                        )) {
                        return new AircraftArmamentStateCache.ReceiveResult.Stale(
                           id,
                           "stale revision (catalogue "
                              + catalogue
                              + " < "
                              + previous.getCatalogueRevision()
                              + " or rev "
                              + snapshot.getRevision()
                              + " < "
                              + previous.getSnapshot().getRevision()
                              + ")"
                        );
                     }

                     JsonObject full = json.deepCopy();
                     if (!full.has("Epoch")) {
                        boolean var46 = false;
                        label211: {
                           if (previous != null) {
                              JsonObject var45 = previous.getJson();
                              if (var45 != null) {
                                 var46 = var45.has("Epoch");
                                 break label211;
                              }
                           }

                           var46 = false;
                        }

                        if (var46) {
                           full.add("Epoch", previous.getJson().get("Epoch").deepCopy());
                        }
                     }

                     if (!full.has("PodActive") && previous != null && snapshot.getDefinition().getPod() != null) {
                        snapshot = AircraftArmamentSnapshot.copy$default(
                           snapshot,
                           null,
                           0,
                           0L,
                           null,
                           null,
                           null,
                           null,
                           null,
                           previous.getSnapshot().getPodActive(),
                           null,
                           null,
                           null,
                           0,
                           null,
                           null,
                           null,
                           false,
                           false,
                           null,
                           null,
                           null,
                           2096895,
                           null
                        );
                        full.addProperty("PodActive", snapshot.getPodActive());
                     }

                     if (previous != null && pointRevision < previous.getPointRevision()) {
                        snapshot = AircraftArmamentSnapshot.copy$default(
                           snapshot,
                           null,
                           0,
                           0L,
                           null,
                           null,
                           null,
                           null,
                           previous.getSnapshot().getPoint(),
                           false,
                           null,
                           null,
                           null,
                           0,
                           null,
                           null,
                           previous.getSnapshot().getMarks(),
                           false,
                           false,
                           null,
                           null,
                           null,
                           2064255,
                           null
                        );
                        pointRevision = previous.getPointRevision();
                        if (previous.getJson().has("Point")) {
                           full.add("Point", previous.getJson().get("Point").deepCopy());
                        } else {
                           full.remove("Point");
                        }

                        if (previous.getJson().has("Marks")) {
                           full.add("Marks", previous.getJson().get("Marks").deepCopy());
                        } else {
                           full.remove("Marks");
                        }

                        full.addProperty("PointRevision", pointRevision);
                     }

                     label201: {
                        if (previous != null) {
                           AircraftArmamentSnapshot var47 = previous.getSnapshot();
                           if (var47 != null) {
                              var48 = var47.getSeek();
                              break label201;
                           }
                        }

                        var48 = null;
                     }

                     if (var48 != null) {
                        AircraftSeekView var49 = snapshot.getSeek();
                        if ((var49 != null ? var49.getRevision() : -1L) < previous.getSnapshot().getSeek().getRevision()) {
                           snapshot = AircraftArmamentSnapshot.copy$default(
                              snapshot,
                              null,
                              0,
                              0L,
                              null,
                              null,
                              null,
                              null,
                              null,
                              false,
                              null,
                              null,
                              null,
                              0,
                              previous.getSnapshot().getSeek(),
                              null,
                              null,
                              false,
                              false,
                              null,
                              null,
                              null,
                              2088959,
                              null
                           );
                           full.add("Seek", previous.getJson().get("Seek").deepCopy());
                        }
                     }

                     Intrinsics.checkNotNull(full);
                     var50 = new AircraftArmamentStateCache.Entry(snapshot, full, snapshot.allStoreBones(), snapshot.visibleBones(), catalogue, pointRevision);
                  } else {
                     if (previous == null) {
                        return new AircraftArmamentStateCache.ReceiveResult.Rejected(id, "thin update arrived before full snapshot");
                     }

                     Long entityId = this.revision(json, "EntityId");
                     long var28 = previous.getSnapshot().getEntityId();
                     if (entityId == null || entityId != var28) {
                        int $i$a$_require_AircraftArmamentStateCache$receiveResult$result$1 = 0;
                        String var33 = "thin update EntityId " + entityId + " does not match " + previous.getSnapshot().getEntityId();
                        throw new IllegalArgumentException(var33.toString());
                     }

                     if (json.has("Seek")) {
                        AircraftArmamentSnapshot.Companion var56 = AircraftArmamentSnapshot.Companion;
                        JsonObject var60 = json.getAsJsonObject("Seek");
                        Intrinsics.checkNotNullExpressionValue(var60, "getAsJsonObject(...)");
                        AircraftSeekView seek = var56.decodeSeek(var60);
                        AircraftSeekView var57 = previous.getSnapshot().getSeek();
                        long prevSeekRev = var57 != null ? var57.getRevision() : -1L;
                        if (seek.getRevision() <= prevSeekRev) {
                           return new AircraftArmamentStateCache.ReceiveResult.Stale(id, "stale seek revision " + seek.getRevision() + " <= " + prevSeekRev);
                        }

                        JsonObject merged = this.copyHeader(previous.getJson());
                        merged.add("Seek", json.get("Seek").deepCopy());
                        AircraftArmamentStateCache.Entry updated = AircraftArmamentStateCache.Entry.copy$default(
                           previous,
                           AircraftArmamentSnapshot.copy$default(
                              previous.getSnapshot(),
                              null,
                              0,
                              0L,
                              null,
                              null,
                              null,
                              null,
                              null,
                              false,
                              null,
                              null,
                              null,
                              0,
                              seek,
                              null,
                              null,
                              false,
                              false,
                              null,
                              null,
                              null,
                              2088959,
                              null
                           ),
                           merged,
                           null,
                           null,
                           0L,
                           0L,
                           60,
                           null
                        );
                        this.entries.put(id, updated);
                        return new AircraftArmamentStateCache.ReceiveResult.Accepted(updated);
                     }

                     Long var52 = this.revision(json, "PointRevision");
                     if (var52 == null) {
                        return new AircraftArmamentStateCache.ReceiveResult.Rejected(id, "thin point update missing PointRevision");
                     }

                     long pointRevisionx = var52;
                     if (pointRevisionx <= previous.getPointRevision()) {
                        return new AircraftArmamentStateCache.ReceiveResult.Stale(
                           id, "stale point revision " + pointRevisionx + " <= " + previous.getPointRevision()
                        );
                     }

                     var40 = json.get("ClearPoint");
                     boolean var54;
                     if (var40 == null) {
                        var54 = false;
                     } else {
                        JsonElement it = var40;
                        int $i$a$_let_AircraftArmamentStateCache$receiveResult$result$clear$1 = 0;
                        if (!it.isJsonPrimitive() || !it.getAsJsonPrimitive().isBoolean()) {
                           int $i$a$_require_AircraftArmamentStateCache$receiveResult$result$clear$1$1 = 0;
                           String var39 = "ClearPoint must be boolean";
                           throw new IllegalArgumentException(var39.toString());
                        }

                        var54 = it.getAsBoolean();
                     }

                     boolean clear = var54;
                     if (!clear && !json.has("Point")) {
                        return new AircraftArmamentStateCache.ReceiveResult.Rejected(id, "thin point update missing Point");
                     }

                     Vec3 point = clear ? null : AircraftArmamentSnapshot.Companion.vector(json.get("Point"), 3.0E7);
                     List marks = clear ? CollectionsKt.emptyList() : AircraftDesignationMark.Companion.decode(json);
                     JsonObject merged = this.copyHeader(previous.getJson());
                     if (clear) {
                        merged.remove("Point");
                     } else {
                        merged.add("Point", json.get("Point").deepCopy());
                     }

                     if (marks.isEmpty()) {
                        merged.remove("Marks");
                     } else {
                        merged.add("Marks", json.get("Marks").deepCopy());
                     }

                     merged.addProperty("PointRevision", pointRevisionx);
                     var50 = AircraftArmamentStateCache.Entry.copy$default(
                        previous,
                        AircraftArmamentSnapshot.copy$default(
                           previous.getSnapshot(),
                           null,
                           0,
                           0L,
                           null,
                           null,
                           null,
                           null,
                           point,
                           false,
                           null,
                           null,
                           null,
                           0,
                           null,
                           null,
                           marks,
                           false,
                           false,
                           null,
                           null,
                           null,
                           2064255,
                           null
                        ),
                        merged,
                        null,
                        null,
                        0L,
                        pointRevisionx,
                        28,
                        null
                     );
                  }

                  AircraftArmamentStateCache.Entry resultx = var50;
                  this.entries.put(id, resultx);

                  while (this.entries.size() > 512) {
                     LinkedHashMap var55 = this.entries;
                     Set var59 = this.entries.keySet();
                     Intrinsics.checkNotNullExpressionValue(var59, "<get-keys>(...)");
                     var55.remove(CollectionsKt.first(var59));
                  }

                  return new AircraftArmamentStateCache.ReceiveResult.Accepted(resultx);
               }
            }
         }

         return new AircraftArmamentStateCache.ReceiveResult.Rejected(null, "missing Vehicle UUID");
      } catch (RuntimeException var21) {
         String var58;
         UUID var10000;
         label173: {
            var10000 = vehicleId;
            var58 = var21.getMessage();
            if (var58 != null) {
               String pointRevisionxx = var58;
               int $i$a$_takeIf_AircraftArmamentStateCache$receiveResult$1 = 0;
               boolean var18 = !StringsKt.isBlank(pointRevisionxx);
               var10000 = vehicleId;
               var58 = var18 ? pointRevisionxx : null;
               if ((var18 ? pointRevisionxx : null) != null) {
                  break label173;
               }
            }

            var58 = var21.getClass().getSimpleName();
         }

         String previous = var58;
         Intrinsics.checkNotNull(previous);
         UUID var20 = var10000;
         return new AircraftArmamentStateCache.ReceiveResult.Rejected(var20, previous);
      }
   }

   private final JsonObject copyHeader(JsonObject source) {
      JsonObject var2 = new JsonObject();
      JsonObject copy = var2;
      int $i$a$_also_AircraftArmamentStateCache$copyHeader$1 = 0;

      for (Map.Entry var6 : (java.util.Set<Entry>)(java.util.Set)(java.util.Set<Entry>)(java.util.Set)source.entrySet()) {
         Intrinsics.checkNotNull(var6);
         String key = (String)var6.getKey();
         JsonElement value = (JsonElement)var6.getValue();
         copy.add(key, value);
      }

      return var2;
   }

   private final Long revision(JsonObject json, String key) {
      JsonElement var10000 = json.get(key);
      Long var14;
      if (var10000 != null) {
         JsonElement it = var10000;
         int $i$a$_let_AircraftArmamentStateCache$revision$1 = 0;
         if (!it.isJsonPrimitive() || !it.getAsJsonPrimitive().isNumber()) {
            int $i$a$_require_AircraftArmamentStateCache$revision$1$1 = 0;
            String var12 = key + " must be an integer";
            throw new IllegalArgumentException(var12.toString());
         }

         long var6 = it.getAsBigDecimal().longValueExact();
         int $i$a$_also_AircraftArmamentStateCache$revision$1$2 = 0;
         if (var6 < 0L) {
            int $i$a$_require_AircraftArmamentStateCache$revision$1$2$1 = 0;
            String var13 = key + " must be non-negative";
            throw new IllegalArgumentException(var13.toString());
         }

         var14 = var6;
      } else {
         var14 = null;
      }

      return var14;
   }

      public static final class Companion {
      private Companion() {
      }

      // $VF: synthetic method
      public Companion(DefaultConstructorMarker $constructor_marker) {
         this();
      }
   }

      public static final class Entry {
      @NotNull
      private final AircraftArmamentSnapshot snapshot;
      @NotNull
      private final JsonObject json;
      @NotNull
      private final Set<String> allBones;
      @NotNull
      private final Set<String> visibleBones;
      private final long catalogueRevision;
      private final long pointRevision;

      public Entry(
         @NotNull AircraftArmamentSnapshot snapshot,
         @NotNull JsonObject json,
         @NotNull Set<String> allBones,
         @NotNull Set<String> visibleBones,
         long catalogueRevision,
         long pointRevision
      ) {
         super();
         Intrinsics.checkNotNullParameter(snapshot, "snapshot");
         Intrinsics.checkNotNullParameter(json, "json");
         Intrinsics.checkNotNullParameter(allBones, "allBones");
         Intrinsics.checkNotNullParameter(visibleBones, "visibleBones");
         this.snapshot = snapshot;
         this.json = json;
         this.allBones = allBones;
         this.visibleBones = visibleBones;
         this.catalogueRevision = catalogueRevision;
         this.pointRevision = pointRevision;
      }

      @NotNull
      public final AircraftArmamentSnapshot getSnapshot() {
         return this.snapshot;
      }

      @NotNull
      public final JsonObject getJson() {
         return this.json;
      }

      @NotNull
      public final Set<String> getAllBones() {
         return this.allBones;
      }

      @NotNull
      public final Set<String> getVisibleBones() {
         return this.visibleBones;
      }

      public final long getCatalogueRevision() {
         return this.catalogueRevision;
      }

      public final long getPointRevision() {
         return this.pointRevision;
      }

      @NotNull
      public final AircraftArmamentSnapshot component1() {
         return this.snapshot;
      }

      @NotNull
      public final JsonObject component2() {
         return this.json;
      }

      @NotNull
      public final Set<String> component3() {
         return this.allBones;
      }

      @NotNull
      public final Set<String> component4() {
         return this.visibleBones;
      }

      public final long component5() {
         return this.catalogueRevision;
      }

      public final long component6() {
         return this.pointRevision;
      }

      @NotNull
      public final AircraftArmamentStateCache.Entry copy(
         @NotNull AircraftArmamentSnapshot snapshot,
         @NotNull JsonObject json,
         @NotNull Set<String> allBones,
         @NotNull Set<String> visibleBones,
         long catalogueRevision,
         long pointRevision
      ) {
         Intrinsics.checkNotNullParameter(snapshot, "snapshot");
         Intrinsics.checkNotNullParameter(json, "json");
         Intrinsics.checkNotNullParameter(allBones, "allBones");
         Intrinsics.checkNotNullParameter(visibleBones, "visibleBones");
         return new AircraftArmamentStateCache.Entry(snapshot, json, allBones, visibleBones, catalogueRevision, pointRevision);
      }

      // $VF: synthetic method
      public static AircraftArmamentStateCache.Entry copy$default(
         AircraftArmamentStateCache.Entry var0,
         AircraftArmamentSnapshot var1,
         JsonObject var2,
         Set var3,
         Set var4,
         long var5,
         long var7,
         int var9,
         Object var10
      ) {
         if ((var9 & 1) != 0) {
            var1 = var0.snapshot;
         }

         if ((var9 & 2) != 0) {
            var2 = var0.json;
         }

         if ((var9 & 4) != 0) {
            var3 = var0.allBones;
         }

         if ((var9 & 8) != 0) {
            var4 = var0.visibleBones;
         }

         if ((var9 & 16) != 0) {
            var5 = var0.catalogueRevision;
         }

         if ((var9 & 32) != 0) {
            var7 = var0.pointRevision;
         }

         return var0.copy(var1, var2, var3, var4, var5, var7);
      }

      @NotNull
      @Override
      public String toString() {
         return "Entry(snapshot="
            + this.snapshot
            + ", json="
            + this.json
            + ", allBones="
            + this.allBones
            + ", visibleBones="
            + this.visibleBones
            + ", catalogueRevision="
            + this.catalogueRevision
            + ", pointRevision="
            + this.pointRevision
            + ")";
      }

      @Override
      public int hashCode() {
         int result = this.snapshot.hashCode();
         result = result * 31 + this.json.hashCode();
         result = result * 31 + this.allBones.hashCode();
         result = result * 31 + this.visibleBones.hashCode();
         result = result * 31 + Long.hashCode(this.catalogueRevision);
         return result * 31 + Long.hashCode(this.pointRevision);
      }

      @Override
      public boolean equals(@Nullable Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AircraftArmamentStateCache.Entry var2)) {
            return false;
         } else if (!Intrinsics.areEqual(this.snapshot, var2.snapshot)) {
            return false;
         } else if (!Intrinsics.areEqual(this.json, var2.json)) {
            return false;
         } else if (!Intrinsics.areEqual(this.allBones, var2.allBones)) {
            return false;
         } else if (!Intrinsics.areEqual(this.visibleBones, var2.visibleBones)) {
            return false;
         } else {
            return this.catalogueRevision != var2.catalogueRevision ? false : this.pointRevision == var2.pointRevision;
         }
      }
   }

      public abstract static sealed class ReceiveResult
      permits AircraftArmamentStateCache.ReceiveResult.Accepted,
      AircraftArmamentStateCache.ReceiveResult.Rejected,
      AircraftArmamentStateCache.ReceiveResult.Stale {
      private ReceiveResult() {
      }

      // $VF: synthetic method
      public ReceiveResult(DefaultConstructorMarker $constructor_marker) {
         this();
      }

            public static final class Accepted extends AircraftArmamentStateCache.ReceiveResult {
         @NotNull
         private final AircraftArmamentStateCache.Entry entry;

         public Accepted(@NotNull AircraftArmamentStateCache.Entry entry) {
            super(null);
            Intrinsics.checkNotNullParameter(entry, "entry");
            this.entry = entry;
         }

         @NotNull
         public final AircraftArmamentStateCache.Entry getEntry() {
            return this.entry;
         }

         @NotNull
         public final AircraftArmamentStateCache.Entry component1() {
            return this.entry;
         }

         @NotNull
         public final AircraftArmamentStateCache.ReceiveResult.Accepted copy(@NotNull AircraftArmamentStateCache.Entry entry) {
            Intrinsics.checkNotNullParameter(entry, "entry");
            return new AircraftArmamentStateCache.ReceiveResult.Accepted(entry);
         }

         // $VF: synthetic method
         public static AircraftArmamentStateCache.ReceiveResult.Accepted copy$default(
            AircraftArmamentStateCache.ReceiveResult.Accepted var0, AircraftArmamentStateCache.Entry var1, int var2, Object var3
         ) {
            if ((var2 & 1) != 0) {
               var1 = var0.entry;
            }

            return var0.copy(var1);
         }

         @NotNull
         @Override
         public String toString() {
            return "Accepted(entry=" + this.entry + ")";
         }

         @Override
         public int hashCode() {
            return this.entry.hashCode();
         }

         @Override
         public boolean equals(@Nullable Object other) {
            if (this == other) {
               return true;
            } else {
               return !(other instanceof AircraftArmamentStateCache.ReceiveResult.Accepted var2) ? false : Intrinsics.areEqual(this.entry, var2.entry);
            }
         }
      }

            public static final class Rejected extends AircraftArmamentStateCache.ReceiveResult {
         @Nullable
         private final UUID vehicle;
         @NotNull
         private final String reason;

         public Rejected(@Nullable UUID vehicle, @NotNull String reason) {
            super(null);
            Intrinsics.checkNotNullParameter(reason, "reason");
            this.vehicle = vehicle;
            this.reason = reason;
         }

         @Nullable
         public final UUID getVehicle() {
            return this.vehicle;
         }

         @NotNull
         public final String getReason() {
            return this.reason;
         }

         @Nullable
         public final UUID component1() {
            return this.vehicle;
         }

         @NotNull
         public final String component2() {
            return this.reason;
         }

         @NotNull
         public final AircraftArmamentStateCache.ReceiveResult.Rejected copy(@Nullable UUID vehicle, @NotNull String reason) {
            Intrinsics.checkNotNullParameter(reason, "reason");
            return new AircraftArmamentStateCache.ReceiveResult.Rejected(vehicle, reason);
         }

         // $VF: synthetic method
         public static AircraftArmamentStateCache.ReceiveResult.Rejected copy$default(
            AircraftArmamentStateCache.ReceiveResult.Rejected var0, UUID var1, String var2, int var3, Object var4
         ) {
            if ((var3 & 1) != 0) {
               var1 = var0.vehicle;
            }

            if ((var3 & 2) != 0) {
               var2 = var0.reason;
            }

            return var0.copy(var1, var2);
         }

         @NotNull
         @Override
         public String toString() {
            return "Rejected(vehicle=" + this.vehicle + ", reason=" + this.reason + ")";
         }

         @Override
         public int hashCode() {
            int result = this.vehicle == null ? 0 : this.vehicle.hashCode();
            return result * 31 + this.reason.hashCode();
         }

         @Override
         public boolean equals(@Nullable Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof AircraftArmamentStateCache.ReceiveResult.Rejected var2)) {
               return false;
            } else {
               return !Intrinsics.areEqual(this.vehicle, var2.vehicle) ? false : Intrinsics.areEqual(this.reason, var2.reason);
            }
         }
      }

            public static final class Stale extends AircraftArmamentStateCache.ReceiveResult {
         @Nullable
         private final UUID vehicle;
         @NotNull
         private final String reason;

         public Stale(@Nullable UUID vehicle, @NotNull String reason) {
            super(null);
            Intrinsics.checkNotNullParameter(reason, "reason");
            this.vehicle = vehicle;
            this.reason = reason;
         }

         @Nullable
         public final UUID getVehicle() {
            return this.vehicle;
         }

         @NotNull
         public final String getReason() {
            return this.reason;
         }

         @Nullable
         public final UUID component1() {
            return this.vehicle;
         }

         @NotNull
         public final String component2() {
            return this.reason;
         }

         @NotNull
         public final AircraftArmamentStateCache.ReceiveResult.Stale copy(@Nullable UUID vehicle, @NotNull String reason) {
            Intrinsics.checkNotNullParameter(reason, "reason");
            return new AircraftArmamentStateCache.ReceiveResult.Stale(vehicle, reason);
         }

         // $VF: synthetic method
         public static AircraftArmamentStateCache.ReceiveResult.Stale copy$default(
            AircraftArmamentStateCache.ReceiveResult.Stale var0, UUID var1, String var2, int var3, Object var4
         ) {
            if ((var3 & 1) != 0) {
               var1 = var0.vehicle;
            }

            if ((var3 & 2) != 0) {
               var2 = var0.reason;
            }

            return var0.copy(var1, var2);
         }

         @NotNull
         @Override
         public String toString() {
            return "Stale(vehicle=" + this.vehicle + ", reason=" + this.reason + ")";
         }

         @Override
         public int hashCode() {
            int result = this.vehicle == null ? 0 : this.vehicle.hashCode();
            return result * 31 + this.reason.hashCode();
         }

         @Override
         public boolean equals(@Nullable Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof AircraftArmamentStateCache.ReceiveResult.Stale var2)) {
               return false;
            } else {
               return !Intrinsics.areEqual(this.vehicle, var2.vehicle) ? false : Intrinsics.areEqual(this.reason, var2.reason);
            }
         }
      }
   }
}
