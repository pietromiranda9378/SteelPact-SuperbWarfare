package com.atsuishio.superbwarfare.client.overlay.reticle

import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.google.gson.JsonPrimitive
import java.io.Reader
import java.util.ArrayList
import java.util.HashSet
import java.util.LinkedHashMap

public object VehicleReticleSpec {
   public const val FAMILY_SCHEMA: Int = 3
   public const val ASSIGNMENT_SCHEMA: Int = 3
   public final val FAMILY_ID: Regex = Regex("[a-z0-9_]+")
   public final val VEHICLE_ID: Regex = Regex("[a-z0-9_.-]+:[a-z0-9_./-]+")
   private final val COLOR: Regex = Regex("#[0-9A-Fa-f]{8}")
   private final val PLACEHOLDER: Regex = Regex("\\{[^}]*}")
   private final val PLACEHOLDERS: Set<String> = SetsKt.setOf(new java.lang.String[]{"{range}", "{zoom}"})

   public fun parseFamily(reader: Reader): VehicleReticleFamily {
      val root: JsonObject = this.rootObject(reader)
      keys$default(
         this,
         root,
         "family",
         SetsKt.setOf(new java.lang.String[]{"Schema", "Family", "Title", "Scale", "Stroke", "Day", "Thermal", "Marks", "DayMarks", "ThermalMarks", "Readouts"}),
         null,
         8,
         null
      )
      this.schema(root, 3)
      val var26: java.lang.String = this.string(root, "Family")
      if (!FAMILY_ID.matches(var26)) {
         throw VehicleReticleFormatException("Family '$var26' is not [a-z0-9_]+")
      } else {
         val where: java.lang.String = "family $var26"
         val scaleObject: JsonObject = this.obj(root, "Scale", where)
         val var10000: ReticleScale
         if (scaleObject.has("UnitsPerScreen")) {
            keys$default(this, scaleObject, "$where Scale", SetsKt.setOf("UnitsPerScreen"), null, 8, null)
            var10000 = ReticleScale.Screen(this.positive(scaleObject, "UnitsPerScreen", where))
         } else {
            keys$default(this, scaleObject, "$where Scale", SetsKt.setOf(new java.lang.String[]{"Units", "RatedMagnification"}), null, 8, null)
            var10000 = ReticleScale.Angular(
               ReticleUnit.Companion.of(this.string(scaleObject, "Units")), this.positive(scaleObject, "RatedMagnification", where)
            )
         }

         val `$this$mapIndexed$iv`: java.lang.Iterable = this.array(root, "Readouts", where) as java.lang.Iterable
         val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$mapIndexed$iv`, 10))
         var `index$iv$iv`: Int = 0

         for (Object item$iv$iv : $this$mapIndexed$iv) {
            val var16: Int = `index$iv$iv`++
            if (var16 < 0) {
               CollectionsKt.throwIndexOverflow()
            }

            val element: JsonElement = `item$iv$iv` as JsonElement
            val at: java.lang.String = "$where Readouts[$var16]"
            val var29: JsonObject = element as? JsonObject
            if ((element as? JsonObject) == null) {
               throw VehicleReticleFormatException("$at is not an object")
            }

            INSTANCE.keys(var29, at, SetsKt.setOf(new java.lang.String[]{"At", "Size", "Align", "Format"}), SetsKt.setOf("Ink"))
            val var28: java.util.List = INSTANCE.numbers(var29, "At", at, 2)
            val format: java.lang.String = INSTANCE.string(var29, "Format")
            val unknown: java.util.List = SequencesKt.toList(
               SequencesKt.filter(
                  SequencesKt.map(Regex.findAll$default(PLACEHOLDER, format, 0, 2, null), VehicleReticleSpec::parseFamily$lambda$2$lambda$0),
                  VehicleReticleSpec::parseFamily$lambda$2$lambda$1
               )
            )
            if (!unknown.isEmpty()) {
               throw VehicleReticleFormatException("$at: unknown placeholder(s) $unknown in '$format'")
            }

            `destination$iv$iv`.add(
               ReticleReadout(
                  (var28.get(0) as java.lang.Number).doubleValue(),
                  (var28.get(1) as java.lang.Number).doubleValue(),
                  INSTANCE.positive(var29, "Size", at),
                  INSTANCE.align(var29, at),
                  format,
                  if (var29.has("Ink")) INSTANCE.color(var29, "Ink", at) else null
               )
            )
         }

         return VehicleReticleFamily(
            var26,
            this.string(root, "Title"),
            var10000,
            this.positive(root, "Stroke", where),
            this.colors(this.obj(root, "Day", where), "$where Day"),
            this.colors(this.obj(root, "Thermal", where), "$where Thermal"),
            this.marks(this.array(root, "Marks", where), "$where Marks", var10000 is ReticleScale.Angular),
            this.marks(this.array(root, "DayMarks", where), "$where DayMarks", var10000 is ReticleScale.Angular),
            this.marks(this.array(root, "ThermalMarks", where), "$where ThermalMarks", var10000 is ReticleScale.Angular),
            `destination$iv$iv` as MutableList<ReticleReadout>
         )
      }
   }

   private fun align(o: JsonObject, where: String): ReticleTextAlign {
      val a: java.lang.String = this.string(o, "Align")
      var var10000: ReticleTextAlign
      switch (a.hashCode()) {
         case 2364455:
            if (!a.equals("Left")) {
               throw VehicleReticleFormatException("$where: Align '$a' is not Left, Center or Right")
            }

            var10000 = ReticleTextAlign.LEFT
            break
         case 78959100:
            if (!a.equals("Right")) {
               throw VehicleReticleFormatException("$where: Align '$a' is not Left, Center or Right")
            }

            var10000 = ReticleTextAlign.RIGHT
            break
         case 2014820469:
            if (a.equals("Center")) {
               var10000 = ReticleTextAlign.CENTER
               break
            }

            throw VehicleReticleFormatException("$where: Align '$a' is not Left, Center or Right")
         default:
            throw VehicleReticleFormatException("$where: Align '$a' is not Left, Center or Right")
      }

      return var10000
   }

   public fun parseAssignments(reader: Reader, families: Set<String>): List<VehicleReticleAssignment> {
      val root: JsonObject = this.rootObject(reader)
      keys$default(this, root, "assignments", SetsKt.setOf(new java.lang.String[]{"Schema", "Vehicles"}), null, 8, null)
      this.schema(root, 3)
      val var39: HashSet = HashSet()
      val `$this$mapIndexed$iv`: java.lang.Iterable = this.array(root, "Vehicles", "assignments") as java.lang.Iterable
      val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$mapIndexed$iv`, 10))
      var `index$iv$iv`: Int = 0

      for (Object item$iv$iv : $this$mapIndexed$iv) {
         val var13: Int = `index$iv$iv`++
         if (var13 < 0) {
            CollectionsKt.throwIndexOverflow()
         }

         val element: JsonElement = `item$iv$iv` as JsonElement
         val where: java.lang.String = "Vehicles[$var13]"
         var var10000: JsonObject = element as? JsonObject
         if ((element as? JsonObject) == null) {
            throw VehicleReticleFormatException("$where is not an object")
         }

         keys$default(INSTANCE, var10000, where, SetsKt.setOf(new java.lang.String[]{"ID", "Seats"}), null, 8, null)
         val var40: java.lang.String = INSTANCE.string(var10000, "ID")
         if (!VEHICLE_ID.matches(var40)) {
            throw VehicleReticleFormatException("$where ID '$var40' is not a resource id")
         }

         if (!var39.add(var40)) {
            throw VehicleReticleFormatException("$where ID $var40 is listed twice")
         }

         val seatArray: JsonArray = INSTANCE.array(var10000, "Seats", "$where $var40")
         if (seatArray.size() == 0) {
            throw VehicleReticleFormatException("$where $var40: Seats is empty")
         }

         val seats: LinkedHashMap = LinkedHashMap()
         val var22: java.util.Iterator = (seatArray as java.lang.Iterable).iterator()
         var var23: Int = 0

         while (var22.hasNext()) {
            val seatIndex: Int = var23++
            val seatElement: JsonElement = var22.next() as JsonElement
            val at: java.lang.String = "$where $var40 Seats[$seatIndex]"
            var10000 = seatElement as? JsonObject
            if ((seatElement as? JsonObject) == null) {
               throw VehicleReticleFormatException("$at is not an object")
            }

            INSTANCE.keys(var10000, at, SetsKt.setOf(new java.lang.String[]{"Seat", "Family", "Sight"}), SetsKt.setOf("Weapons"))
            val var41: Int = INSTANCE.seatNumber(var10000, at)
            val weapons: LinkedHashMap = LinkedHashMap()
            if (var10000.has("Weapons")) {
               val list: JsonArray = INSTANCE.array(var10000, "Weapons", at)
               if (list.size() == 0) {
                  throw VehicleReticleFormatException("$at: Weapons is empty (leave it out instead)")
               }

               val var31: java.util.Iterator = (list as java.lang.Iterable).iterator()
               var var32: Int = 0

               while (var31.hasNext()) {
                  val weaponIndex: Int = var32++
                  val weaponElement: JsonElement = var31.next() as JsonElement
                  val wat: java.lang.String = "$at Weapons[$weaponIndex]"
                  var10000 = weaponElement as? JsonObject
                  if ((weaponElement as? JsonObject) == null) {
                     throw VehicleReticleFormatException("$wat is not an object")
                  }

                  keys$default(INSTANCE, var10000, wat, SetsKt.setOf(new java.lang.String[]{"Weapon", "Family", "Sight"}), null, 8, null)
                  val var42: java.lang.String = INSTANCE.string(var10000, "Weapon")
                  if (weapons.put(var42, INSTANCE.sight(var10000, wat, families)) != null) {
                     throw VehicleReticleFormatException("$wat: weapon '$var42' is listed twice")
                  }
               }
            }

            if (seats.put(var41, VehicleReticleSeat(var41, INSTANCE.sight(var10000, at, families), weapons)) != null) {
               throw VehicleReticleFormatException("$at: seat $var41 is listed twice")
            }
         }

         `destination$iv$iv`.add(VehicleReticleAssignment(var40, seats))
      }

      return `destination$iv$iv` as MutableList<VehicleReticleAssignment>
   }

   private fun sight(o: JsonObject, where: String, families: Set<String>): ReticleSight {
      val family: java.lang.String = this.string(o, "Family")
      if (!families.contains(family)) {
         throw VehicleReticleFormatException("$where names unknown family '$family'")
      } else {
         return ReticleSight(family, this.string(o, "Sight"))
      }
   }

   private fun seatNumber(o: JsonObject, where: String): Int {
      val v: Double = this.number(o, "Seat", where)
      if (!(v < 0.0) && v == Math.floor(v) && !(v > 255.0)) {
         return v.toInt()
      } else {
         throw VehicleReticleFormatException("$where: Seat $v is not a seat index")
      }
   }

   private fun rootObject(reader: Reader): JsonObject {
      val root: JsonElement = JsonParser.parseReader(reader)
      val var10000: JsonObject = root as? JsonObject
      if ((root as? JsonObject) == null) {
         throw VehicleReticleFormatException("top level is not a JSON object")
      } else {
         return var10000
      }
   }

   private fun schema(root: JsonObject, expected: Int) {
      val schema: Double = this.number(root, "Schema", "file")
      if (schema != expected) {
         throw VehicleReticleFormatException("Schema $schema, expected $expected")
      }
   }

   private fun keys(o: JsonObject, where: String, required: Set<String>, optional: Set<String> = SetsKt.emptySet()) {
      val var10000: java.util.Set = o.keySet()
      val unknown: java.util.Set = SetsKt.minus(SetsKt.minus(var10000, required), optional)
      if (!unknown.isEmpty()) {
         throw VehicleReticleFormatException("$where: unknown key(s) ${CollectionsKt.sorted(unknown)}")
      } else {
         val var10001: java.util.Set = o.keySet()
         val missing: java.util.Set = SetsKt.minus(required, var10001)
         if (!missing.isEmpty()) {
            throw VehicleReticleFormatException("$where: missing key(s) ${CollectionsKt.sorted(missing)}")
         }
      }
   }

   private fun primitive(o: JsonObject, key: String, where: String): JsonElement {
      var var10000: JsonElement = o.get(key)
      if (var10000 != null) {
         var10000 = if (var10000.isJsonPrimitive()) var10000 else null
         if (var10000 != null) {
            return var10000
         }
      }

      throw VehicleReticleFormatException("$where: $key is not a value")
   }

   private fun string(o: JsonObject, key: String): String {
      val p: JsonPrimitive = this.primitive(o, key, key).getAsJsonPrimitive()
      if (!p.isString()) {
         throw VehicleReticleFormatException("$key is not a string")
      } else {
         val var4: java.lang.String = p.getAsString()
         val var10000: java.lang.String = if (!StringsKt.isBlank(var4)) var4 else null
         if (var10000 == null) {
            throw VehicleReticleFormatException("$key is blank")
         } else {
            return var10000
         }
      }
   }

   private fun number(o: JsonObject, key: String, where: String): Double {
      val p: JsonPrimitive = this.primitive(o, key, where).getAsJsonPrimitive()
      if (!p.isNumber()) {
         throw VehicleReticleFormatException("$where: $key is not a number")
      } else {
         return this.finite(p.getAsDouble(), "$where: $key")
      }
   }

   private fun positive(o: JsonObject, key: String, where: String): Double {
      val var4: Double = this.number(o, key, where)
      if (var4 <= 0.0) {
         throw VehicleReticleFormatException("$where: $key must be > 0")
      } else {
         return var4
      }
   }

   private fun finite(v: Double, what: String): Double {
      val var4: java.lang.Double = v
      val it: Double = var4.doubleValue()
      val var10000: java.lang.Double = if (!java.lang.Double.isInfinite(it) && !java.lang.Double.isNaN(it)) var4 else null
      if (var10000 != null) {
         return var10000
      } else {
         throw VehicleReticleFormatException("$what is not finite")
      }
   }

   private fun obj(o: JsonObject, key: String, where: String): JsonObject {
      val var4: JsonElement = o.get(key)
      val var10000: JsonObject = var4 as? JsonObject
      if ((var4 as? JsonObject) == null) {
         throw VehicleReticleFormatException("$where: $key is not an object")
      } else {
         return var10000
      }
   }

   private fun array(o: JsonObject, key: String, where: String): JsonArray {
      val var4: JsonElement = o.get(key)
      val var10000: JsonArray = var4 as? JsonArray
      if ((var4 as? JsonArray) == null) {
         throw VehicleReticleFormatException("$where: $key is not an array")
      } else {
         return var10000
      }
   }

   private fun numbers(o: JsonObject, key: String, where: String, count: Int? = null): List<Double> {
      val `$this$map$iv`: java.lang.Iterable = this.array(o, key, where) as java.lang.Iterable
      val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$iv`, 10))

      for (Object item$iv$iv : $this$map$iv) {
         val it: JsonElement = `item$iv$iv` as JsonElement
         if (!(`item$iv$iv` as JsonElement).isJsonPrimitive() || !(`item$iv$iv` as JsonElement).getAsJsonPrimitive().isNumber()) {
            throw VehicleReticleFormatException("$where: $key holds a non-number")
         }

         `destination$iv$iv`.add(INSTANCE.finite(it.getAsDouble(), "$where: $key"))
      }

      val values: java.util.List = `destination$iv$iv` as java.util.List
      if (count != null && (`destination$iv$iv` as java.util.List).size() != count) {
         throw VehicleReticleFormatException("$where: $key needs $count numbers, has ${values.size()}")
      } else {
         return values
      }
   }

   private fun colors(o: JsonObject, where: String): ReticleColors {
      keys$default(this, o, where, SetsKt.setOf(new java.lang.String[]{"Ink", "Halo"}), null, 8, null)
      return ReticleColors(this.color(o, "Ink", where), this.color(o, "Halo", where))
   }

   private fun color(o: JsonObject, key: String, where: String): Int {
      val s: java.lang.String = this.string(o, key)
      if (!COLOR.matches(s)) {
         throw VehicleReticleFormatException("$where: $key '$s' is not #AARRGGBB")
      } else {
         val var10000: java.lang.String = s.substring(1)
         return java.lang.Long.parseLong.toInt()(var10000, CharsKt.checkRadix(16))
      }
   }

   private fun anchor(o: JsonObject, where: String, angular: Boolean): ReticleAnchor {
      val a: java.lang.String = this.string(o, "Anchor")
      if (!(a == "Bore")) {
         throw VehicleReticleFormatException("$where: Anchor '$a' is not Bore (a mark fixed to the aim point has no Anchor key)")
      } else if (!angular) {
         throw VehicleReticleFormatException("$where: Anchor needs an angular Scale (a UnitsPerScreen family has no angle to lift a mark by)")
      } else {
         return ReticleAnchor.BORE
      }
   }

   private fun marks(array: JsonArray, where: String, angular: Boolean): List<ReticleMark> {
      val `$this$mapIndexed$iv`: java.lang.Iterable = array as java.lang.Iterable
      val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(array as java.lang.Iterable, 10))
      var `index$iv$iv`: Int = 0

      for (Object item$iv$iv : $this$mapIndexed$iv) {
         val var12: Int = `index$iv$iv`++
         if (var12 < 0) {
            CollectionsKt.throwIndexOverflow()
         }

         val element: JsonElement = `item$iv$iv` as JsonElement
         val at: java.lang.String = "$where[$var12]"
         val var10000: JsonObject = element as? JsonObject
         if ((element as? JsonObject) == null) {
            throw VehicleReticleFormatException("$at is not an object")
         }

         val ink: Int = if (var10000.has("Ink")) INSTANCE.color(var10000, "Ink", at) else null
         val anchor: ReticleAnchor = if (var10000.has("Anchor")) INSTANCE.anchor(var10000, at, angular) else ReticleAnchor.AIM
         val var39: ReticleMark
         if (var10000.has("Line")) {
            INSTANCE.keys(var10000, at, SetsKt.setOf("Line"), SetsKt.setOf(new java.lang.String[]{"Weight", "Ink", "Anchor"}))
            val var28: java.util.List = INSTANCE.numbers(var10000, "Line", at, 4)
            if ((var28.get(0) as java.lang.Number).doubleValue() == (var28.get(2) as java.lang.Number).doubleValue()
               && (var28.get(1) as java.lang.Number).doubleValue() == (var28.get(3) as java.lang.Number).doubleValue()) {
               throw VehicleReticleFormatException("$at: Line has zero length")
            }

            var39 = ReticleMark.Line(
               (var28.get(0) as java.lang.Number).doubleValue(),
               (var28.get(1) as java.lang.Number).doubleValue(),
               (var28.get(2) as java.lang.Number).doubleValue(),
               (var28.get(3) as java.lang.Number).doubleValue(),
               marks$lambda$9$weight(var10000, at),
               ink,
               anchor
            )
         } else if (var10000.has("Path")) {
            INSTANCE.keys(var10000, at, SetsKt.setOf("Path"), SetsKt.setOf(new java.lang.String[]{"Weight", "Ink", "Anchor"}))
            val var30: java.util.List = numbers$default(INSTANCE, var10000, "Path", at, null, 8, null)
            if (var30.size() < 4 || var30.size() % 2 != 0) {
               throw VehicleReticleFormatException("$at: Path needs an even count of at least 4 numbers")
            }

            val var21: IntProgression = RangesKt.step(RangesKt.until(0, var30.size() - 2) as IntProgression, 2)
            var i: Int = var21.getFirst()
            val var23: Int = var21.getLast()
            val var24: Int = var21.getStep()
            if (var24 > 0 && i <= var23 || var24 < 0 && var23 <= i) {
               while (true) {
                  if ((var30.get(i) as java.lang.Number).doubleValue() == (var30.get(i + 2) as java.lang.Number).doubleValue()
                     && (var30.get(i + 1) as java.lang.Number).doubleValue() == (var30.get(i + 3) as java.lang.Number).doubleValue()) {
                     throw VehicleReticleFormatException("$at: Path repeats point ${i / 2}")
                  }

                  if (i == var23) {
                     break
                  }

                  i += var24
               }
            }

            var39 = ReticleMark.Path(var30, marks$lambda$9$weight(var10000, at), ink, anchor)
         } else if (var10000.has("Circle")) {
            INSTANCE.keys(var10000, at, SetsKt.setOf("Circle"), SetsKt.setOf(new java.lang.String[]{"Weight", "Ink", "Anchor"}))
            val vx: java.util.List = INSTANCE.numbers(var10000, "Circle", at, 3)
            if ((vx.get(2) as java.lang.Number).doubleValue() <= 0.0) {
               throw VehicleReticleFormatException("$at: Circle radius must be > 0")
            }

            var39 = ReticleMark.Circle(
               (vx.get(0) as java.lang.Number).doubleValue(),
               (vx.get(1) as java.lang.Number).doubleValue(),
               (vx.get(2) as java.lang.Number).doubleValue(),
               marks$lambda$9$weight(var10000, at),
               ink,
               anchor
            )
         } else if (var10000.has("Triangle")) {
            INSTANCE.keys(var10000, at, SetsKt.setOf("Triangle"), SetsKt.setOf(new java.lang.String[]{"Ink", "Anchor"}))
            val vx: java.util.List = INSTANCE.numbers(var10000, "Triangle", at, 6)
            if (((vx.get(2) as java.lang.Number).doubleValue() - (vx.get(0) as java.lang.Number).doubleValue())
                     * ((vx.get(5) as java.lang.Number).doubleValue() - (vx.get(1) as java.lang.Number).doubleValue())
                  - ((vx.get(4) as java.lang.Number).doubleValue() - (vx.get(0) as java.lang.Number).doubleValue())
                     * ((vx.get(3) as java.lang.Number).doubleValue() - (vx.get(1) as java.lang.Number).doubleValue())
               == 0.0) {
               throw VehicleReticleFormatException("$at: Triangle has no area")
            }

            var39 = ReticleMark.Triangle(vx, ink, anchor)
         } else {
            if (!var10000.has("Text")) {
               throw VehicleReticleFormatException("$at: no Line, Path, Circle, Triangle or Text (keys ${var10000.keySet()})")
            }

            INSTANCE.keys(
               var10000, at, SetsKt.setOf(new java.lang.String[]{"Text", "At", "Size", "Align"}), SetsKt.setOf(new java.lang.String[]{"Ink", "Anchor"})
            )
            val var37: java.util.List = INSTANCE.numbers(var10000, "At", at, 2)
            var39 = ReticleMark.Text(
               INSTANCE.string(var10000, "Text"),
               (var37.get(0) as java.lang.Number).doubleValue(),
               (var37.get(1) as java.lang.Number).doubleValue(),
               INSTANCE.positive(var10000, "Size", at),
               INSTANCE.align(var10000, at),
               ink,
               anchor
            )
         }

         `destination$iv$iv`.add(var39)
      }

      return `destination$iv$iv` as MutableList<ReticleMark>
   }

   @JvmStatic
   fun `parseFamily$lambda$2$lambda$0`(it: MatchResult): java.lang.String {
      return it.getValue()
   }

   @JvmStatic
   fun `parseFamily$lambda$2$lambda$1`(it: java.lang.String): Boolean {
      return !PLACEHOLDERS.contains(it)
   }

   @JvmStatic
   fun `marks$lambda$9$weight`(m: JsonObject, at: java.lang.String): Double {
      return if (m.has("Weight")) INSTANCE.positive(m, "Weight", at) else 1.0
   }
}
