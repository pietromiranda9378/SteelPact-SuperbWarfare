package com.atsuishio.superbwarfare.client.overlay.reticle;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.Intrinsics;
import kotlin.ranges.IntProgression;
import kotlin.ranges.RangesKt;
import kotlin.sequences.SequencesKt;
import kotlin.text.CharsKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import org.jetbrains.annotations.NotNull;

public final class VehicleReticleSpec {
   @NotNull
   public static final VehicleReticleSpec INSTANCE = new VehicleReticleSpec();
   public static final int FAMILY_SCHEMA = 3;
   public static final int ASSIGNMENT_SCHEMA = 3;
   @NotNull
   private static final Regex FAMILY_ID = new Regex("[a-z0-9_]+");
   @NotNull
   private static final Regex VEHICLE_ID = new Regex("[a-z0-9_.-]+:[a-z0-9_./-]+");
   @NotNull
   private static final Regex COLOR = new Regex("#[0-9A-Fa-f]{8}");
   @NotNull
   private static final Regex PLACEHOLDER = new Regex("\\{[^}]*}");
   @NotNull
   private static final Set<String> PLACEHOLDERS;

   private VehicleReticleSpec() {
   }

   @NotNull
   public final Regex getFAMILY_ID() {
      return FAMILY_ID;
   }

   @NotNull
   public final Regex getVEHICLE_ID() {
      return VEHICLE_ID;
   }

   @NotNull
   public final VehicleReticleFamily parseFamily(@NotNull Reader reader) {
      Intrinsics.checkNotNullParameter(reader, "reader");
      JsonObject root = this.rootObject(reader);
      String[] id = new String[]{"Schema", "Family", "Title", "Scale", "Stroke", "Day", "Thermal", "Marks", "DayMarks", "ThermalMarks", "Readouts"};
      keys$default(this, root, "family", SetsKt.setOf(id), null, 8, null);
      this.schema(root, 3);
      String idx = this.string(root, "Family");
      if (!FAMILY_ID.matches(idx)) {
         throw new VehicleReticleFormatException("Family '" + idx + "' is not [a-z0-9_]+");
      } else {
         String where = "family " + idx;
         JsonObject scaleObject = this.obj(root, "Scale", where);
         ReticleScale var10000;
         if (scaleObject.has("UnitsPerScreen")) {
            keys$default(this, scaleObject, where + " Scale", SetsKt.setOf("UnitsPerScreen"), null, 8, null);
            var10000 = new ReticleScale.Screen(this.positive(scaleObject, "UnitsPerScreen", where));
         } else {
            String var10002 = where + " Scale";
            String[] readouts = new String[]{"Units", "RatedMagnification"};
            keys$default(this, scaleObject, var10002, SetsKt.setOf(readouts), null, 8, null);
            var10000 = new ReticleScale.Angular(
               ReticleUnit.Companion.of(this.string(scaleObject, "Units")), this.positive(scaleObject, "RatedMagnification", where)
            );
         }

         ReticleScale scale = var10000;
         Iterable $this$mapIndexed$iv = (Iterable)this.array(root, "Readouts", where);
         int $i$f$mapIndexed = 0;
         var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$mapIndexed$iv, 10));
         int $i$f$mapIndexedTo = 0;
         int index$iv$iv = 0;

         for (Object item$iv$iv : $this$mapIndexed$iv) {
            int var16 = index$iv$iv++;
            if (var16 < 0) {
               CollectionsKt.throwIndexOverflow();
            }

            JsonElement element = (JsonElement)item$iv$iv;
            int $i$a$-mapIndexed-VehicleReticleSpec$parseFamily$readouts$1 = 0;
            String at = where + " Readouts[" + var16 + "]";
            JsonObject var29 = element instanceof JsonObject ? (JsonObject)element : null;
            if ((element instanceof JsonObject ? (JsonObject)element : null) == null) {
               throw new VehicleReticleFormatException(at + " is not an object");
            }

            JsonObject r = var29;
            VehicleReticleSpec var30 = INSTANCE;
            String[] pos = new String[]{"At", "Size", "Align", "Format"};
            var30.keys(r, at, SetsKt.setOf(pos), SetsKt.setOf("Ink"));
            List posx = INSTANCE.numbers(r, "At", at, 2);
            String format = INSTANCE.string(r, "Format");
            List unknown = SequencesKt.toList(
               SequencesKt.filter(
                  SequencesKt.map(Regex.findAll$default(PLACEHOLDER, format, 0, 2, null), VehicleReticleSpec::parseFamily$lambda$2$lambda$0),
                  VehicleReticleSpec::parseFamily$lambda$2$lambda$1
               )
            );
            if (!unknown.isEmpty()) {
               throw new VehicleReticleFormatException(at + ": unknown placeholder(s) " + unknown + " in '" + format + "'");
            }

            destination$iv$iv.add(
               new ReticleReadout(
                  ((Number)posx.get(0)).doubleValue(),
                  ((Number)posx.get(1)).doubleValue(),
                  INSTANCE.positive(r, "Size", at),
                  INSTANCE.align(r, at),
                  format,
                  r.has("Ink") ? INSTANCE.color(r, "Ink", at) : null
               )
            );
         }

         List readouts = (List)destination$iv$iv;
         return new VehicleReticleFamily(
            idx,
            this.string(root, "Title"),
            scale,
            this.positive(root, "Stroke", where),
            this.colors(this.obj(root, "Day", where), where + " Day"),
            this.colors(this.obj(root, "Thermal", where), where + " Thermal"),
            this.marks(this.array(root, "Marks", where), where + " Marks", scale instanceof ReticleScale.Angular),
            this.marks(this.array(root, "DayMarks", where), where + " DayMarks", scale instanceof ReticleScale.Angular),
            this.marks(this.array(root, "ThermalMarks", where), where + " ThermalMarks", scale instanceof ReticleScale.Angular),
            readouts
         );
      }
   }

   private final ReticleTextAlign align(JsonObject o, String where) {
      String a = this.string(o, "Align");
      ReticleTextAlign var10000;
      switch (a.hashCode()) {
         case 2364455:
            if (!a.equals("Left")) {
               throw new VehicleReticleFormatException(where + ": Align '" + a + "' is not Left, Center or Right");
            }

            var10000 = ReticleTextAlign.LEFT;
            break;
         case 78959100:
            if (!a.equals("Right")) {
               throw new VehicleReticleFormatException(where + ": Align '" + a + "' is not Left, Center or Right");
            }

            var10000 = ReticleTextAlign.RIGHT;
            break;
         case 2014820469:
            if (a.equals("Center")) {
               var10000 = ReticleTextAlign.CENTER;
               break;
            }

            throw new VehicleReticleFormatException(where + ": Align '" + a + "' is not Left, Center or Right");
         default:
            throw new VehicleReticleFormatException(where + ": Align '" + a + "' is not Left, Center or Right");
      }

      return var10000;
   }

   @NotNull
   public final List<VehicleReticleAssignment> parseAssignments(@NotNull Reader reader, @NotNull Set<String> families) {
      Intrinsics.checkNotNullParameter(reader, "reader");
      Intrinsics.checkNotNullParameter(families, "families");
      JsonObject root = this.rootObject(reader);
      String[] seen = new String[]{"Schema", "Vehicles"};
      keys$default(this, root, "assignments", SetsKt.setOf(seen), null, 8, null);
      this.schema(root, 3);
      HashSet seenx = new HashSet();
      Iterable $this$mapIndexed$iv = (Iterable)this.array(root, "Vehicles", "assignments");
      int $i$f$mapIndexed = 0;
      var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$mapIndexed$iv, 10));
      int $i$f$mapIndexedTo = 0;
      int index$iv$iv = 0;

      for (Object item$iv$iv : $this$mapIndexed$iv) {
         int var13 = index$iv$iv++;
         if (var13 < 0) {
            CollectionsKt.throwIndexOverflow();
         }

         JsonElement element = (JsonElement)item$iv$iv;
         int $i$a$-mapIndexed-VehicleReticleSpec$parseAssignments$1 = 0;
         String where = "Vehicles[" + var13 + "]";
         JsonObject var10000 = element instanceof JsonObject ? (JsonObject)element : null;
         if ((element instanceof JsonObject ? (JsonObject)element : null) == null) {
            throw new VehicleReticleFormatException(where + " is not an object");
         }

         JsonObject entry = var10000;
         VehicleReticleSpec var43 = INSTANCE;
         String[] id = new String[]{"ID", "Seats"};
         keys$default(var43, entry, where, SetsKt.setOf(id), null, 8, null);
         String idx = INSTANCE.string(entry, "ID");
         if (!VEHICLE_ID.matches(idx)) {
            throw new VehicleReticleFormatException(where + " ID '" + idx + "' is not a resource id");
         }

         if (!seenx.add(idx)) {
            throw new VehicleReticleFormatException(where + " ID " + idx + " is listed twice");
         }

         JsonArray seatArray = INSTANCE.array(entry, "Seats", where + " " + idx);
         if (seatArray.size() == 0) {
            throw new VehicleReticleFormatException(where + " " + idx + ": Seats is empty");
         }

         LinkedHashMap seats = new LinkedHashMap();
         Iterator var22 = ((Iterable)seatArray).iterator();
         int var23 = 0;

         while (var22.hasNext()) {
            int seatIndex = var23++;
            JsonElement seatElement = (JsonElement)var22.next();
            String at = where + " " + idx + " Seats[" + seatIndex + "]";
            var10000 = seatElement instanceof JsonObject ? (JsonObject)seatElement : null;
            if ((seatElement instanceof JsonObject ? (JsonObject)seatElement : null) == null) {
               throw new VehicleReticleFormatException(at + " is not an object");
            }

            JsonObject s = var10000;
            VehicleReticleSpec var45 = INSTANCE;
            String[] seat = new String[]{"Seat", "Family", "Sight"};
            var45.keys(s, at, SetsKt.setOf(seat), SetsKt.setOf("Weapons"));
            int seatx = INSTANCE.seatNumber(s, at);
            LinkedHashMap weapons = new LinkedHashMap();
            if (s.has("Weapons")) {
               JsonArray list = INSTANCE.array(s, "Weapons", at);
               if (list.size() == 0) {
                  throw new VehicleReticleFormatException(at + ": Weapons is empty (leave it out instead)");
               }

               Iterator var31 = ((Iterable)list).iterator();
               int var32 = 0;

               while (var31.hasNext()) {
                  int weaponIndex = var32++;
                  JsonElement weaponElement = (JsonElement)var31.next();
                  String wat = at + " Weapons[" + weaponIndex + "]";
                  var10000 = weaponElement instanceof JsonObject ? (JsonObject)weaponElement : null;
                  if ((weaponElement instanceof JsonObject ? (JsonObject)weaponElement : null) == null) {
                     throw new VehicleReticleFormatException(wat + " is not an object");
                  }

                  JsonObject w = var10000;
                  VehicleReticleSpec var47 = INSTANCE;
                  String[] name = new String[]{"Weapon", "Family", "Sight"};
                  keys$default(var47, w, wat, SetsKt.setOf(name), null, 8, null);
                  String namex = INSTANCE.string(w, "Weapon");
                  if (weapons.put(namex, INSTANCE.sight(w, wat, families)) != null) {
                     throw new VehicleReticleFormatException(wat + ": weapon '" + namex + "' is listed twice");
                  }
               }
            }

            if (seats.put(seatx, new VehicleReticleSeat(seatx, INSTANCE.sight(s, at, families), weapons)) != null) {
               throw new VehicleReticleFormatException(at + ": seat " + seatx + " is listed twice");
            }
         }

         destination$iv$iv.add(new VehicleReticleAssignment(idx, seats));
      }

      return (List<VehicleReticleAssignment>)destination$iv$iv;
   }

   private final ReticleSight sight(JsonObject o, String where, Set<String> families) {
      String family = this.string(o, "Family");
      if (!families.contains(family)) {
         throw new VehicleReticleFormatException(where + " names unknown family '" + family + "'");
      } else {
         return new ReticleSight(family, this.string(o, "Sight"));
      }
   }

   private final int seatNumber(JsonObject o, String where) {
      double v = this.number(o, "Seat", where);
      if (!(v < 0.0) && v == Math.floor(v) && !(v > 255.0)) {
         return (int)v;
      } else {
         throw new VehicleReticleFormatException(where + ": Seat " + v + " is not a seat index");
      }
   }

   private final JsonObject rootObject(Reader reader) {
      JsonElement root = JsonParser.parseReader(reader);
      JsonObject var10000 = root instanceof JsonObject ? (JsonObject)root : null;
      if ((root instanceof JsonObject ? (JsonObject)root : null) == null) {
         throw new VehicleReticleFormatException("top level is not a JSON object");
      } else {
         return var10000;
      }
   }

   private final void schema(JsonObject root, int expected) {
      double schema = this.number(root, "Schema", "file");
      if (schema != expected) {
         throw new VehicleReticleFormatException("Schema " + schema + ", expected " + expected);
      }
   }

   private final void keys(JsonObject o, String where, Set<String> required, Set<String> optional) {
      Set var10000 = o.keySet();
      Intrinsics.checkNotNullExpressionValue(var10000, "keySet(...)");
      Set unknown = SetsKt.minus(SetsKt.minus(var10000, required), optional);
      if (!unknown.isEmpty()) {
         throw new VehicleReticleFormatException(where + ": unknown key(s) " + CollectionsKt.sorted(unknown));
      } else {
         Set var10001 = o.keySet();
         Intrinsics.checkNotNullExpressionValue(var10001, "keySet(...)");
         Set missing = SetsKt.minus(required, var10001);
         if (!missing.isEmpty()) {
            throw new VehicleReticleFormatException(where + ": missing key(s) " + CollectionsKt.sorted(missing));
         }
      }
   }

   // $VF: synthetic method
   static void keys$default(VehicleReticleSpec var0, JsonObject var1, String var2, Set var3, Set var4, int var5, Object var6) {
      if ((var5 & 8) != 0) {
         var4 = SetsKt.emptySet();
      }

      var0.keys(var1, var2, var3, var4);
   }

   private final JsonElement primitive(JsonObject o, String key, String where) {
      JsonElement var10000 = o.get(key);
      if (var10000 != null) {
         JsonElement var4 = var10000;
         int $i$a$-takeIf-VehicleReticleSpec$primitive$1 = 0;
         var10000 = var4.isJsonPrimitive() ? var4 : null;
         if (var10000 != null) {
            return var10000;
         }
      }

      throw new VehicleReticleFormatException(where + ": " + key + " is not a value");
   }

   private final String string(JsonObject o, String key) {
      JsonPrimitive p = this.primitive(o, key, key).getAsJsonPrimitive();
      if (!p.isString()) {
         throw new VehicleReticleFormatException(key + " is not a string");
      } else {
         String var4 = p.getAsString();
         int $i$a$-takeIf-VehicleReticleSpec$string$1 = 0;
         Intrinsics.checkNotNull(var4);
         String var10000 = !StringsKt.isBlank(var4) ? var4 : null;
         if (var10000 == null) {
            throw new VehicleReticleFormatException(key + " is blank");
         } else {
            return var10000;
         }
      }
   }

   private final double number(JsonObject o, String key, String where) {
      JsonPrimitive p = this.primitive(o, key, where).getAsJsonPrimitive();
      if (!p.isNumber()) {
         throw new VehicleReticleFormatException(where + ": " + key + " is not a number");
      } else {
         return this.finite(p.getAsDouble(), where + ": " + key);
      }
   }

   private final double positive(JsonObject o, String key, String where) {
      double var4 = this.number(o, key, where);
      int $i$a$-also-VehicleReticleSpec$positive$1 = 0;
      if (var4 <= 0.0) {
         throw new VehicleReticleFormatException(where + ": " + key + " must be > 0");
      } else {
         return var4;
      }
   }

   private final double finite(double v, String what) {
      Double var4 = v;
      double it = var4.doubleValue();
      int $i$a$-takeIf-VehicleReticleSpec$finite$1 = 0;
      Double var10000 = !Double.isInfinite(it) && !Double.isNaN(it) ? var4 : null;
      if (var10000 != null) {
         return var10000;
      } else {
         throw new VehicleReticleFormatException(what + " is not finite");
      }
   }

   private final JsonObject obj(JsonObject o, String key, String where) {
      JsonElement var4 = o.get(key);
      JsonObject var10000 = var4 instanceof JsonObject ? (JsonObject)var4 : null;
      if ((var4 instanceof JsonObject ? (JsonObject)var4 : null) == null) {
         throw new VehicleReticleFormatException(where + ": " + key + " is not an object");
      } else {
         return var10000;
      }
   }

   private final JsonArray array(JsonObject o, String key, String where) {
      JsonElement var4 = o.get(key);
      JsonArray var10000 = var4 instanceof JsonArray ? (JsonArray)var4 : null;
      if ((var4 instanceof JsonArray ? (JsonArray)var4 : null) == null) {
         throw new VehicleReticleFormatException(where + ": " + key + " is not an array");
      } else {
         return var10000;
      }
   }

   private final List<Double> numbers(JsonObject o, String key, String where, Integer count) {
      Iterable $this$map$iv = (Iterable)this.array(o, key, where);
      int $i$f$map = 0;
      var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$iv, 10));
      int $i$f$mapTo = 0;

      for (Object item$iv$iv : $this$map$iv) {
         JsonElement it = (JsonElement)item$iv$iv;
         int $i$a$-map-VehicleReticleSpec$numbers$values$1 = 0;
         if (!it.isJsonPrimitive() || !it.getAsJsonPrimitive().isNumber()) {
            throw new VehicleReticleFormatException(where + ": " + key + " holds a non-number");
         }

         destination$iv$iv.add(INSTANCE.finite(it.getAsDouble(), where + ": " + key));
      }

      List values = (List)destination$iv$iv;
      if (count != null && values.size() != count) {
         throw new VehicleReticleFormatException(where + ": " + key + " needs " + count + " numbers, has " + values.size());
      } else {
         return values;
      }
   }

   // $VF: synthetic method
   static List numbers$default(VehicleReticleSpec var0, JsonObject var1, String var2, String var3, Integer var4, int var5, Object var6) {
      if ((var5 & 8) != 0) {
         var4 = null;
      }

      return var0.numbers(var1, var2, var3, var4);
   }

   private final ReticleColors colors(JsonObject o, String where) {
      String[] var3 = new String[]{"Ink", "Halo"};
      keys$default(this, o, where, SetsKt.setOf(var3), null, 8, null);
      return new ReticleColors(this.color(o, "Ink", where), this.color(o, "Halo", where));
   }

   private final int color(JsonObject o, String key, String where) {
      String s = this.string(o, key);
      if (!COLOR.matches(s)) {
         throw new VehicleReticleFormatException(where + ": " + key + " '" + s + "' is not #AARRGGBB");
      } else {
         String var10000 = s.substring(1);
         Intrinsics.checkNotNullExpressionValue(var10000, "substring(...)");
         return (int)Long.parseLong(var10000, CharsKt.checkRadix(16));
      }
   }

   private final ReticleAnchor anchor(JsonObject o, String where, boolean angular) {
      String a = this.string(o, "Anchor");
      if (!Intrinsics.areEqual(a, "Bore")) {
         throw new VehicleReticleFormatException(where + ": Anchor '" + a + "' is not Bore (a mark fixed to the aim point has no Anchor key)");
      } else if (!angular) {
         throw new VehicleReticleFormatException(where + ": Anchor needs an angular Scale (a UnitsPerScreen family has no angle to lift a mark by)");
      } else {
         return ReticleAnchor.BORE;
      }
   }

   private final List<ReticleMark> marks(JsonArray array, String where, boolean angular) {
      Iterable $this$mapIndexed$iv = (Iterable)array;
      int $i$f$mapIndexed = 0;
      var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$mapIndexed$iv, 10));
      int $i$f$mapIndexedTo = 0;
      int index$iv$iv = 0;

      for (Object item$iv$iv : $this$mapIndexed$iv) {
         int var12 = index$iv$iv++;
         if (var12 < 0) {
            CollectionsKt.throwIndexOverflow();
         }

         JsonElement element = (JsonElement)item$iv$iv;
         int $i$a$-mapIndexed-VehicleReticleSpec$marks$1 = 0;
         String at = where + "[" + var12 + "]";
         JsonObject var10000 = element instanceof JsonObject ? (JsonObject)element : null;
         if ((element instanceof JsonObject ? (JsonObject)element : null) == null) {
            throw new VehicleReticleFormatException(at + " is not an object");
         }

         JsonObject m = var10000;
         Integer ink = m.has("Ink") ? INSTANCE.color(m, "Ink", at) : null;
         ReticleAnchor anchor = m.has("Anchor") ? INSTANCE.anchor(m, at, angular) : ReticleAnchor.AIM;
         ReticleMark var39;
         if (m.has("Line")) {
            VehicleReticleSpec var38 = INSTANCE;
            Set var10003 = SetsKt.setOf("Line");
            String[] pos = new String[]{"Weight", "Ink", "Anchor"};
            var38.keys(m, at, var10003, SetsKt.setOf(pos));
            List v = INSTANCE.numbers(m, "Line", at, 4);
            if (((Number)v.get(0)).doubleValue() == ((Number)v.get(2)).doubleValue() && ((Number)v.get(1)).doubleValue() == ((Number)v.get(3)).doubleValue()) {
               throw new VehicleReticleFormatException(at + ": Line has zero length");
            }

            var39 = new ReticleMark.Line(
               ((Number)v.get(0)).doubleValue(),
               ((Number)v.get(1)).doubleValue(),
               ((Number)v.get(2)).doubleValue(),
               ((Number)v.get(3)).doubleValue(),
               marks$lambda$9$weight(m, at),
               ink,
               anchor
            );
         } else if (m.has("Path")) {
            VehicleReticleSpec var40 = INSTANCE;
            Set var44 = SetsKt.setOf("Path");
            String[] var29 = new String[]{"Weight", "Ink", "Anchor"};
            var40.keys(m, at, var44, SetsKt.setOf(var29));
            List v = numbers$default(INSTANCE, m, "Path", at, null, 8, null);
            if (v.size() < 4 || v.size() % 2 != 0) {
               throw new VehicleReticleFormatException(at + ": Path needs an even count of at least 4 numbers");
            }

            IntProgression var21 = RangesKt.step((IntProgression)RangesKt.until(0, v.size() - 2), 2);
            int i = var21.getFirst();
            int var23 = var21.getLast();
            int var24 = var21.getStep();
            if (var24 > 0 && i <= var23 || var24 < 0 && var23 <= i) {
               while (true) {
                  if (((Number)v.get(i)).doubleValue() == ((Number)v.get(i + 2)).doubleValue()
                     && ((Number)v.get(i + 1)).doubleValue() == ((Number)v.get(i + 3)).doubleValue()) {
                     throw new VehicleReticleFormatException(at + ": Path repeats point " + i / 2);
                  }

                  if (i == var23) {
                     break;
                  }

                  i += var24;
               }
            }

            var39 = new ReticleMark.Path(v, marks$lambda$9$weight(m, at), ink, anchor);
         } else if (m.has("Circle")) {
            VehicleReticleSpec var41 = INSTANCE;
            Set var45 = SetsKt.setOf("Circle");
            String[] var31 = new String[]{"Weight", "Ink", "Anchor"};
            var41.keys(m, at, var45, SetsKt.setOf(var31));
            List vx = INSTANCE.numbers(m, "Circle", at, 3);
            if (((Number)vx.get(2)).doubleValue() <= 0.0) {
               throw new VehicleReticleFormatException(at + ": Circle radius must be > 0");
            }

            var39 = new ReticleMark.Circle(
               ((Number)vx.get(0)).doubleValue(),
               ((Number)vx.get(1)).doubleValue(),
               ((Number)vx.get(2)).doubleValue(),
               marks$lambda$9$weight(m, at),
               ink,
               anchor
            );
         } else if (m.has("Triangle")) {
            VehicleReticleSpec var42 = INSTANCE;
            Set var46 = SetsKt.setOf("Triangle");
            String[] var33 = new String[]{"Ink", "Anchor"};
            var42.keys(m, at, var46, SetsKt.setOf(var33));
            List vx = INSTANCE.numbers(m, "Triangle", at, 6);
            double area = (((Number)vx.get(2)).doubleValue() - ((Number)vx.get(0)).doubleValue())
                  * (((Number)vx.get(5)).doubleValue() - ((Number)vx.get(1)).doubleValue())
               - (((Number)vx.get(4)).doubleValue() - ((Number)vx.get(0)).doubleValue())
                  * (((Number)vx.get(3)).doubleValue() - ((Number)vx.get(1)).doubleValue());
            if (area == 0.0) {
               throw new VehicleReticleFormatException(at + ": Triangle has no area");
            }

            var39 = new ReticleMark.Triangle(vx, ink, anchor);
         } else {
            if (!m.has("Text")) {
               throw new VehicleReticleFormatException(at + ": no Line, Path, Circle, Triangle or Text (keys " + m.keySet() + ")");
            }

            VehicleReticleSpec var43 = INSTANCE;
            String[] var35 = new String[]{"Text", "At", "Size", "Align"};
            Set var47 = SetsKt.setOf(var35);
            var35 = new String[]{"Ink", "Anchor"};
            var43.keys(m, at, var47, SetsKt.setOf(var35));
            List pos = INSTANCE.numbers(m, "At", at, 2);
            var39 = new ReticleMark.Text(
               INSTANCE.string(m, "Text"),
               ((Number)pos.get(0)).doubleValue(),
               ((Number)pos.get(1)).doubleValue(),
               INSTANCE.positive(m, "Size", at),
               INSTANCE.align(m, at),
               ink,
               anchor
            );
         }

         destination$iv$iv.add(var39);
      }

      return (List<ReticleMark>)destination$iv$iv;
   }

   private static final String parseFamily$lambda$2$lambda$0(MatchResult it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return it.getValue();
   }

   private static final boolean parseFamily$lambda$2$lambda$1(String it) {
      Intrinsics.checkNotNullParameter(it, "it");
      return !PLACEHOLDERS.contains(it);
   }

   private static final double marks$lambda$9$weight(JsonObject m, String at) {
      return m.has("Weight") ? INSTANCE.positive(m, "Weight", at) : 1.0;
   }

   static {
      String[] var0 = new String[]{"{range}", "{zoom}"};
      PLACEHOLDERS = SetsKt.setOf(var0);
   }
}
