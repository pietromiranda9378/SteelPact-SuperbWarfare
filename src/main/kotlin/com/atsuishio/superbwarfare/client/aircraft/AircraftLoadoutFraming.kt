package com.atsuishio.superbwarfare.client.aircraft

import java.util.ArrayList
import kotlin.enums.EnumEntries
import net.minecraft.world.phys.Vec3

internal object AircraftLoadoutFraming {
   public const val PITCH: Float = 12.0F
   public const val MIN_PITCH: Float = -35.0F
   public const val EYE_CLEARANCE_BLOCKS: Double = 0.5
   private const val PITCH_SEARCH_STEPS: Int = 24
   public const val ORBIT_MIN_PITCH: Float = -60.0F
   public const val ORBIT_MAX_PITCH: Float = 85.0F
   public const val WING_CENTERLINE_EPSILON: Double = 0.15
   public const val WING_VIEW_YAW_OFFSET: Float = 10.0F
   public const val STORE_DROP_CLEARANCE: Double = 0.65
   public const val GLIDE_DURATION_SECONDS: Double = 0.25

   public fun viewYawOffset(view: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutFraming.WingView): Float {
      var var10000: Float
      switch (AircraftLoadoutFraming.WhenMappings.$EnumSwitchMapping$0[view.ordinal()]) {
         case 1:
            var10000 = -10.0F
            break
         case 2:
            var10000 = 10.0F
            break
         case 3:
            var10000 = 0.0F
            break
         default:
            throw NoWhenBranchMatchedException()
      }

      return var10000
   }

   public fun boxCorners(box: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutFraming.LocalBox): List<Vec3> {
      val `$this$map$iv`: java.lang.Iterable = (IntRange(0, 7)) as java.lang.Iterable
      val `destination$iv$iv`: java.util.Collection = ArrayList(CollectionsKt.collectionSizeOrDefault(`$this$map$iv`, 10))
      val var7: java.util.Iterator = `$this$map$iv`.iterator()

      while (var7.hasNext()) {
         val `item$iv$iv`: Int = (var7 as IntIterator).nextInt()
         `destination$iv$iv`.add(
            Vec3(
               if ((`item$iv$iv` and 1) == 0) box.getMin().x else box.getMax().x,
               if ((`item$iv$iv` and 2) == 0) box.getMin().y else box.getMax().y,
               if ((`item$iv$iv` and 4) == 0) box.getMin().z else box.getMax().z
            )
         )
      }

      return `destination$iv$iv` as MutableList<Vec3>
   }

   public fun wingTarget(
      view: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutFraming.WingView,
      mountPoints: List<Vec3>,
      boxes: List<com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutFraming.LocalBox>,
      fuselageCenter: Vec3
   ): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutFraming.WingTarget {
      if (view === AircraftLoadoutFraming.WingView.FULL_AIRCRAFT) {
         val var99: java.util.Collection = mountPoints
         val `$this$flatMap$iv`: java.lang.Iterable = boxes
         val var39: java.util.Collection = ArrayList()

         for (Object element$iv$iv : $this$flatMap$iv) {
            CollectionsKt.addAll(var39, this.boxCorners(var49 as AircraftLoadoutFraming.LocalBox))
         }

         val var34: java.util.List = CollectionsKt.plus(var99, var39 as java.util.List)
         var var100: Vec3 = fuselageCenter
         val var35: java.util.Collection = var34
         val var10001: Any
         if (var34.isEmpty()) {
            var10001 = CollectionsKt.listOf(fuselageCenter)
            var100 = fuselageCenter
         } else {
            var10001 = var35
         }

         return AircraftLoadoutFraming.WingTarget(var100, var10001 as MutableList<Vec3>)
      } else {
         val sideSign: Double = if (view === AircraftLoadoutFraming.WingView.RIGHT_WING) -1.0 else 1.0
         val targetWingSide: Int = if (view === AircraftLoadoutFraming.WingView.RIGHT_WING) 2 else 1
         val centerlineMounts: java.lang.Iterable = mountPoints
         var wingBoxes: java.util.Collection = ArrayList()

         for (Object element$iv$iv : $this$filter$iv) {
            if ((localCenter as Vec3).x * sideSign > 0.15) {
               wingBoxes.add(localCenter)
            }
         }

         val wingMounts: java.util.List = wingBoxes as java.util.List
         val `$this$filter$ivx`: java.lang.Iterable = mountPoints
         var `destination$iv$ivx`: java.util.Collection = ArrayList()

         for (Object element$iv$ivx : $this$filter$ivx) {
            if (Math.abs((`element$iv$ivx` as Vec3).x) <= 0.15) {
               `destination$iv$ivx`.add(`element$iv$ivx`)
            }
         }

         val var38: java.util.List = `destination$iv$ivx` as java.util.List
         val `$this$filter$ivxx`: java.lang.Iterable = boxes
         val `destination$iv$ivxx`: java.util.Collection = ArrayList()

         for (Object element$iv$ivxx : $this$filter$ivxx) {
            if ((`element$iv$ivxx` as AircraftLoadoutFraming.LocalBox).getWingSide() == targetWingSide) {
               `destination$iv$ivxx`.add(`element$iv$ivxx`)
            }
         }

         wingBoxes = `destination$iv$ivxx` as java.util.List
         var var10000: Any
         if ((`destination$iv$ivxx` as java.util.List).isEmpty()) {
            val `$this$filter$ivxxx`: java.lang.Iterable = boxes
            val `destination$iv$ivxxx`: java.util.Collection = ArrayList()

            for (Object element$iv$ivxxx : $this$filter$ivxxx) {
               if (((`element$iv$ivxxx` as AircraftLoadoutFraming.LocalBox).getMin().x + (`element$iv$ivxxx` as AircraftLoadoutFraming.LocalBox).getMax().x)
                     * 0.5
                     * sideSign
                  > 0.15) {
                  `destination$iv$ivxxx`.add(`element$iv$ivxxx`)
               }
            }

            var10000 = `destination$iv$ivxxx` as java.util.List
         } else {
            var10000 = wingBoxes
         }

         `destination$iv$ivx` = var10000 as java.util.List
         if ((var10000 as java.util.List).isEmpty()) {
            val var66: java.lang.Iterable = boxes
            val `destination$iv$ivxxx`: java.util.Collection = ArrayList()

            for (Object element$iv$iv$iv : $this$mapNotNull$iv) {
               var10000 = INSTANCE.clampBoxToSide(`element$iv$iv$iv` as AircraftLoadoutFraming.LocalBox, sideSign, targetWingSide)
               if (var10000 != null) {
                  `destination$iv$ivxxx`.add(var10000)
               }
            }

            var10000 = `destination$iv$ivxxx` as java.util.List
         } else {
            var10000 = `destination$iv$ivx`
         }

         val var60: java.lang.Iterable = var10000 as java.util.List
         val `destination$iv$ivxxx`: java.util.Collection = ArrayList()

         for (Object element$iv$ivxxxx : $this$flatMap$iv) {
            CollectionsKt.addAll(`destination$iv$ivxxx`, this.boxCorners(`element$iv$ivxxxx` as AircraftLoadoutFraming.LocalBox))
         }

         val var53: java.util.List = `destination$iv$ivxxx` as java.util.List
         val var61: java.util.List = if (!wingMounts.isEmpty() && !(`destination$iv$ivxxx` as java.util.List).isEmpty())
            CollectionsKt.plus(wingMounts, `destination$iv$ivxxx` as java.util.List)
            else
            (
               if (!wingMounts.isEmpty())
                  wingMounts
                  else
                  (if (!(`destination$iv$ivxxx` as java.util.List).isEmpty()) `destination$iv$ivxxx` as java.util.List else CollectionsKt.emptyList())
            )
         val var68: Vec3 = if (!var61.isEmpty()) this.boundingMidpoint(var61) else fuselageCenter.add(sideSign * 2.5, 0.0, 0.0)
         val var77: java.util.List = CollectionsKt.createListBuilder()
         val var82: java.util.List = var77
         var77.addAll(wingMounts)

         for (Vec3 m : wingMounts) {
            var82.add(var93.add(0.0, -0.65, 0.0))
         }

         var82.addAll(var53)
         var82.addAll(var38)

         for (Vec3 m : centerlineMounts) {
            var82.add(var94.add(0.0, -0.65, 0.0))
         }

         if (var82.isEmpty()) {
            var82.add(var68)
         }

         val var72: java.util.List = CollectionsKt.build(var77)
         return AircraftLoadoutFraming.WingTarget(var68, var72)
      }
   }

   public fun smoothStep(t: Double): Double {
      val u: Double = RangesKt.coerceIn(t, 0.0, 1.0)
      return u * u * (3.0 - 2.0 * u)
   }

   public fun lerpFit(
      from: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutFraming.Fit,
      to: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutFraming.Fit,
      progress: Double
   ): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutFraming.Fit {
      val t: Double = this.smoothStep(progress)
      return AircraftLoadoutFraming.Fit(
         Vec3(
            from.getPosition().x + (to.getPosition().x - from.getPosition().x) * t,
            from.getPosition().y + (to.getPosition().y - from.getPosition().y) * t,
            from.getPosition().z + (to.getPosition().z - from.getPosition().z) * t
         ),
         from.getDistance() + (to.getDistance() - from.getDistance()) * t,
         from.getPitch() + (to.getPitch() - from.getPitch()) * t.toFloat(),
         this.wrapDegrees(from.getYaw() + this.wrapDegrees(to.getYaw() - from.getYaw()) * t.toFloat())
      )
   }

   private fun clampBoxToSide(box: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutFraming.LocalBox, sideSign: Double, wingSide: Int): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutFraming.LocalBox? {
      val var10000: AircraftLoadoutFraming.LocalBox
      if (sideSign < 0.0) {
         val minX: Double = Math.min(box.getMax().x, 0.0)
         var10000 = if (box.getMin().x < minX - 1.0E-4)
            AircraftLoadoutFraming.LocalBox(box.getMin(), Vec3(minX, box.getMax().y, box.getMax().z), wingSide)
            else
            null
      } else {
         val var7: Double = Math.max(box.getMin().x, 0.0)
         var10000 = if (var7 < box.getMax().x - 1.0E-4)
            AircraftLoadoutFraming.LocalBox(Vec3(var7, box.getMin().y, box.getMin().z), box.getMax(), wingSide)
            else
            null
      }

      return var10000
   }

   private fun boundingMidpoint(points: List<Vec3>): Vec3 {
      var minX: Double = java.lang.Double.POSITIVE_INFINITY
      var maxX: Double = java.lang.Double.NEGATIVE_INFINITY
      var minY: Double = java.lang.Double.POSITIVE_INFINITY
      var maxY: Double = java.lang.Double.NEGATIVE_INFINITY
      var minZ: Double = java.lang.Double.POSITIVE_INFINITY
      var maxZ: Double = java.lang.Double.NEGATIVE_INFINITY

      for (Vec3 p : points) {
         if (p.x < minX) {
            minX = p.x
         }

         if (p.x > maxX) {
            maxX = p.x
         }

         if (p.y < minY) {
            minY = p.y
         }

         if (p.y > maxY) {
            maxY = p.y
         }

         if (p.z < minZ) {
            minZ = p.z
         }

         if (p.z > maxZ) {
            maxZ = p.z
         }
      }

      return Vec3((minX + maxX) * 0.5, (minY + maxY) * 0.5, (minZ + maxZ) * 0.5)
   }

   private fun wrapDegrees(degrees: Float): Float {
      var d: Float = degrees % 360.0F
      if (degrees % 360.0F >= 180.0F) {
         d -= 360.0F
      }

      if (d < -180.0F) {
         d += 360.0F
      }

      return d
   }

   public fun fit(
      center: Vec3,
      points: List<Vec3>,
      yaw: Float,
      width: Int,
      height: Int,
      verticalFov: Double,
      bayRows: Int,
      pitch: Float = 12.0F,
      leftInset: Int = 0,
      distanceScale: Double = 1.0
   ): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutFraming.Fit {
      val w: Double = RangesKt.coerceAtLeast(width, 1)
      val h: Double = RangesKt.coerceAtLeast(height, 1)
      val forward: Vec3 = Vec3.directionFromRotation(pitch, yaw).normalize()
      val right: Vec3 = forward.cross(Vec3(0.0, 1.0, 0.0)).normalize()
      val up: Vec3 = right.cross(forward).normalize()
      val tangent: Double = Math.tan(Math.toRadians(RangesKt.coerceIn(verticalFov, 30.0, 110.0) * 0.5))
      val aspect: Double = w / h
      val rightMargin: Double = Math.min(24.0, w * 0.1)
      val leftMargin: Double = if (leftInset > 0) RangesKt.coerceAtMost(Math.max(rightMargin, leftInset.toDouble() + 12.0), w * 0.56) else rightMargin
      val rightEdge: Double = RangesKt.coerceAtLeast(w - rightMargin, leftMargin + w * 0.25)
      val leftSlope: Double = (1.0 - 2.0 * leftMargin / w) * tangent * aspect
      val rightSlope: Double = (2.0 * rightEdge / w - 1.0) * tangent * aspect
      val horizOffsetSlope: Double = ((leftMargin + rightEdge) / w - 1.0) * tangent * aspect
      val top: Double = Math.min(66.0, h * 0.3)
      val bottom: Double = RangesKt.coerceAtMost(Math.max(top + h * 0.25, h - 46.0 - bayRows.toDouble() * 23.0), h - 16.0)
      val upperSlope: Double = (1.0 - 2.0 * top / h) * tangent
      val lowerSlope: Double = (2.0 * bottom / h - 1.0) * tangent
      val offsetSlope: Double = ((top + bottom) / h - 1.0) * tangent
      var distance: Double = 4.0

      for (Vec3 world : points) {
         val p: Vec3 = world.subtract(center)
         val depth: Double = p.dot(forward)
         val horiz: Double = p.dot(right)
         val vertical: Double = p.dot(up)
         distance = ComparisonsKt.maxOf(
            distance,
            new double[]{
               1.0 - depth,
               (horiz - rightSlope * depth) / (rightSlope - horizOffsetSlope),
               (-horiz - leftSlope * depth) / (leftSlope + horizOffsetSlope),
               (vertical - upperSlope * depth) / (upperSlope + offsetSlope),
               (-vertical - lowerSlope * depth) / (lowerSlope - offsetSlope)
            }
         )
      }

      distance = RangesKt.coerceAtLeast((distance + 0.35) * RangesKt.coerceIn(distanceScale, 0.45, 1.65), 2.0)
      val var10002: Vec3 = center.subtract(forward.scale(distance)).add(up.scale(offsetSlope * distance)).subtract(right.scale(horizOffsetSlope * distance))
      return AircraftLoadoutFraming.Fit(var10002, distance, pitch, yaw)
   }

   public fun fitFromGround(
      center: Vec3,
      points: List<Vec3>,
      yaw: Float,
      width: Int,
      height: Int,
      verticalFov: Double,
      bayRows: Int,
      groundY: Double,
      leftInset: Int = 0,
      distanceScale: Double = 1.0
   ): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutFraming.Fit {
      val targetY: Double = groundY + 0.5
      val highest: AircraftLoadoutFraming.Fit = fitFromGround$at(center, points, yaw, width, height, verticalFov, bayRows, leftInset, distanceScale, 12.0F)
      if (!java.lang.Double.isInfinite(targetY) && !java.lang.Double.isNaN(targetY) && !(highest.getPosition().y <= targetY)) {
         var var24: AircraftLoadoutFraming.Fit = fitFromGround$at(center, points, yaw, width, height, verticalFov, bayRows, leftInset, distanceScale, -35.0F)
         if (var24.getPosition().y >= targetY) {
            return var24
         } else {
            var var25: AircraftLoadoutFraming.Fit = highest
            val var19: Byte = 24

            for (int var20 = 0; var20 < var19; var20++) {
               val middle: AircraftLoadoutFraming.Fit = fitFromGround$at(
                  center, points, yaw, width, height, verticalFov, bayRows, leftInset, distanceScale, (var25.getPitch() + var24.getPitch()) * 0.5F
               )
               if (middle.getPosition().y >= targetY) {
                  var25 = middle
               } else {
                  var24 = middle
               }
            }

            return var25
         }
      } else {
         return highest
      }
   }

   public fun unobstructed(
      center: Vec3,
      fit: com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutFraming.Fit,
      clearance: Double,
      obstruction: (Vec3) -> Double?
   ): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutFraming.Fit {
      val offset: Vec3 = fit.getPosition().subtract(center)
      val length: Double = offset.length()
      if (!(length > 1.0E-6)) {
         return fit
      } else {
         val var10000: java.lang.Double = obstruction.invoke(fit.getPosition()) as java.lang.Double
         if (var10000 != null) {
            val var10001: Vec3 = center.add(offset.scale(RangesKt.coerceIn(var10000 - clearance, 0.0, length) / length))
            return AircraftLoadoutFraming.Fit.copy$default(fit, var10001, 0.0, 0.0F, 0.0F, 14, null)
         } else {
            return fit
         }
      }
   }

   @JvmStatic
   fun `fitFromGround$at`(
      `$center`: Vec3,
      `$points`: MutableList<Vec3>,
      `$yaw`: Float,
      `$width`: Int,
      `$height`: Int,
      `$verticalFov`: Double,
      `$bayRows`: Int,
      `$leftInset`: Int,
      `$distanceScale`: Double,
      pitch: Float
   ): AircraftLoadoutFraming.Fit {
      return INSTANCE.fit(`$center`, `$points`, `$yaw`, `$width`, `$height`, `$verticalFov`, `$bayRows`, pitch, `$leftInset`, `$distanceScale`)
   }

   public data class Fit(position: Vec3, distance: Double, pitch: Float = 12.0F, yaw: Float = 0.0F) {
      public final val position: Vec3
      public final val distance: Double
      public final val pitch: Float
      public final val yaw: Float

      init {
         this.position = position
         this.distance = distance
         this.pitch = pitch
         this.yaw = yaw
      }

      public operator fun component1(): Vec3 {
         return this.position
      }

      public operator fun component2(): Double {
         return this.distance
      }

      public operator fun component3(): Float {
         return this.pitch
      }

      public operator fun component4(): Float {
         return this.yaw
      }

      public fun copy(position: Vec3 = this.position, distance: Double = this.distance, pitch: Float = this.pitch, yaw: Float = this.yaw): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutFraming.Fit {
         return AircraftLoadoutFraming.Fit(position, distance, pitch, yaw)
      }

      public override fun toString(): String {
         return "Fit(position=${this.position}, distance=${this.distance}, pitch=${this.pitch}, yaw=${this.yaw})"
      }

      public override fun hashCode(): Int {
         return ((this.position.hashCode() * 31 + java.lang.Double.hashCode(this.distance)) * 31 + java.lang.Float.hashCode(this.pitch)) * 31
            + java.lang.Float.hashCode(this.yaw)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftLoadoutFraming.Fit) {
            return false
         } else {
            val var2: AircraftLoadoutFraming.Fit = other as AircraftLoadoutFraming.Fit
            if (!(this.position == (other as AircraftLoadoutFraming.Fit).position)) {
               return false
            } else if (java.lang.Double.compare(this.distance, var2.distance) != 0) {
               return false
            } else if (java.lang.Float.compare(this.pitch, var2.pitch) != 0) {
               return false
            } else {
               return java.lang.Float.compare(this.yaw, var2.yaw) == 0
            }
         }
      }
   }

   public data class LocalBox(min: Vec3, max: Vec3, wingSide: Int = -1) {
      public final val min: Vec3
      public final val max: Vec3
      public final val wingSide: Int

      init {
         this.min = min
         this.max = max
         this.wingSide = wingSide
      }

      public operator fun component1(): Vec3 {
         return this.min
      }

      public operator fun component2(): Vec3 {
         return this.max
      }

      public operator fun component3(): Int {
         return this.wingSide
      }

      public fun copy(min: Vec3 = this.min, max: Vec3 = this.max, wingSide: Int = this.wingSide): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutFraming.LocalBox {
         return AircraftLoadoutFraming.LocalBox(min, max, wingSide)
      }

      public override fun toString(): String {
         return "LocalBox(min=${this.min}, max=${this.max}, wingSide=${this.wingSide})"
      }

      public override fun hashCode(): Int {
         return (this.min.hashCode() * 31 + this.max.hashCode()) * 31 + Integer.hashCode(this.wingSide)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftLoadoutFraming.LocalBox) {
            return false
         } else {
            val var2: AircraftLoadoutFraming.LocalBox = other as AircraftLoadoutFraming.LocalBox
            if (!(this.min == (other as AircraftLoadoutFraming.LocalBox).min)) {
               return false
            } else if (!(this.max == var2.max)) {
               return false
            } else {
               return this.wingSide == var2.wingSide
            }
         }
      }
   }

   public data class WingTarget(localCenter: Vec3, localPoints: List<Vec3>) {
      public final val localCenter: Vec3
      public final val localPoints: List<Vec3>

      init {
         this.localCenter = localCenter
         this.localPoints = localPoints
      }

      public operator fun component1(): Vec3 {
         return this.localCenter
      }

      public operator fun component2(): List<Vec3> {
         return this.localPoints
      }

      public fun copy(localCenter: Vec3 = this.localCenter, localPoints: List<Vec3> = this.localPoints): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutFraming.WingTarget {
         return AircraftLoadoutFraming.WingTarget(localCenter, localPoints)
      }

      public override fun toString(): String {
         return "WingTarget(localCenter=${this.localCenter}, localPoints=${this.localPoints})"
      }

      public override fun hashCode(): Int {
         return this.localCenter.hashCode() * 31 + this.localPoints.hashCode()
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is AircraftLoadoutFraming.WingTarget) {
            return false
         } else {
            val var2: AircraftLoadoutFraming.WingTarget = other as AircraftLoadoutFraming.WingTarget
            if (!(this.localCenter == (other as AircraftLoadoutFraming.WingTarget).localCenter)) {
               return false
            } else {
               return this.localPoints == var2.localPoints
            }
         }
      }
   }

   public enum class WingView(label: String) {
      RIGHT_WING("Right Wing"),
      LEFT_WING("Left Wing"),
      FULL_AIRCRAFT("Full View")
      public final val label: String

      init {
         this.label = label;
      }

      public fun oppositeWing(): com.atsuishio.superbwarfare.client.aircraft.AircraftLoadoutFraming.WingView {
         var var10000: AircraftLoadoutFraming.WingView
         switch (AircraftLoadoutFraming.WingView.WhenMappings.$EnumSwitchMapping$0[this.ordinal()]) {
            case 1:
               var10000 = LEFT_WING
               break
            case 2:
               var10000 = RIGHT_WING
               break
            case 3:
               var10000 = RIGHT_WING
               break
            default:
               throw NoWhenBranchMatchedException()
         }

         return var10000
      }

      @JvmStatic
      fun getEntries(): EnumEntries<AircraftLoadoutFraming.WingView> {
         return $ENTRIES
      }
   }
}
