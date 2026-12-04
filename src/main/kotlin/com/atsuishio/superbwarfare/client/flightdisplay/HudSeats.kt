package com.atsuishio.superbwarfare.client.flightdisplay

import com.atsuishio.superbwarfare.resource.vehicle.DefaultVehicleResource
import com.atsuishio.superbwarfare.resource.vehicle.DefaultVehicleResource.HeadUpDisplayResource

public object HudSeats {
   @JvmStatic
   public fun of(resource: DefaultVehicleResource): List<HeadUpDisplayResource> {
      return of(resource.getHeadUpDisplay(), resource.getHeadUpDisplays())
   }

   @JvmStatic
   public fun of(one: HeadUpDisplayResource?, more: Array<HeadUpDisplayResource?>?): List<HeadUpDisplayResource> {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.NullPointerException: Cannot read field "bytecode" because the return value of "org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent.getInstance()" is null
      //   at org.vineflower.kotlin.pass.KMergePass.matchForEach(KMergePass.java:165)
      //   at org.vineflower.kotlin.pass.KMergePass.enhanceLoop(KMergePass.java:52)
      //   at org.vineflower.kotlin.pass.KMergePass.enhanceLoopsRec(KMergePass.java:39)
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
      // 00: aload 1
      // 01: ifnonnull 1d
      // 04: aload 0
      // 05: ifnull 19
      // 08: getstatic com/atsuishio/superbwarfare/client/flightdisplay/HudSeats.INSTANCE Lcom/atsuishio/superbwarfare/client/flightdisplay/HudSeats
      // 0b: aload 0
      // 0c: invokespecial com/atsuishio/superbwarfare/client/flightdisplay/HudSeats.usable (Lcom/atsuishio/superbwarfare/resource/vehicle/DefaultVehicleResource$HeadUpDisplayResource;)Z
      // 0f: ifeq 19
      // 12: aload 0
      // 13: invokestatic kotlin/collections/CollectionsKt.listOf (Ljava/lang/Object;)Ljava/util/List
      // 16: goto 1c
      // 19: invokestatic kotlin/collections/CollectionsKt.emptyList ()Ljava/util/List
      // 1c: areturn
      // 1d: new java/util/ArrayList
      // 20: dup
      // 21: aload 1
      // 22: arraylength
      // 23: bipush 1
      // 24: iadd
      // 25: invokespecial java/util/ArrayList.<init> (I)V
      // 28: astore 2
      // 29: new java/util/HashSet
      // 2c: dup
      // 2d: invokespecial java/util/HashSet.<init> ()V
      // 30: astore 3
      // 31: aload 0
      // 32: ifnull 53
      // 35: getstatic com/atsuishio/superbwarfare/client/flightdisplay/HudSeats.INSTANCE Lcom/atsuishio/superbwarfare/client/flightdisplay/HudSeats
      // 38: aload 0
      // 39: invokespecial com/atsuishio/superbwarfare/client/flightdisplay/HudSeats.usable (Lcom/atsuishio/superbwarfare/resource/vehicle/DefaultVehicleResource$HeadUpDisplayResource;)Z
      // 3c: ifeq 53
      // 3f: aload 3
      // 40: aload 0
      // 41: getfield com/atsuishio/superbwarfare/resource/vehicle/DefaultVehicleResource$HeadUpDisplayResource.seat I
      // 44: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer
      // 47: invokevirtual java/util/HashSet.add (Ljava/lang/Object;)Z
      // 4a: ifeq 53
      // 4d: aload 2
      // 4e: aload 0
      // 4f: invokevirtual java/util/ArrayList.add (Ljava/lang/Object;)Z
      // 52: pop
      // 53: aload 1
      // 54: invokestatic kotlin/jvm/internal/ArrayIteratorKt.iterator ([Ljava/lang/Object;)Ljava/util/Iterator
      // 57: astore 4
      // 59: aload 4
      // 5b: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 60: ifeq 98
      // 63: aload 4
      // 65: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 6a: checkcast com/atsuishio/superbwarfare/resource/vehicle/DefaultVehicleResource$HeadUpDisplayResource
      // 6d: astore 5
      // 6f: aload 5
      // 71: ifnull 59
      // 74: getstatic com/atsuishio/superbwarfare/client/flightdisplay/HudSeats.INSTANCE Lcom/atsuishio/superbwarfare/client/flightdisplay/HudSeats
      // 77: aload 5
      // 79: invokespecial com/atsuishio/superbwarfare/client/flightdisplay/HudSeats.usable (Lcom/atsuishio/superbwarfare/resource/vehicle/DefaultVehicleResource$HeadUpDisplayResource;)Z
      // 7c: ifeq 59
      // 7f: aload 3
      // 80: aload 5
      // 82: getfield com/atsuishio/superbwarfare/resource/vehicle/DefaultVehicleResource$HeadUpDisplayResource.seat I
      // 85: invokestatic java/lang/Integer.valueOf (I)Ljava/lang/Integer
      // 88: invokevirtual java/util/HashSet.add (Ljava/lang/Object;)Z
      // 8b: ifeq 59
      // 8e: aload 2
      // 8f: aload 5
      // 91: invokevirtual java/util/ArrayList.add (Ljava/lang/Object;)Z
      // 94: pop
      // 95: goto 59
      // 98: aload 2
      // 99: checkcast java/util/List
      // 9c: areturn
   }

   @JvmStatic
   public fun liveFor(seat: Int, all: List<HeadUpDisplayResource>): HeadUpDisplayResource? {
      val var10000: DefaultVehicleResource.HeadUpDisplayResource
      if (seat < 0) {
         var10000 = null
      } else {
         run label24@{
            val `$this$firstOrNull$iv`: java.lang.Iterable
            for (Object element$iv : $this$firstOrNull$iv) {
               if ((`element$iv` as DefaultVehicleResource.HeadUpDisplayResource).seat == seat) {
                  var8 = `element$iv`
                  return@label24
               }
            }

            var8 = null
         }

         var10000 = var8 as DefaultVehicleResource.HeadUpDisplayResource
      }

      return var10000
   }

   private fun usable(r: HeadUpDisplayResource): Boolean {
      return r.frame == "VEHICLE_LOCAL_BLOCKS"
   }
}
