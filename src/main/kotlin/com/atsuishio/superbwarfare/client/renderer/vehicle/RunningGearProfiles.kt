package com.atsuishio.superbwarfare.client.renderer.vehicle

import com.atsuishio.superbwarfare.Mod
import com.atsuishio.superbwarfare.data.CustomData
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity
import com.atsuishio.superbwarfare.resource.vehicle.DefaultVehicleResource
import com.atsuishio.superbwarfare.resource.vehicle.RunningGearResource
import com.atsuishio.superbwarfare.resource.vehicle.VehicleResource
import com.atsuishio.superbwarfare.resource.vehicle.RunningGearResource.SteeringRig
import com.atsuishio.superbwarfare.resource.vehicle.RunningGearResource.TrackAuto
import com.atsuishio.superbwarfare.resource.vehicle.RunningGearResource.TrackBounds
import com.atsuishio.superbwarfare.resource.vehicle.RunningGearResource.TrackPath
import com.atsuishio.superbwarfare.resource.vehicle.RunningGearResource.TrackRender
import com.atsuishio.superbwarfare.resource.vehicle.RunningGearResource.TrackSide
import java.util.ArrayList
import java.util.HashSet
import java.util.LinkedHashMap
import java.util.Locale
import java.util.WeakHashMap
import java.util.Map.Entry

public object RunningGearProfiles {
   private final val cache: WeakHashMap<RunningGearResource, com.atsuishio.superbwarfare.client.renderer.vehicle.RunningGearProfiles.Cached> =
      WeakHashMap()

   @JvmStatic
   public fun resourceIdentity(vehicle: VehicleEntity): RunningGearResource? {
      val var10000: DefaultVehicleResource = CustomData.VEHICLE_RESOURCE.get(VehicleResource.getRegistryId(vehicle.getType()))
      return if (var10000 != null) var10000.getRunningGear() else null
   }

   @JvmStatic
   public fun resolve(vehicle: VehicleEntity): RunningGearProfile? {
      val var10000: RunningGearResource = VehicleResource.getDefault(vehicle).getRunningGear()
      if (var10000 == null) {
         return null
      } else {
         val raw: RunningGearResource = var10000
         val var11: Boolean
         val var13: RunningGearProfiles.Cached
         synchronized (cache) {
            var var12: RunningGearProfiles.Cached = cache.get(raw)
            if (var12 == null) {
               val var6: RunningGearProfiles.Cached = INSTANCE.validate(raw)
               cache.put(raw, var6)
               var12 = var6
            }

            var11 = var12.getError() != null && !var12.getErrorLogged()
            var12.setErrorLogged(var12.getErrorLogged() || var11)
            var13 = var12
         }

         if (var11) {
            Mod.LOGGER.warn("Ignoring invalid running-gear client profile for {}: {}", VehicleResource.getRegistryId(vehicle.getType()), var13.getError())
         }

         return var13.getProfile()
      }
   }

   private fun validate(raw: RunningGearResource): com.atsuishio.superbwarfare.client.renderer.vehicle.RunningGearProfiles.Cached {
      var kind: RunningGearProfiles.Cached
      try {
         val exception: RunningGearProfiles = this
         val leftWheels: java.lang.String = raw.getType()
         val rightWheels: java.lang.String = "Type"

         var var23: java.lang.Enum
         try {
            val steering: java.lang.String = exception.requireName(leftWheels, rightWheels)
            val var29: Locale = Locale.ROOT
            val var30: java.lang.String = steering.toUpperCase(var29)
            var23 = RunningGearKind.valueOf(var30)
         } catch (var14: IllegalArgumentException) {
            throw IllegalArgumentException("Type has unsupported value $leftWheels")
         }

         val var16: RunningGearKind = var23 as RunningGearKind
         if (raw.getRoadWheelCount() <= 0) {
            throw IllegalArgumentException("RoadWheelCount must be positive".toString())
         }

         val var17: RunningGearResource.WheelBones = raw.getWheelBones()
         var var10001: Array<java.lang.String> = var17.getLeft()
         val var18: java.util.List = this.validateNames(var10001, "WheelBones.Left")
         var10001 = var17.getRight()
         val var21: java.util.List = this.validateNames(var10001, "WheelBones.Right")
         if (var18.isEmpty() || var21.isEmpty()) {
            throw IllegalArgumentException("both wheel-bone lists must be non-empty".toString())
         }

         val var31: RunningGearResource.TrackRender = raw.getTrackRender()
         val var32: TrackRenderProfile = if (var31 != null) this.validateTrack(var31) else null
         if (var16 === RunningGearKind.TRACKED != (var32 != null)) {
            throw IllegalArgumentException("TRACKED profiles require TrackRender and WHEELED profiles must omit it".toString())
         }

         run label82@{
            val var33: RunningGearResource.SteeringRig = raw.getSteering()
            if (var33 != null) {
               if (var16 != RunningGearKind.WHEELED) {
                  throw IllegalArgumentException("Steering requires WHEELED running gear".toString())
               }

               var34 = INSTANCE.validateSteering(var33, var18, var21)
               if (var34 != null) {
                  return@label82
               }
            }

            var34 = CollectionsKt.emptyList()
         }

         kind = RunningGearProfiles.Cached(RunningGearProfile(var18, var21, var32, var34), null, false, 4, null)
      } catch (var15: IllegalArgumentException) {
         val var10000: RunningGearProfiles.Cached = new RunningGearProfiles.Cached
         var var10003: java.lang.String = var15.getMessage()
         if (var10003 == null) {
            var10003 = var15.getClass().getSimpleName()
         }

         var10000./* $VF: Unable to resugar constructor */<init>(null, var10003, false, 4, null)
         kind = var10000
      }

      return kind
   }

   private fun validateSteering(raw: SteeringRig, leftWheels: List<String>, rightWheels: List<String>): List<WheelSteeringProfile> {
      var var51: Boolean
      run label138@{
         val var10000: Int = raw.getSchema()
         if (var10000 != null) {
            if (var10000 == 1) {
               var51 = true
               return@label138
            }
         }

         var51 = false
      }

      if (!var51) {
         throw IllegalArgumentException("Steering.Schema must be 1".toString())
      } else {
         val var52: Array<RunningGearResource.SteeringWheel> = raw.getWheels()
         if (var52 == null) {
            throw IllegalArgumentException("Steering.Wheels is required".toString())
         } else if (1 > var52.length || var52.length >= 17) {
            throw IllegalArgumentException("Steering.Wheels must contain 1..16 entries".toString())
         } else {
            val var28: java.util.Set = CollectionsKt.toSet(CollectionsKt.plus(leftWheels, rightWheels))
            if (var28.size() != leftWheels.size() + rightWheels.size()) {
               throw IllegalArgumentException("Steering requires distinct WheelBones identities".toString())
            } else {
               val steeringNames: HashSet = HashSet()
               val assignedWheels: HashSet = HashSet()
               val `destination$iv$iv`: java.util.Collection = ArrayList(var52.length)

               val var27: Array<RunningGearResource.SteeringWheel>
               for (Object item$iv$iv : var27) {
                  if (`item$iv$iv` == null) {
                     throw IllegalArgumentException("Steering.Wheels cannot contain null".toString())
                  }

                  val steeringBone: java.lang.String = INSTANCE.requireName(((RunningGearResource.SteeringWheel)`item$iv$iv`).getSteeringBone(), "SteeringBone")
                  val wheelBone: java.lang.String = INSTANCE.requireName(((RunningGearResource.SteeringWheel)`item$iv$iv`).getWheelBone(), "WheelBone")
                  if (steeringBone.length() > 96 || wheelBone.length() > 96) {
                     throw IllegalArgumentException("steering bone name too long".toString())
                  }

                  if (!var28.contains(wheelBone) || !assignedWheels.add(wheelBone)) {
                     throw IllegalArgumentException("Steering.WheelBone must identify one distinct declared spin bone".toString())
                  }

                  if (var28.contains(steeringBone) || !steeringNames.add(steeringBone)) {
                     throw IllegalArgumentException("SteeringBone must be distinct from every spin bone and other steering parent".toString())
                  }

                  val var53: java.lang.Float = ((RunningGearResource.SteeringWheel)`item$iv$iv`).getMaxAngleDegrees()
                  if (var53 == null) {
                     throw IllegalArgumentException("MaxAngleDegrees is required".toString())
                  }

                  val maximum: Float = var53.toFloat()
                  if (java.lang.Float.isInfinite(maximum) || java.lang.Float.isNaN(maximum) || !(maximum > 0.0F) || !(maximum <= 90.0F)) {
                     throw IllegalArgumentException("MaxAngleDegrees must be finite and in (0,90]".toString())
                  }

                  val var54: Int = ((RunningGearResource.SteeringWheel)`item$iv$iv`).getSign()
                  if (var54 == null) {
                     throw IllegalArgumentException("Sign is required".toString())
                  }

                  val sign: Int = var54.toInt()
                  if (sign != -1 && sign != 1) {
                     throw IllegalArgumentException("Sign must be -1 or 1".toString())
                  }

                  `destination$iv$iv`.add(WheelSteeringProfile(steeringBone, wheelBone, maximum, sign))
               }

               val var55: java.util.List = java.util.List.copyOf(`destination$iv$iv` as java.util.List)
               return var55
            }
         }
      }
   }

   private fun validateTrack(raw: TrackRender): TrackRenderProfile {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.NullPointerException: Cannot read field "bytecode" because the return value of "org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.getInstance()" is null
      //   at org.vineflower.kotlin.pass.KMergePass.matchForEach(KMergePass.java:165)
      //   at org.vineflower.kotlin.pass.KMergePass.enhanceLoop(KMergePass.java:52)
      //   at org.vineflower.kotlin.pass.KMergePass.enhanceLoopsRec(KMergePass.java:39)
      //   at org.vineflower.kotlin.pass.KMergePass.enhanceLoopsRec(KMergePass.java:34)
      //   at org.vineflower.kotlin.pass.KMergePass.enhanceLoopsRec(KMergePass.java:34)
      //   at org.vineflower.kotlin.pass.KMergePass.enhanceLoopsRec(KMergePass.java:34)
      //   at org.vineflower.kotlin.pass.KMergePass.enhanceLoopsRec(KMergePass.java:34)
      //   at org.vineflower.kotlin.pass.KMergePass.enhanceLoopsRec(KMergePass.java:34)
      //   at org.vineflower.kotlin.pass.KMergePass.enhanceLoopsRec(KMergePass.java:34)
      //   at org.vineflower.kotlin.pass.KMergePass.enhanceLoopsRec(KMergePass.java:34)
      //   at org.vineflower.kotlin.pass.KMergePass.enhanceLoopsRec(KMergePass.java:34)
      //   at org.vineflower.kotlin.pass.KMergePass.enhanceLoopsRec(KMergePass.java:34)
      //   at org.vineflower.kotlin.pass.KMergePass.run(KMergePass.java:23)
      //   at org.jetbrains.java.decompiler.api.plugin.pass.NamedPass.run(NamedPass.java:18)
      //   at org.jetbrains.java.decompiler.api.plugin.pass.LoopingPassBuilder$CompiledPass.run(LoopingPassBuilder.java:43)
      //   at org.jetbrains.java.decompiler.api.plugin.pass.NamedPass.run(NamedPass.java:18)
      //   at org.jetbrains.java.decompiler.api.plugin.pass.LoopingPassBuilder$CompiledPass.run(LoopingPassBuilder.java:43)
      //   at org.jetbrains.java.decompiler.api.plugin.pass.NamedPass.run(NamedPass.java:18)
      //   at org.jetbrains.java.decompiler.api.plugin.pass.MainPassBuilder$CompiledPass.run(MainPassBuilder.java:34)
      //   at org.jetbrains.java.decompiler.main.rels.MethodProcessor.codeToJava(MethodProcessor.java:160)
      //
      // Bytecode:
      // 000: aload 0
      // 001: astore 3
      // 002: aload 1
      // 003: invokevirtual com/atsuishio/superbwarfare/resource/vehicle/RunningGearResource$TrackRender.getMode ()Ljava/lang/String
      // 006: astore 4
      // 008: ldc_w "TrackRender.Mode"
      // 00b: astore 5
      // 00d: bipush 0
      // 00e: istore 6
      // 010: nop
      // 011: aload 3
      // 012: aload 4
      // 014: aload 5
      // 016: invokespecial com/atsuishio/superbwarfare/client/renderer/vehicle/RunningGearProfiles.requireName (Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String
      // 019: astore 7
      // 01b: getstatic java/util/Locale.ROOT Ljava/util/Locale
      // 01e: dup
      // 01f: ldc "ROOT"
      // 021: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 024: aload 7
      // 026: swap
      // 027: invokevirtual java/lang/String.toUpperCase (Ljava/util/Locale;)Ljava/lang/String
      // 02a: dup
      // 02b: ldc "toUpperCase(...)"
      // 02d: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 030: invokestatic com/atsuishio/superbwarfare/client/renderer/vehicle/TrackRenderMode.valueOf (Ljava/lang/String;)Lcom/atsuishio/superbwarfare/client/renderer/vehicle/TrackRenderMode
      // 033: checkcast java/lang/Enum
      // 036: astore 7
      // 038: goto 04e
      // 03b: astore 8
      // 03d: new java/lang/IllegalArgumentException
      // 040: dup
      // 041: aload 5
      // 043: aload 4
      // 045: invokedynamic makeConcatWithConstants (Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "\u0001 has unsupported value \u0001" ]
      // 04a: invokespecial java/lang/IllegalArgumentException.<init> (Ljava/lang/String;)V
      // 04d: athrow
      // 04e: aload 7
      // 050: nop
      // 051: checkcast com/atsuishio/superbwarfare/client/renderer/vehicle/TrackRenderMode
      // 054: astore 2
      // 055: aload 0
      // 056: astore 4
      // 058: aload 1
      // 059: invokevirtual com/atsuishio/superbwarfare/resource/vehicle/RunningGearResource$TrackRender.getLinkFit ()Ljava/lang/String
      // 05c: astore 5
      // 05e: ldc_w "TrackRender.LinkFit"
      // 061: astore 6
      // 063: bipush 0
      // 064: istore 7
      // 066: nop
      // 067: aload 4
      // 069: aload 5
      // 06b: aload 6
      // 06d: invokespecial com/atsuishio/superbwarfare/client/renderer/vehicle/RunningGearProfiles.requireName (Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String
      // 070: astore 8
      // 072: getstatic java/util/Locale.ROOT Ljava/util/Locale
      // 075: dup
      // 076: ldc "ROOT"
      // 078: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 07b: aload 8
      // 07d: swap
      // 07e: invokevirtual java/lang/String.toUpperCase (Ljava/util/Locale;)Ljava/lang/String
      // 081: dup
      // 082: ldc "toUpperCase(...)"
      // 084: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 087: invokestatic com/atsuishio/superbwarfare/client/renderer/vehicle/TrackLinkFit.valueOf (Ljava/lang/String;)Lcom/atsuishio/superbwarfare/client/renderer/vehicle/TrackLinkFit
      // 08a: checkcast java/lang/Enum
      // 08d: astore 8
      // 08f: goto 0a5
      // 092: astore 9
      // 094: new java/lang/IllegalArgumentException
      // 097: dup
      // 098: aload 6
      // 09a: aload 5
      // 09c: invokedynamic makeConcatWithConstants (Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "\u0001 has unsupported value \u0001" ]
      // 0a1: invokespecial java/lang/IllegalArgumentException.<init> (Ljava/lang/String;)V
      // 0a4: athrow
      // 0a5: aload 8
      // 0a7: nop
      // 0a8: checkcast com/atsuishio/superbwarfare/client/renderer/vehicle/TrackLinkFit
      // 0ab: astore 3
      // 0ac: aload 1
      // 0ad: invokevirtual com/atsuishio/superbwarfare/resource/vehicle/RunningGearResource$TrackRender.getLinkCount ()I
      // 0b0: ifle 0b7
      // 0b3: bipush 1
      // 0b4: goto 0b8
      // 0b7: bipush 0
      // 0b8: ifne 0d0
      // 0bb: bipush 0
      // 0bc: istore 5
      // 0be: ldc_w "TrackRender.LinkCount must be positive"
      // 0c1: astore 5
      // 0c3: new java/lang/IllegalArgumentException
      // 0c6: dup
      // 0c7: aload 5
      // 0c9: invokevirtual java/lang/Object.toString ()Ljava/lang/String
      // 0cc: invokespecial java/lang/IllegalArgumentException.<init> (Ljava/lang/String;)V
      // 0cf: athrow
      // 0d0: aload 0
      // 0d1: aload 1
      // 0d2: invokevirtual com/atsuishio/superbwarfare/resource/vehicle/RunningGearResource$TrackRender.getPhaseDistance ()F
      // 0d5: ldc_w "TrackRender.PhaseDistance"
      // 0d8: invokespecial com/atsuishio/superbwarfare/client/renderer/vehicle/RunningGearProfiles.requireFinitePositive (FLjava/lang/String;)V
      // 0db: aload 1
      // 0dc: invokevirtual com/atsuishio/superbwarfare/resource/vehicle/RunningGearResource$TrackRender.getTravelScale ()F
      // 0df: fstore 4
      // 0e1: fload 4
      // 0e3: invokestatic java/lang/Float.isInfinite (F)Z
      // 0e6: ifne 0f5
      // 0e9: fload 4
      // 0eb: invokestatic java/lang/Float.isNaN (F)Z
      // 0ee: ifne 0f5
      // 0f1: bipush 1
      // 0f2: goto 0f6
      // 0f5: bipush 0
      // 0f6: ifeq 106
      // 0f9: aload 1
      // 0fa: invokevirtual com/atsuishio/superbwarfare/resource/vehicle/RunningGearResource$TrackRender.getTravelScale ()F
      // 0fd: fconst_0
      // 0fe: fcmpl
      // 0ff: iflt 106
      // 102: bipush 1
      // 103: goto 107
      // 106: bipush 0
      // 107: ifne 11f
      // 10a: bipush 0
      // 10b: istore 5
      // 10d: ldc_w "TrackRender.TravelScale must be finite and non-negative"
      // 110: astore 5
      // 112: new java/lang/IllegalArgumentException
      // 115: dup
      // 116: aload 5
      // 118: invokevirtual java/lang/Object.toString ()Ljava/lang/String
      // 11b: invokespecial java/lang/IllegalArgumentException.<init> (Ljava/lang/String;)V
      // 11e: athrow
      // 11f: aload 1
      // 120: invokevirtual com/atsuishio/superbwarfare/resource/vehicle/RunningGearResource$TrackRender.getLinkHalfThickness ()F
      // 123: fstore 4
      // 125: fload 4
      // 127: invokestatic java/lang/Float.isInfinite (F)Z
      // 12a: ifne 139
      // 12d: fload 4
      // 12f: invokestatic java/lang/Float.isNaN (F)Z
      // 132: ifne 139
      // 135: bipush 1
      // 136: goto 13a
      // 139: bipush 0
      // 13a: ifeq 163
      // 13d: aload 1
      // 13e: invokevirtual com/atsuishio/superbwarfare/resource/vehicle/RunningGearResource$TrackRender.getLinkHalfThickness ()F
      // 141: fstore 4
      // 143: fconst_0
      // 144: fload 4
      // 146: fcmpg
      // 147: ifgt 15b
      // 14a: fload 4
      // 14c: ldc_w 64.0
      // 14f: fcmpg
      // 150: ifgt 157
      // 153: bipush 1
      // 154: goto 15c
      // 157: bipush 0
      // 158: goto 15c
      // 15b: bipush 0
      // 15c: ifeq 163
      // 15f: bipush 1
      // 160: goto 164
      // 163: bipush 0
      // 164: ifne 17c
      // 167: bipush 0
      // 168: istore 5
      // 16a: ldc_w "TrackRender.LinkHalfThickness must be finite and between zero and 64 model units"
      // 16d: astore 5
      // 16f: new java/lang/IllegalArgumentException
      // 172: dup
      // 173: aload 5
      // 175: invokevirtual java/lang/Object.toString ()Ljava/lang/String
      // 178: invokespecial java/lang/IllegalArgumentException.<init> (Ljava/lang/String;)V
      // 17b: athrow
      // 17c: aload 3
      // 17d: getstatic com/atsuishio/superbwarfare/client/renderer/vehicle/TrackLinkFit.RIGID_PATH Lcom/atsuishio/superbwarfare/client/renderer/vehicle/TrackLinkFit
      // 180: if_acmpne 1c9
      // 183: aload 1
      // 184: invokevirtual com/atsuishio/superbwarfare/resource/vehicle/RunningGearResource$TrackRender.getTravelScale ()F
      // 187: fconst_1
      // 188: fcmpg
      // 189: ifne 190
      // 18c: bipush 1
      // 18d: goto 191
      // 190: bipush 0
      // 191: ifeq 1b0
      // 194: aload 1
      // 195: invokevirtual com/atsuishio/superbwarfare/resource/vehicle/RunningGearResource$TrackRender.getPhaseDistance ()F
      // 198: aload 1
      // 199: invokevirtual com/atsuishio/superbwarfare/resource/vehicle/RunningGearResource$TrackRender.getLinkCount ()I
      // 19c: i2f
      // 19d: fmul
      // 19e: ldc_w 100.0
      // 1a1: fsub
      // 1a2: invokestatic java/lang/Math.abs (F)F
      // 1a5: ldc_w 0.001
      // 1a8: fcmpg
      // 1a9: ifge 1b0
      // 1ac: bipush 1
      // 1ad: goto 1b1
      // 1b0: bipush 0
      // 1b1: ifne 1c9
      // 1b4: bipush 0
      // 1b5: istore 5
      // 1b7: ldc_w "Rigid track links require unit travel scale and one complete closed-path phase cycle"
      // 1ba: astore 5
      // 1bc: new java/lang/IllegalArgumentException
      // 1bf: dup
      // 1c0: aload 5
      // 1c2: invokevirtual java/lang/Object.toString ()Ljava/lang/String
      // 1c5: invokespecial java/lang/IllegalArgumentException.<init> (Ljava/lang/String;)V
      // 1c8: athrow
      // 1c9: aload 0
      // 1ca: aload 1
      // 1cb: invokevirtual com/atsuishio/superbwarfare/resource/vehicle/RunningGearResource$TrackRender.getEvaluationLayout ()Lcom/atsuishio/superbwarfare/resource/vehicle/RunningGearResource$TrackBounds
      // 1ce: dup
      // 1cf: ifnonnull 1ed
      // 1d2: pop
      // 1d3: astore 16
      // 1d5: bipush 0
      // 1d6: istore 6
      // 1d8: ldc_w "TrackRender.EvaluationLayout is required"
      // 1db: aload 16
      // 1dd: swap
      // 1de: astore 6
      // 1e0: new java/lang/IllegalArgumentException
      // 1e3: dup
      // 1e4: aload 6
      // 1e6: invokevirtual java/lang/Object.toString ()Ljava/lang/String
      // 1e9: invokespecial java/lang/IllegalArgumentException.<init> (Ljava/lang/String;)V
      // 1ec: athrow
      // 1ed: ldc_w "TrackRender.EvaluationLayout"
      // 1f0: invokespecial com/atsuishio/superbwarfare/client/renderer/vehicle/RunningGearProfiles.validateBounds (Lcom/atsuishio/superbwarfare/resource/vehicle/RunningGearResource$TrackBounds;Ljava/lang/String;)Lcom/atsuishio/superbwarfare/client/renderer/vehicle/TrackBoundsProfile
      // 1f3: astore 4
      // 1f5: new java/util/LinkedHashMap
      // 1f8: dup
      // 1f9: bipush 2
      // 1fa: invokespecial java/util/LinkedHashMap.<init> (I)V
      // 1fd: astore 5
      // 1ff: aload 1
      // 200: invokevirtual com/atsuishio/superbwarfare/resource/vehicle/RunningGearResource$TrackRender.getSides ()[Lcom/atsuishio/superbwarfare/resource/vehicle/RunningGearResource$TrackSide
      // 203: invokestatic kotlin/jvm/internal/ArrayIteratorKt.iterator ([Ljava/lang/Object;)Ljava/util/Iterator
      // 206: astore 6
      // 208: aload 6
      // 20a: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 20f: ifeq 272
      // 212: aload 6
      // 214: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 219: checkcast com/atsuishio/superbwarfare/resource/vehicle/RunningGearResource$TrackSide
      // 21c: astore 7
      // 21e: aload 0
      // 21f: aload 7
      // 221: dup
      // 222: ifnonnull 240
      // 225: pop
      // 226: astore 16
      // 228: bipush 0
      // 229: istore 9
      // 22b: ldc_w "TrackRender.Sides cannot contain null"
      // 22e: aload 16
      // 230: swap
      // 231: astore 9
      // 233: new java/lang/IllegalArgumentException
      // 236: dup
      // 237: aload 9
      // 239: invokevirtual java/lang/Object.toString ()Ljava/lang/String
      // 23c: invokespecial java/lang/IllegalArgumentException.<init> (Ljava/lang/String;)V
      // 23f: athrow
      // 240: aload 2
      // 241: invokespecial com/atsuishio/superbwarfare/client/renderer/vehicle/RunningGearProfiles.validateSide (Lcom/atsuishio/superbwarfare/resource/vehicle/RunningGearResource$TrackSide;Lcom/atsuishio/superbwarfare/client/renderer/vehicle/TrackRenderMode;)Lcom/atsuishio/superbwarfare/client/renderer/vehicle/TrackSideProfile
      // 244: astore 8
      // 246: aload 5
      // 248: aload 8
      // 24a: invokevirtual com/atsuishio/superbwarfare/client/renderer/vehicle/TrackSideProfile.getSide ()Lcom/atsuishio/superbwarfare/client/renderer/vehicle/RunningGearSide
      // 24d: aload 8
      // 24f: invokevirtual java/util/LinkedHashMap.put (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object
      // 252: ifnonnull 259
      // 255: bipush 1
      // 256: goto 25a
      // 259: bipush 0
      // 25a: ifne 208
      // 25d: bipush 0
      // 25e: istore 10
      // 260: ldc_w "TrackRender.Sides must contain exactly LEFT and RIGHT"
      // 263: astore 10
      // 265: new java/lang/IllegalArgumentException
      // 268: dup
      // 269: aload 10
      // 26b: invokevirtual java/lang/Object.toString ()Ljava/lang/String
      // 26e: invokespecial java/lang/IllegalArgumentException.<init> (Ljava/lang/String;)V
      // 271: athrow
      // 272: aload 5
      // 274: invokevirtual java/util/LinkedHashMap.size ()I
      // 277: bipush 2
      // 278: if_icmpne 27f
      // 27b: bipush 1
      // 27c: goto 280
      // 27f: bipush 0
      // 280: ifne 298
      // 283: bipush 0
      // 284: istore 7
      // 286: ldc_w "TrackRender.Sides must contain exactly LEFT and RIGHT"
      // 289: astore 7
      // 28b: new java/lang/IllegalArgumentException
      // 28e: dup
      // 28f: aload 7
      // 291: invokevirtual java/lang/Object.toString ()Ljava/lang/String
      // 294: invokespecial java/lang/IllegalArgumentException.<init> (Ljava/lang/String;)V
      // 297: athrow
      // 298: aload 5
      // 29a: invokevirtual java/util/LinkedHashMap.values ()Ljava/util/Collection
      // 29d: dup
      // 29e: ldc_w "<get-values>(...)"
      // 2a1: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 2a4: checkcast java/lang/Iterable
      // 2a7: astore 7
      // 2a9: bipush 0
      // 2aa: istore 8
      // 2ac: aload 7
      // 2ae: checkcast java/util/Collection
      // 2b1: invokeinterface java/util/Collection.isEmpty ()Z 1
      // 2b6: ifeq 2bd
      // 2b9: bipush 0
      // 2ba: goto 306
      // 2bd: bipush 0
      // 2be: istore 9
      // 2c0: aload 7
      // 2c2: invokeinterface java/lang/Iterable.iterator ()Ljava/util/Iterator; 1
      // 2c7: astore 10
      // 2c9: aload 10
      // 2cb: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 2d0: ifeq 304
      // 2d3: aload 10
      // 2d5: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 2da: astore 11
      // 2dc: aload 11
      // 2de: checkcast com/atsuishio/superbwarfare/client/renderer/vehicle/TrackSideProfile
      // 2e1: astore 12
      // 2e3: bipush 0
      // 2e4: istore 13
      // 2e6: aload 12
      // 2e8: invokevirtual com/atsuishio/superbwarfare/client/renderer/vehicle/TrackSideProfile.getPath ()Lcom/atsuishio/superbwarfare/client/renderer/vehicle/TrackPathProfile
      // 2eb: ifnull 2f2
      // 2ee: bipush 1
      // 2ef: goto 2f3
      // 2f2: bipush 0
      // 2f3: ifeq 2c9
      // 2f6: iinc 9 1
      // 2f9: iload 9
      // 2fb: ifge 2c9
      // 2fe: invokestatic kotlin/collections/CollectionsKt.throwCountOverflow ()V
      // 301: goto 2c9
      // 304: iload 9
      // 306: istore 6
      // 308: aload 1
      // 309: invokevirtual com/atsuishio/superbwarfare/resource/vehicle/RunningGearResource$TrackRender.getPath ()Lcom/atsuishio/superbwarfare/resource/vehicle/RunningGearResource$TrackPath
      // 30c: dup
      // 30d: ifnull 323
      // 310: astore 10
      // 312: bipush 0
      // 313: istore 11
      // 315: getstatic com/atsuishio/superbwarfare/client/renderer/vehicle/RunningGearProfiles.INSTANCE Lcom/atsuishio/superbwarfare/client/renderer/vehicle/RunningGearProfiles
      // 318: aload 10
      // 31a: aconst_null
      // 31b: bipush 2
      // 31c: aconst_null
      // 31d: invokestatic com/atsuishio/superbwarfare/client/renderer/vehicle/RunningGearProfiles.validatePath$default (Lcom/atsuishio/superbwarfare/client/renderer/vehicle/RunningGearProfiles;Lcom/atsuishio/superbwarfare/resource/vehicle/RunningGearResource$TrackPath;Ljava/lang/String;ILjava/lang/Object;)Lcom/atsuishio/superbwarfare/client/renderer/vehicle/TrackPathProfile
      // 320: goto 325
      // 323: pop
      // 324: aconst_null
      // 325: astore 7
      // 327: aload 5
      // 329: invokevirtual java/util/LinkedHashMap.values ()Ljava/util/Collection
      // 32c: dup
      // 32d: ldc_w "<get-values>(...)"
      // 330: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 333: checkcast java/lang/Iterable
      // 336: astore 10
      // 338: bipush 0
      // 339: istore 11
      // 33b: aload 10
      // 33d: invokeinterface java/lang/Iterable.iterator ()Ljava/util/Iterator; 1
      // 342: astore 12
      // 344: aload 12
      // 346: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 34b: ifeq 376
      // 34e: aload 12
      // 350: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 355: astore 13
      // 357: aload 13
      // 359: checkcast com/atsuishio/superbwarfare/client/renderer/vehicle/TrackSideProfile
      // 35c: astore 14
      // 35e: bipush 0
      // 35f: istore 15
      // 361: aload 14
      // 363: invokevirtual com/atsuishio/superbwarfare/client/renderer/vehicle/TrackSideProfile.getPath ()Lcom/atsuishio/superbwarfare/client/renderer/vehicle/TrackPathProfile
      // 366: ifnull 36d
      // 369: bipush 1
      // 36a: goto 36e
      // 36d: bipush 0
      // 36e: ifeq 344
      // 371: aload 13
      // 373: goto 377
      // 376: aconst_null
      // 377: checkcast com/atsuishio/superbwarfare/client/renderer/vehicle/TrackSideProfile
      // 37a: dup
      // 37b: ifnull 384
      // 37e: invokevirtual com/atsuishio/superbwarfare/client/renderer/vehicle/TrackSideProfile.getPath ()Lcom/atsuishio/superbwarfare/client/renderer/vehicle/TrackPathProfile
      // 381: goto 386
      // 384: pop
      // 385: aconst_null
      // 386: astore 8
      // 388: aload 7
      // 38a: dup
      // 38b: ifnonnull 3a1
      // 38e: pop
      // 38f: aload 8
      // 391: dup
      // 392: ifnonnull 3a1
      // 395: pop
      // 396: new java/lang/IllegalArgumentException
      // 399: dup
      // 39a: ldc_w "TrackRender.Path is required"
      // 39d: invokespecial java/lang/IllegalArgumentException.<init> (Ljava/lang/String;)V
      // 3a0: athrow
      // 3a1: astore 9
      // 3a3: iload 6
      // 3a5: bipush 1
      // 3a6: if_icmpne 414
      // 3a9: aload 7
      // 3ab: dup
      // 3ac: ifnonnull 3b6
      // 3af: pop
      // 3b0: aload 8
      // 3b2: dup
      // 3b3: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNull (Ljava/lang/Object;)V
      // 3b6: astore 10
      // 3b8: invokestatic com/atsuishio/superbwarfare/client/renderer/vehicle/RunningGearSide.getEntries ()Lkotlin/enums/EnumEntries
      // 3bb: invokeinterface kotlin/enums/EnumEntries.iterator ()Ljava/util/Iterator; 1
      // 3c0: astore 11
      // 3c2: aload 11
      // 3c4: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 3c9: ifeq 414
      // 3cc: aload 11
      // 3ce: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 3d3: checkcast com/atsuishio/superbwarfare/client/renderer/vehicle/RunningGearSide
      // 3d6: astore 12
      // 3d8: aload 5
      // 3da: aload 12
      // 3dc: invokevirtual java/util/LinkedHashMap.get (Ljava/lang/Object;)Ljava/lang/Object
      // 3df: checkcast com/atsuishio/superbwarfare/client/renderer/vehicle/TrackSideProfile
      // 3e2: astore 13
      // 3e4: aload 13
      // 3e6: ifnull 3c2
      // 3e9: aload 13
      // 3eb: invokevirtual com/atsuishio/superbwarfare/client/renderer/vehicle/TrackSideProfile.getPath ()Lcom/atsuishio/superbwarfare/client/renderer/vehicle/TrackPathProfile
      // 3ee: ifnonnull 3c2
      // 3f1: aload 5
      // 3f3: checkcast java/util/Map
      // 3f6: aload 12
      // 3f8: aload 13
      // 3fa: aconst_null
      // 3fb: bipush 0
      // 3fc: aconst_null
      // 3fd: aconst_null
      // 3fe: aconst_null
      // 3ff: aconst_null
      // 400: aconst_null
      // 401: aconst_null
      // 402: aload 10
      // 404: sipush 255
      // 407: aconst_null
      // 408: invokestatic com/atsuishio/superbwarfare/client/renderer/vehicle/TrackSideProfile.copy$default (Lcom/atsuishio/superbwarfare/client/renderer/vehicle/TrackSideProfile;Lcom/atsuishio/superbwarfare/client/renderer/vehicle/RunningGearSide;ILjava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Lcom/atsuishio/superbwarfare/client/renderer/vehicle/TrackPathProfile;ILjava/lang/Object;)Lcom/atsuishio/superbwarfare/client/renderer/vehicle/TrackSideProfile
      // 40b: invokeinterface java/util/Map.put (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object; 3
      // 410: pop
      // 411: goto 3c2
      // 414: aload 2
      // 415: aload 1
      // 416: invokevirtual com/atsuishio/superbwarfare/resource/vehicle/RunningGearResource$TrackRender.getLinkCount ()I
      // 419: aload 1
      // 41a: invokevirtual com/atsuishio/superbwarfare/resource/vehicle/RunningGearResource$TrackRender.getPhaseDistance ()F
      // 41d: aload 1
      // 41e: invokevirtual com/atsuishio/superbwarfare/resource/vehicle/RunningGearResource$TrackRender.getTravelScale ()F
      // 421: aload 4
      // 423: aload 5
      // 425: checkcast java/util/Map
      // 428: aload 9
      // 42a: aload 1
      // 42b: invokevirtual com/atsuishio/superbwarfare/resource/vehicle/RunningGearResource$TrackRender.getLinkHalfThickness ()F
      // 42e: aload 3
      // 42f: aload 1
      // 430: invokevirtual com/atsuishio/superbwarfare/resource/vehicle/RunningGearResource$TrackRender.getAuto ()Lcom/atsuishio/superbwarfare/resource/vehicle/RunningGearResource$TrackAuto
      // 433: dup
      // 434: ifnull 46f
      // 437: astore 13
      // 439: astore 25
      // 43b: fstore 24
      // 43d: astore 23
      // 43f: astore 22
      // 441: astore 21
      // 443: fstore 20
      // 445: fstore 19
      // 447: istore 18
      // 449: astore 17
      // 44b: bipush 0
      // 44c: istore 14
      // 44e: aload 0
      // 44f: aload 13
      // 451: invokespecial com/atsuishio/superbwarfare/client/renderer/vehicle/RunningGearProfiles.validateAuto (Lcom/atsuishio/superbwarfare/resource/vehicle/RunningGearResource$TrackAuto;)Lcom/atsuishio/superbwarfare/client/renderer/vehicle/TrackAutoProfile
      // 454: astore 26
      // 456: aload 17
      // 458: iload 18
      // 45a: fload 19
      // 45c: fload 20
      // 45e: aload 21
      // 460: aload 22
      // 462: aload 23
      // 464: fload 24
      // 466: aload 25
      // 468: aload 26
      // 46a: nop
      // 46b: dup
      // 46c: ifnonnull 473
      // 46f: pop
      // 470: getstatic com/atsuishio/superbwarfare/client/renderer/vehicle/TrackAutoProfile.DEFAULT Lcom/atsuishio/superbwarfare/client/renderer/vehicle/TrackAutoProfile
      // 473: astore 27
      // 475: astore 28
      // 477: fstore 29
      // 479: astore 30
      // 47b: astore 31
      // 47d: astore 32
      // 47f: fstore 33
      // 481: fstore 34
      // 483: istore 35
      // 485: astore 36
      // 487: new com/atsuishio/superbwarfare/client/renderer/vehicle/TrackRenderProfile
      // 48a: dup
      // 48b: aload 36
      // 48d: iload 35
      // 48f: fload 34
      // 491: fload 33
      // 493: aload 32
      // 495: aload 31
      // 497: aload 30
      // 499: fload 29
      // 49b: aload 28
      // 49d: aload 27
      // 49f: invokespecial com/atsuishio/superbwarfare/client/renderer/vehicle/TrackRenderProfile.<init> (Lcom/atsuishio/superbwarfare/client/renderer/vehicle/TrackRenderMode;IFFLcom/atsuishio/superbwarfare/client/renderer/vehicle/TrackBoundsProfile;Ljava/util/Map;Lcom/atsuishio/superbwarfare/client/renderer/vehicle/TrackPathProfile;FLcom/atsuishio/superbwarfare/client/renderer/vehicle/TrackLinkFit;Lcom/atsuishio/superbwarfare/client/renderer/vehicle/TrackAutoProfile;)V
      // 4a2: areturn
   }

   private fun validateAuto(raw: TrackAuto): TrackAutoProfile {
      var radii: Float = raw.getOffsetX()
      if (java.lang.Float.isInfinite(radii) || java.lang.Float.isNaN(radii) || !(Math.abs(raw.getOffsetX()) <= 64.0F)) {
         throw IllegalArgumentException("TrackRender.Auto.OffsetX must be finite, |x| <= 64".toString())
      } else {
         radii = raw.getOffsetY()
         if (java.lang.Float.isInfinite(radii) || java.lang.Float.isNaN(radii) || !(Math.abs(raw.getOffsetY()) <= 64.0F)) {
            throw IllegalArgumentException("TrackRender.Auto.OffsetY must be finite, |y| <= 64".toString())
         } else {
            radii = raw.getFarLinksBlocks()
            if (java.lang.Float.isInfinite(radii) || java.lang.Float.isNaN(radii) || !(raw.getFarLinksBlocks() >= 0.0F)) {
               throw IllegalArgumentException("TrackRender.Auto.FarLinksBlocks must be >= 0".toString())
            } else {
               val var24: LinkedHashMap = LinkedHashMap()
               val var10000: java.util.Map = raw.getRadii()

               for (Entry var4 : var10000.entrySet()) {
                  var name: java.lang.String
                  var it: java.lang.Float
                  run label84@{
                     name = var4.getKey() as java.lang.String
                     it = var4.getValue() as java.lang.Float
                     this.requireName(name, "TrackRender.Auto.Radii bone")
                     if (it != null) {
                        val var7: Float = it
                        if (!java.lang.Float.isInfinite(var7) && !java.lang.Float.isNaN(var7) && it > 0.0F && it <= 256.0F) {
                           var40 = true
                           return@label84
                        }
                     }

                     var40 = false
                  }

                  if (!var40) {
                     throw IllegalArgumentException(("TrackRender.Auto.Radii.$name must be in (0,256]").toString())
                  }

                  var24.put(name, it)
               }

               var var25: RunningGearResource.WheelBones
               var var10001: Float
               var var10002: Float
               var var10003: java.util.Map
               var var10004: java.util.List
               run label70@{
                  var25 = raw.getOrder()
                  var41 = raw.isEnabled()
                  var10001 = raw.getOffsetX()
                  var10002 = raw.getOffsetY()
                  var10003 = java.util.Map.copyOf(var24)
                  if (var25 != null) {
                     val var42: RunningGearProfiles = INSTANCE
                     val var44: Array<java.lang.String> = var25.getLeft()
                     val var13: java.util.List = var42.validateNames(var44, "TrackRender.Auto.Order.Left")
                     var10004 = var13
                     if (var13 != null) {
                        return@label70
                     }
                  }

                  var10004 = CollectionsKt.emptyList()
               }

               var var10005: java.util.List
               run label65@{
                  if (var25 != null) {
                     val var43: RunningGearProfiles = INSTANCE
                     val var45: Array<java.lang.String> = var25.getRight()
                     val var14: java.util.List = var43.validateNames(var45, "TrackRender.Auto.Order.Right")
                     var10005 = var14
                     if (var14 != null) {
                        return@label65
                     }
                  }

                  var10005 = CollectionsKt.emptyList()
               }

               return TrackAutoProfile(var41, var10001, var10002, var10003, var10004, var10005, raw.getFarLinksBlocks())
            }
         }
      }
   }

   private fun validateSide(raw: TrackSide, mode: TrackRenderMode): TrackSideProfile {
      val sideName: java.lang.String = raw.getSide()
      var var46: java.lang.String
      if (sideName != null) {
         val var10000: Locale = Locale.ROOT
         var46 = sideName.toUpperCase(var10000)
      } else {
         var46 = null
      }

      if (var46 != null) {
         run label141@{
            run label140@{
               switch (var46.hashCode()) {
                  case 76:
                     if (!var46.equals("L")) {
                        throw IllegalArgumentException("invalid TrackRender side $sideName")
                     }
                     return@label140
                  case 82:
                     if (!var46.equals("R")) {
                        throw IllegalArgumentException("invalid TrackRender side $sideName")
                     }
                     break
                  case 2332679:
                     if (!var46.equals("LEFT")) {
                        throw IllegalArgumentException("invalid TrackRender side $sideName")
                     }
                     return@label140
                  case 77974012:
                     if (!var46.equals("RIGHT")) {
                        throw IllegalArgumentException("invalid TrackRender side $sideName")
                     }
                     break
                  default:
                     throw IllegalArgumentException("invalid TrackRender side $sideName")
               }

               var47 = RunningGearSide.RIGHT
               return@label141
            }

            var47 = RunningGearSide.LEFT
         }

         if (raw.getDirection() != -1 && raw.getDirection() != 1) {
            throw IllegalArgumentException(("TrackRender side ${raw.getSide()} Direction must be -1 or 1").toString())
         } else {
            run label116@{
               this.validateBounds(raw, "TrackRender side ${raw.getSide()}")
               var var32: Float = raw.getXCenter()
               if (!java.lang.Float.isInfinite(var32) && !java.lang.Float.isNaN(var32)) {
                  var32 = raw.getYBottom()
                  if (!java.lang.Float.isInfinite(var32) && !java.lang.Float.isNaN(var32)) {
                     var32 = raw.getYTop()
                     if (!java.lang.Float.isInfinite(var32) && !java.lang.Float.isNaN(var32)) {
                        var48 = true
                        return@label116
                     }
                  }
               }

               var48 = false
            }

            if (!var48) {
               throw IllegalArgumentException(("TrackRender side ${raw.getSide()} coordinates must be finite").toString())
            } else if (!(raw.getYTop() > raw.getYBottom())) {
               throw IllegalArgumentException(("TrackRender side ${raw.getSide()} YTop must exceed YBottom").toString())
            } else {
               val var35: FloatArray
               for (float element$iv : var35) {
                  if (java.lang.Float.isInfinite(it) || java.lang.Float.isNaN(it)) {
                     throw IllegalArgumentException(("TrackRender side ${raw.getSide()} RoadCenters must be finite").toString())
                  }
               }

               if (mode === TrackRenderMode.LINKS) {
                  var46 = this.requireName(raw.getLinkMovePrefix(), "TrackRender side ${raw.getSide()} LinkMovePrefix")
               } else {
                  var46 = raw.getLinkMovePrefix()
                  if (var46 == null) {
                     var46 = ""
                  }
               }

               if (mode === TrackRenderMode.LINKS) {
                  var46 = this.requireName(raw.getLinkRotationPrefix(), "TrackRender side ${raw.getSide()} LinkRotationPrefix")
               } else {
                  var46 = raw.getLinkRotationPrefix()
                  if (var46 == null) {
                     var46 = ""
                  }
               }

               var var52: RunningGearSide = var47
               val var10001: Int = raw.getDirection()
               val var10002: java.lang.String = this.requireName(raw.getTrackBone(), "TrackRender side ${raw.getSide()} TrackBone")
               val var10003: java.lang.String = this.requireName(raw.getBrokenBone(), "TrackRender side ${raw.getSide()} BrokenBone")
               val var10004: java.lang.String = this.requireName(raw.getFallbackBone(), "TrackRender side ${raw.getSide()} FallbackBone")
               var var10005: java.lang.String = var46
               var var10006: java.lang.String = var46
               var var10007: java.lang.String = raw.getLegacyFramePrefix()
               if (var10007 == null) {
                  var10007 = ""
               }

               val var10008: RunningGearResource.TrackPath = raw.getPath()
               val var53: TrackPathProfile
               if (var10008 != null) {
                  val var22: TrackPathProfile = INSTANCE.validatePath(var10008, "TrackRender side ${raw.getSide()} Path")
                  var52 = var47
                  var10005 = var46
                  var10006 = var46
                  var53 = var22
               } else {
                  var53 = null
               }

               return TrackSideProfile(var52, var10001, var10002, var10003, var10004, var10005, var10006, var10007, var53)
            }
         }
      } else {
         throw IllegalArgumentException("invalid TrackRender side $sideName")
      }
   }

   private fun validateBounds(raw: TrackBounds, name: String): TrackBoundsProfile {
      var var3: Float = raw.getYCenter()
      if (java.lang.Float.isInfinite(var3) || java.lang.Float.isNaN(var3)) {
         throw IllegalArgumentException(("$name YCenter must be finite").toString())
      } else {
         var var10000: Boolean
         run label38@{
            this.requireFinitePositive(raw.getRadius(), "$name Radius")
            var3 = raw.getZRear()
            if (!java.lang.Float.isInfinite(var3) && !java.lang.Float.isNaN(var3)) {
               var3 = raw.getZFront()
               if (!java.lang.Float.isInfinite(var3) && !java.lang.Float.isNaN(var3) && raw.getZFront() > raw.getZRear()) {
                  var10000 = true
                  return@label38
               }
            }

            var10000 = false
         }

         if (!var10000) {
            throw IllegalArgumentException(("$name ZFront must be finite and exceed ZRear").toString())
         } else {
            return TrackBoundsProfile(raw.getYCenter(), raw.getRadius(), raw.getZRear(), raw.getZFront())
         }
      }
   }

   private fun validatePath(raw: TrackPath, namePrefix: String = "TrackRender.Path"): TrackPathProfile {
      var var10000: Boolean
      run label64@{
         var var3: Float = raw.getSourceYMin()
         if (!java.lang.Float.isInfinite(var3) && !java.lang.Float.isNaN(var3)) {
            var3 = raw.getSourceYMax()
            if (!java.lang.Float.isInfinite(var3) && !java.lang.Float.isNaN(var3) && raw.getSourceYMax() > raw.getSourceYMin()) {
               var10000 = true
               return@label64
            }
         }

         var10000 = false
      }

      if (!var10000) {
         throw IllegalArgumentException(("$namePrefix source Y range is invalid").toString())
      } else {
         run label47@{
            var var6: Float = raw.getSourceZMin()
            if (!java.lang.Float.isInfinite(var6) && !java.lang.Float.isNaN(var6)) {
               var6 = raw.getSourceZMax()
               if (!java.lang.Float.isInfinite(var6) && !java.lang.Float.isNaN(var6) && raw.getSourceZMax() > raw.getSourceZMin()) {
                  var10000 = true
                  return@label47
               }
            }

            var10000 = false
         }

         if (!var10000) {
            throw IllegalArgumentException(("$namePrefix source Z range is invalid").toString())
         } else {
            val var10002: Float = raw.getSourceYMin()
            val var10003: Float = raw.getSourceYMax()
            val var10004: Float = raw.getSourceZMin()
            val var10005: Float = raw.getSourceZMax()
            val var10007: Array<FloatArray> = raw.getMoveY()
            val var10006: java.util.List = this.validateCurve(var10007, "$namePrefix.MoveY")
            val var10008: Array<FloatArray> = raw.getMoveZ()
            val var12: java.util.List = this.validateCurve(var10008, "$namePrefix.MoveZ")
            val var10009: Array<FloatArray> = raw.getRotationX()
            return TrackPathProfile(var10002, var10003, var10004, var10005, var10006, var12, this.validateCurve(var10009, "$namePrefix.RotationX"))
         }
      }
   }

   private fun validateCurve(raw: Array<out FloatArray?>, name: String): List<TrackPathKeyframe> {
      if ((raw as Array<Any>).length < 2) {
         throw IllegalArgumentException(("$name must contain at least two keyframes").toString())
      } else {
         val index: Array<Any> = raw as Array<Any>
         val var7: java.util.Collection = ArrayList((raw as Array<Any>).length)
         var `index$iv$iv`: Int = 0

         for (Object item$iv$iv : $this$mapIndexed$iv) {
            val var10001: Int = `index$iv$iv`++
            val rawValues: FloatArray = `item$iv$iv` as FloatArray
            if (`item$iv$iv` as FloatArray == null) {
               throw IllegalArgumentException(("$name keyframe $var10001 must be [finite phase, finite value]").toString())
            }

            if (rawValues.length != 2
               || java.lang.Float.isInfinite(rawValues[0])
               || java.lang.Float.isNaN(rawValues[0])
               || java.lang.Float.isInfinite(rawValues[1])
               || java.lang.Float.isNaN(rawValues[1])) {
               throw IllegalArgumentException(("$name keyframe $var10001 must be [finite phase, finite value]").toString())
            }

            var7.add(TrackPathKeyframe(rawValues[0], rawValues[1]))
         }

         val points: java.util.List = var7 as java.util.List
         if (!((CollectionsKt.first(var7 as java.util.List) as TrackPathKeyframe).getPhase() <= 0.0F)
            || !((CollectionsKt.last(var7 as java.util.List) as TrackPathKeyframe).getPhase() >= 100.0F)) {
            throw IllegalArgumentException(("$name must cover phase 0 through 100").toString())
         } else {
            var var20: Int = 1

            for (int var23 = points.size(); index < var23; index++) {
               if (!((points.get(var20) as TrackPathKeyframe).getPhase() > (points.get(var20 - 1) as TrackPathKeyframe).getPhase())) {
                  throw IllegalArgumentException(("$name phases must be strictly increasing").toString())
               }
            }

            return points
         }
      }
   }

   private fun validateNames(values: Array<out String?>, name: String): List<String> {
      val `destination$iv$iv`: java.util.Collection = ArrayList(values.length)
      var `index$iv$iv`: Int = 0

      for (Object item$iv$iv : values) {
         `destination$iv$iv`.add(INSTANCE.requireName((java.lang.String)`item$iv$iv`, "$name[${`index$iv$iv`++}]"))
      }

      return `destination$iv$iv` as MutableList<java.lang.String>
   }

   private fun requireName(value: String?, name: String): String {
      if (value == null || StringsKt.isBlank(value)) {
         throw IllegalArgumentException(("$name must be non-empty").toString())
      } else {
         return value
      }
   }

   private fun requireFinitePositive(value: Float, name: String) {
      if (java.lang.Float.isInfinite(value) || java.lang.Float.isNaN(value) || !(value > 0.0F)) {
         throw IllegalArgumentException(("$name must be finite and positive").toString())
      }
   }

   private data class Cached(profile: RunningGearProfile?, error: String?, errorLogged: Boolean = false) {
      public final val profile: RunningGearProfile?
      public final val error: String?

      public final var errorLogged: Boolean
         internal set

      init {
         this.profile = profile
         this.error = error
         this.errorLogged = errorLogged
      }

      public operator fun component1(): RunningGearProfile? {
         return this.profile
      }

      public operator fun component2(): String? {
         return this.error
      }

      public operator fun component3(): Boolean {
         return this.errorLogged
      }

      public fun copy(profile: RunningGearProfile? = this.profile, error: String? = this.error, errorLogged: Boolean = this.errorLogged): com.atsuishio.superbwarfare.client.renderer.vehicle.RunningGearProfiles.Cached {
         return RunningGearProfiles.Cached(profile, error, errorLogged)
      }

      public override fun toString(): String {
         return "Cached(profile=${this.profile}, error=${this.error}, errorLogged=${this.errorLogged})"
      }

      public override fun hashCode(): Int {
         return ((if (this.profile == null) 0 else this.profile.hashCode()) * 31 + (if (this.error == null) 0 else this.error.hashCode())) * 31
            + java.lang.Boolean.hashCode(this.errorLogged)
      }

      public override operator fun equals(other: Any?): Boolean {
         if (this === other) {
            return true
         } else if (other !is RunningGearProfiles.Cached) {
            return false
         } else {
            val var2: RunningGearProfiles.Cached = other as RunningGearProfiles.Cached
            if (!(this.profile == (other as RunningGearProfiles.Cached).profile)) {
               return false
            } else if (!(this.error == var2.error)) {
               return false
            } else {
               return this.errorLogged == var2.errorLogged
            }
         }
      }
   }
}
