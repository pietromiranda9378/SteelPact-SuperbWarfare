package com.atsuishio.superbwarfare.client.memory

import com.sun.jna.Function
import com.sun.jna.Pointer
import java.io.Closeable
import java.io.DataInputStream
import java.io.InputStream
import java.io.Serializable
import java.lang.ProcessHandle.Info
import java.nio.file.Files
import java.nio.file.LinkOption
import java.nio.file.Path
import java.util.ArrayList
import java.util.Locale
import java.util.Optional
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.jvm.functions.Function1
import net.minecraft.client.Minecraft
import net.minecraft.client.gui.screens.Screen
import net.minecraft.client.gui.screens.TitleScreen
import net.minecraftforge.api.distmarker.Dist
import net.minecraftforge.client.event.ScreenEvent.Init.Post
import net.minecraftforge.eventbus.api.EventPriority
import net.minecraftforge.eventbus.api.SubscribeEvent
import net.minecraftforge.fml.common.Mod.EventBusSubscriber
import net.minecraftforge.fml.loading.FMLPaths

@EventBusSubscriber(value = [Dist.CLIENT], modid = "superbwarfare")
public object ClientRamWarning {
   private final var shown: Boolean

   private final val preference: Path
      private final get() {
         return FMLPaths.CONFIGDIR.get().resolve("berts_vehicle_pack_startup.properties")
      }


   @SubscribeEvent(priority = EventPriority.LOW)
   public fun title(event: Post) {
      val hidden: Screen = event.getScreen()
      val var10000: TitleScreen = hidden as? TitleScreen
      if ((hidden as? TitleScreen) != null) {
         val mc: Minecraft = Minecraft.getInstance()
         if (mc.screen === var10000 && !shown) {
            var maximum: Boolean
            try {
               maximum = RamWarningPolicy.hidden(this.getPreference())
            } catch (var7: Exception) {
               maximum = false
            }

            val var9: Long = Runtime.getRuntime().maxMemory()
            if (RamWarningPolicy.shouldWarn(var9, maximum, shown)) {
               shown = true
               mc.setScreen(RamWarningScreen(var10000 as Screen, var9))
            }
         }
      }
   }

   public fun hide(): Boolean {
      var var1: Boolean
      try {
         RamWarningPolicy.hide(this.getPreference())
         var1 = true
      } catch (var3: Exception) {
         var1 = false
      }

      return var1
   }

   public fun restart(screen: RamWarningScreen): com.atsuishio.superbwarfare.client.memory.ClientRamWarning.Attempt {
      val attempt: ClientRamWarning.Attempt = ClientRamWarning.Attempt()
      val var4: Thread = Thread(ClientRamWarning::restart$lambda$9, "BVP memory restart preparation")
      var4.setDaemon(true)
      var4.start()
      return attempt
   }

   private fun currentCommand(): List<String> {
      val info: Info = ProcessHandle.current().info()
      val direct: Optional = info.arguments()
      if (direct.isPresent() && info.command().isPresent()) {
         val var16: java.util.Collection = CollectionsKt.listOf(info.command().get())
         val var10001: Any = direct.get()
         return CollectionsKt.plus(var16, var10001 as Array<Any>)
      } else {
         var var10000: java.lang.String = System.getProperty("os.name")
         val var13: Locale = Locale.ROOT
         var10000 = var10000.toLowerCase(var13)
         if (!StringsKt.contains$default(var10000, "win", false, 2, null)) {
            throw IllegalStateException("Original Java arguments are unavailable".toString())
         } else {
            val var15: Pointer = Function.getFunction("kernel32", "GetCommandLineW", 63).invokePointer(new Object[0])
            if (var15 == null) {
               throw IllegalStateException("Original Java arguments are unavailable".toString())
            } else {
               val command: java.util.List = JavaRestartArguments.parseWindowsCommandLine(var15.getWideString(0L))
               if (command.isEmpty()) {
                  throw IllegalStateException("Original Java arguments are unavailable".toString())
               } else if (!Files.isSameFile(
                  Path.of(CollectionsKt.first(command) as java.lang.String), Path.of(info.command().orElseThrow(ClientRamWarning::currentCommand$lambda$13))
               )) {
                  throw IllegalStateException("Original Java executable did not match".toString())
               } else {
                  return command
               }
            }
         }
      }
   }

   private fun currentDirectory(): Path {
      var var10000: java.lang.String = System.getProperty("os.name")
      val var8: Locale = Locale.ROOT
      var10000 = var10000.toLowerCase(var8)
      if (StringsKt.contains$default(var10000, "win", false, 2, null)) {
         val var6: CharArray = new char[32768]
         val count: Int = Function.getFunction("kernel32", "GetCurrentDirectoryW", 63).invokeInt(new Serializable[]{var6.length, var6})
         if (1 > count || count >= var6.length) {
            throw IllegalStateException("Current game directory is unavailable".toString())
         } else {
            val var12: Path = Path.of(new java.lang.String(var6, 0, count))
            return var12
         }
      } else {
         val var5: Path = Path.of("/proc/self/cwd")
         val var10: Path
         if (Files.exists(var5)) {
            var10 = var5.toRealPath()
         } else {
            var10 = Path.of(System.getProperty("user.dir")).toAbsolutePath()
         }

         return var10
      }
   }

   private fun helperClasspath(root: Path): Path {
      run label83@{
         val path: Path = root.resolve("helper-classes")
         val type: java.lang.Iterable = CollectionsKt.listOf(new Class[]{RamRestartHelper.class, RamRestartPlan.class, JavaRestartArguments.class})
         val `destination$iv$iv`: java.util.Collection = ArrayList()

         for (Object element$iv$iv : $this$flatMap$iv) {
            val var10000: java.util.Collection = CollectionsKt.listOf(var12 as Class)
            val var10001: Array<Class> = (var12 as Class).getDeclaredClasses()
            CollectionsKt.addAll(`destination$iv$iv`, CollectionsKt.plus(var10000, ArraysKt.toList(var10001)))
         }

         for (Class typex : (java.util.List)destination$iv$iv) {
            val var30: java.lang.String = typex.getName()
            val var21: java.lang.String = "${StringsKt.replace$default(var30, '.', '/', false, 4, null)}.class"
            val destination: Path = path.resolve(var21)
            Files.createDirectories(destination.getParent())
            val var22: Closeable = typex.getResourceAsStream("/$var21")
            var var23: java.lang.Throwable = null

            try {
               try {
                  val var24: InputStream = var22 as InputStream
                  if (var22 as InputStream == null) {
                     throw IllegalStateException("Restart helper class is unavailable".toString())
                  }

                  val var25: Long = Files.copy(var24, destination)
               } catch (var15: java.lang.Throwable) {
                  var23 = var15
                  throw var15
               }
            } catch (var16: java.lang.Throwable) {
               CloseableKt.closeFinally(var22, var23)
            }

            CloseableKt.closeFinally(var22, null)
         }

         return path
      }
   }

   private fun preserveNatives(command: MutableList<String>, directory: Path, root: Path) {
      // $VF: Couldn't be decompiled
      // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
      // java.lang.ClassCastException: class org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent cannot be cast to class org.jetbrains.java.decompiler.modules.decompiler.exps.IfExprent (org.jetbrains.java.decompiler.modules.decompiler.exps.InvocationExprent and org.jetbrains.java.decompiler.modules.decompiler.exps.IfExprent are in unnamed module of loader 'app')
      //   at org.jetbrains.java.decompiler.modules.decompiler.stats.IfStatement.initExprents(IfStatement.java:276)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:189)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.initStatementExprents(ExprProcessor.java:192)
      //   at org.jetbrains.java.decompiler.modules.decompiler.ExprProcessor.processStatement(ExprProcessor.java:148)
      //
      // Bytecode:
      // 000: new java/util/HashMap
      // 003: dup
      // 004: invokespecial java/util/HashMap.<init> ()V
      // 007: astore 4
      // 009: lconst_0
      // 00a: lstore 31
      // 00c: bipush 0
      // 00d: istore 5
      // 00f: aload 1
      // 010: invokestatic com/atsuishio/superbwarfare/client/memory/JavaRestartArguments.launcherTargetIndex (Ljava/util/List;)I
      // 013: istore 6
      // 015: bipush 1
      // 016: istore 7
      // 018: iload 7
      // 01a: iload 6
      // 01c: if_icmpge 3de
      // 01f: bipush 2
      // 020: anewarray 285
      // 023: astore 10
      // 025: aload 10
      // 027: bipush 0
      // 028: ldc_w "-Djava.library.path="
      // 02b: aastore
      // 02c: aload 10
      // 02e: bipush 1
      // 02f: ldc_w "-Dorg.lwjgl.librarypath="
      // 032: aastore
      // 033: aload 10
      // 035: invokestatic kotlin/collections/CollectionsKt.listOf ([Ljava/lang/Object;)Ljava/util/List
      // 038: checkcast java/lang/Iterable
      // 03b: astore 10
      // 03d: bipush 0
      // 03e: istore 11
      // 040: aload 10
      // 042: invokeinterface java/lang/Iterable.iterator ()Ljava/util/Iterator; 1
      // 047: astore 12
      // 049: aload 12
      // 04b: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 050: ifeq 081
      // 053: aload 12
      // 055: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 05a: astore 13
      // 05c: aload 13
      // 05e: checkcast java/lang/String
      // 061: astore 14
      // 063: bipush 0
      // 064: istore 15
      // 066: aload 1
      // 067: iload 7
      // 069: invokeinterface java/util/List.get (I)Ljava/lang/Object; 2
      // 06e: checkcast java/lang/String
      // 071: aload 14
      // 073: bipush 0
      // 074: bipush 2
      // 075: aconst_null
      // 076: invokestatic kotlin/text/StringsKt.startsWith$default (Ljava/lang/String;Ljava/lang/String;ZILjava/lang/Object;)Z
      // 079: ifeq 049
      // 07c: aload 13
      // 07e: goto 082
      // 081: aconst_null
      // 082: checkcast java/lang/String
      // 085: dup
      // 086: ifnonnull 08d
      // 089: pop
      // 08a: goto 3d8
      // 08d: astore 8
      // 08f: aload 1
      // 090: iload 7
      // 092: invokeinterface java/util/List.get (I)Ljava/lang/Object; 2
      // 097: checkcast java/lang/String
      // 09a: aload 8
      // 09c: invokevirtual java/lang/String.length ()I
      // 09f: invokevirtual java/lang/String.substring (I)Ljava/lang/String
      // 0a2: dup
      // 0a3: ldc_w "substring(...)"
      // 0a6: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 0a9: checkcast java/lang/CharSequence
      // 0ac: bipush 1
      // 0ad: newarray 5
      // 0af: astore 10
      // 0b1: aload 10
      // 0b3: bipush 0
      // 0b4: getstatic java/io/File.pathSeparatorChar C
      // 0b7: castore
      // 0b8: aload 10
      // 0ba: bipush 0
      // 0bb: bipush 0
      // 0bc: bipush 6
      // 0be: aconst_null
      // 0bf: invokestatic kotlin/text/StringsKt.split$default (Ljava/lang/CharSequence;[CZIILjava/lang/Object;)Ljava/util/List
      // 0c2: checkcast java/lang/Iterable
      // 0c5: astore 10
      // 0c7: bipush 0
      // 0c8: istore 11
      // 0ca: aload 10
      // 0cc: astore 12
      // 0ce: new java/util/ArrayList
      // 0d1: dup
      // 0d2: aload 10
      // 0d4: bipush 10
      // 0d6: invokestatic kotlin/collections/CollectionsKt.collectionSizeOrDefault (Ljava/lang/Iterable;I)I
      // 0d9: invokespecial java/util/ArrayList.<init> (I)V
      // 0dc: checkcast java/util/Collection
      // 0df: astore 13
      // 0e1: bipush 0
      // 0e2: istore 14
      // 0e4: aload 12
      // 0e6: invokeinterface java/lang/Iterable.iterator ()Ljava/util/Iterator; 1
      // 0eb: astore 15
      // 0ed: aload 15
      // 0ef: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 0f4: ifeq 3a3
      // 0f7: aload 15
      // 0f9: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 0fe: astore 16
      // 100: aload 13
      // 102: aload 16
      // 104: checkcast java/lang/String
      // 107: astore 17
      // 109: astore 30
      // 10b: bipush 0
      // 10c: istore 18
      // 10e: aload 2
      // 10f: aload 17
      // 111: invokeinterface java/nio/file/Path.resolve (Ljava/lang/String;)Ljava/nio/file/Path; 2
      // 116: invokeinterface java/nio/file/Path.toAbsolutePath ()Ljava/nio/file/Path; 1
      // 11b: invokeinterface java/nio/file/Path.normalize ()Ljava/nio/file/Path; 1
      // 120: astore 19
      // 122: aload 19
      // 124: bipush 0
      // 125: anewarray 418
      // 128: invokestatic java/nio/file/Files.isDirectory (Ljava/nio/file/Path;[Ljava/nio/file/LinkOption;)Z
      // 12b: ifne 133
      // 12e: aload 17
      // 130: goto 397
      // 133: aload 4
      // 135: aload 19
      // 137: invokevirtual java/util/HashMap.get (Ljava/lang/Object;)Ljava/lang/Object
      // 13a: checkcast java/nio/file/Path
      // 13d: dup
      // 13e: ifnull 14e
      // 141: astore 20
      // 143: bipush 0
      // 144: istore 21
      // 146: aload 20
      // 148: invokevirtual java/lang/Object.toString ()Ljava/lang/String
      // 14b: goto 397
      // 14e: pop
      // 14f: aload 19
      // 151: bipush 4
      // 152: bipush 0
      // 153: anewarray 625
      // 156: invokestatic java/nio/file/Files.walk (Ljava/nio/file/Path;I[Ljava/nio/file/FileVisitOption;)Ljava/util/stream/Stream
      // 159: checkcast java/lang/AutoCloseable
      // 15c: astore 22
      // 15e: aconst_null
      // 15f: astore 20
      // 161: nop
      // 162: aload 22
      // 164: checkcast java/util/stream/Stream
      // 167: astore 21
      // 169: bipush 0
      // 16a: istore 23
      // 16c: aload 21
      // 16e: invokedynamic invoke ()Lkotlin/jvm/functions/Function1; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Ljava/lang/Object;, com/atsuishio/superbwarfare/client/memory/ClientRamWarning.preserveNatives$lambda$31$lambda$24$lambda$22 (Ljava/nio/file/Path;)Z, (Ljava/nio/file/Path;)Ljava/lang/Boolean; ]
      // 173: invokedynamic test (Lkotlin/jvm/functions/Function1;)Ljava/util/function/Predicate; bsm=java/lang/invoke/LambdaMetafactory.metafactory (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodType;Ljava/lang/invoke/MethodHandle;Ljava/lang/invoke/MethodType;)Ljava/lang/invoke/CallSite; args=[ (Ljava/lang/Object;)Z, com/atsuishio/superbwarfare/client/memory/ClientRamWarning.preserveNatives$lambda$31$lambda$24$lambda$23 (Lkotlin/jvm/functions/Function1;Ljava/lang/Object;)Z, (Ljava/lang/Object;)Z ]
      // 178: invokeinterface java/util/stream/Stream.filter (Ljava/util/function/Predicate;)Ljava/util/stream/Stream; 2
      // 17d: ldc2_w 257
      // 180: invokeinterface java/util/stream/Stream.limit (J)Ljava/util/stream/Stream; 3
      // 185: invokeinterface java/util/stream/Stream.toList ()Ljava/util/List; 1
      // 18a: astore 21
      // 18c: aload 22
      // 18e: aload 20
      // 190: invokestatic kotlin/jdk7/AutoCloseableKt.closeFinally (Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V
      // 193: aload 21
      // 195: goto 1ad
      // 198: astore 21
      // 19a: aload 21
      // 19c: astore 20
      // 19e: aload 21
      // 1a0: athrow
      // 1a1: astore 21
      // 1a3: aload 22
      // 1a5: aload 20
      // 1a7: invokestatic kotlin/jdk7/AutoCloseableKt.closeFinally (Ljava/lang/AutoCloseable;Ljava/lang/Throwable;)V
      // 1aa: aload 21
      // 1ac: athrow
      // 1ad: astore 24
      // 1af: aload 24
      // 1b1: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNull (Ljava/lang/Object;)V
      // 1b4: aload 24
      // 1b6: checkcast java/lang/Iterable
      // 1b9: astore 22
      // 1bb: bipush 0
      // 1bc: istore 20
      // 1be: aload 22
      // 1c0: instanceof java/util/Collection
      // 1c3: ifeq 1d7
      // 1c6: aload 22
      // 1c8: checkcast java/util/Collection
      // 1cb: invokeinterface java/util/Collection.isEmpty ()Z 1
      // 1d0: ifeq 1d7
      // 1d3: bipush 1
      // 1d4: goto 270
      // 1d7: aload 22
      // 1d9: invokeinterface java/lang/Iterable.iterator ()Ljava/util/Iterator; 1
      // 1de: astore 21
      // 1e0: aload 21
      // 1e2: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 1e7: ifeq 26f
      // 1ea: aload 21
      // 1ec: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 1f1: astore 23
      // 1f3: aload 23
      // 1f5: checkcast java/nio/file/Path
      // 1f8: astore 25
      // 1fa: bipush 0
      // 1fb: istore 26
      // 1fd: aload 25
      // 1ff: invokeinterface java/nio/file/Path.getFileName ()Ljava/nio/file/Path; 1
      // 204: invokevirtual java/lang/Object.toString ()Ljava/lang/String
      // 207: astore 27
      // 209: getstatic java/util/Locale.ROOT Ljava/util/Locale
      // 20c: dup
      // 20d: ldc_w "ROOT"
      // 210: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 213: aload 27
      // 215: swap
      // 216: invokevirtual java/lang/String.toLowerCase (Ljava/util/Locale;)Ljava/lang/String
      // 219: dup
      // 21a: ldc_w "toLowerCase(...)"
      // 21d: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 220: astore 28
      // 222: bipush 0
      // 223: istore 29
      // 225: aload 28
      // 227: checkcast java/lang/CharSequence
      // 22a: ldc_w "lwjgl"
      // 22d: checkcast java/lang/CharSequence
      // 230: bipush 0
      // 231: bipush 2
      // 232: aconst_null
      // 233: invokestatic kotlin/text/StringsKt.contains$default (Ljava/lang/CharSequence;Ljava/lang/CharSequence;ZILjava/lang/Object;)Z
      // 236: ifne 261
      // 239: aload 28
      // 23b: checkcast java/lang/CharSequence
      // 23e: ldc_w "glfw"
      // 241: checkcast java/lang/CharSequence
      // 244: bipush 0
      // 245: bipush 2
      // 246: aconst_null
      // 247: invokestatic kotlin/text/StringsKt.contains$default (Ljava/lang/CharSequence;Ljava/lang/CharSequence;ZILjava/lang/Object;)Z
      // 24a: ifne 261
      // 24d: aload 28
      // 24f: checkcast java/lang/CharSequence
      // 252: ldc_w "openal"
      // 255: checkcast java/lang/CharSequence
      // 258: bipush 0
      // 259: bipush 2
      // 25a: aconst_null
      // 25b: invokestatic kotlin/text/StringsKt.contains$default (Ljava/lang/CharSequence;Ljava/lang/CharSequence;ZILjava/lang/Object;)Z
      // 25e: ifeq 265
      // 261: bipush 1
      // 262: goto 266
      // 265: bipush 0
      // 266: nop
      // 267: nop
      // 268: ifeq 1e0
      // 26b: bipush 0
      // 26c: goto 270
      // 26f: bipush 1
      // 270: ifeq 278
      // 273: aload 17
      // 275: goto 397
      // 278: aload 24
      // 27a: invokeinterface java/util/List.size ()I 1
      // 27f: sipush 256
      // 282: if_icmpgt 289
      // 285: bipush 1
      // 286: goto 28a
      // 289: bipush 0
      // 28a: ifne 2a2
      // 28d: bipush 0
      // 28e: istore 20
      // 290: ldc_w "Native library set is too large"
      // 293: astore 20
      // 295: new java/lang/IllegalStateException
      // 298: dup
      // 299: aload 20
      // 29b: invokevirtual java/lang/Object.toString ()Ljava/lang/String
      // 29e: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
      // 2a1: athrow
      // 2a2: aload 3
      // 2a3: aload 4
      // 2a5: invokevirtual java/util/HashMap.size ()I
      // 2a8: invokedynamic makeConcatWithConstants (I)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "natives-\u0001" ]
      // 2ad: invokeinterface java/nio/file/Path.resolve (Ljava/lang/String;)Ljava/nio/file/Path; 2
      // 2b2: astore 22
      // 2b4: aload 24
      // 2b6: invokeinterface java/util/List.iterator ()Ljava/util/Iterator; 1
      // 2bb: astore 20
      // 2bd: aload 20
      // 2bf: invokeinterface java/util/Iterator.hasNext ()Z 1
      // 2c4: ifeq 383
      // 2c7: aload 20
      // 2c9: invokeinterface java/util/Iterator.next ()Ljava/lang/Object; 1
      // 2ce: checkcast java/nio/file/Path
      // 2d1: astore 21
      // 2d3: iload 5
      // 2d5: bipush 1
      // 2d6: iadd
      // 2d7: istore 5
      // 2d9: iload 5
      // 2db: sipush 256
      // 2de: if_icmpgt 2e5
      // 2e1: bipush 1
      // 2e2: goto 2e6
      // 2e5: bipush 0
      // 2e6: ifne 2fe
      // 2e9: bipush 0
      // 2ea: istore 25
      // 2ec: ldc_w "Native library set is too large"
      // 2ef: astore 25
      // 2f1: new java/lang/IllegalStateException
      // 2f4: dup
      // 2f5: aload 25
      // 2f7: invokevirtual java/lang/Object.toString ()Ljava/lang/String
      // 2fa: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
      // 2fd: athrow
      // 2fe: lload 31
      // 300: aload 21
      // 302: invokestatic java/nio/file/Files.size (Ljava/nio/file/Path;)J
      // 305: ladd
      // 306: lstore 31
      // 308: lload 31
      // 30a: ldc2_w 268435456
      // 30d: lcmp
      // 30e: ifgt 315
      // 311: bipush 1
      // 312: goto 316
      // 315: bipush 0
      // 316: ifne 32e
      // 319: bipush 0
      // 31a: istore 25
      // 31c: ldc_w "Native library set is too large"
      // 31f: astore 25
      // 321: new java/lang/IllegalStateException
      // 324: dup
      // 325: aload 25
      // 327: invokevirtual java/lang/Object.toString ()Ljava/lang/String
      // 32a: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
      // 32d: athrow
      // 32e: aload 22
      // 330: aload 19
      // 332: aload 21
      // 334: invokeinterface java/nio/file/Path.relativize (Ljava/nio/file/Path;)Ljava/nio/file/Path; 2
      // 339: invokeinterface java/nio/file/Path.resolve (Ljava/nio/file/Path;)Ljava/nio/file/Path; 2
      // 33e: invokeinterface java/nio/file/Path.normalize ()Ljava/nio/file/Path; 1
      // 343: astore 23
      // 345: aload 23
      // 347: aload 3
      // 348: invokeinterface java/nio/file/Path.startsWith (Ljava/nio/file/Path;)Z 2
      // 34d: ifne 365
      // 350: bipush 0
      // 351: istore 26
      // 353: ldc_w "Invalid native library path"
      // 356: astore 26
      // 358: new java/lang/IllegalStateException
      // 35b: dup
      // 35c: aload 26
      // 35e: invokevirtual java/lang/Object.toString ()Ljava/lang/String
      // 361: invokespecial java/lang/IllegalStateException.<init> (Ljava/lang/String;)V
      // 364: athrow
      // 365: aload 23
      // 367: invokeinterface java/nio/file/Path.getParent ()Ljava/nio/file/Path; 1
      // 36c: bipush 0
      // 36d: anewarray 516
      // 370: invokestatic java/nio/file/Files.createDirectories (Ljava/nio/file/Path;[Ljava/nio/file/attribute/FileAttribute;)Ljava/nio/file/Path
      // 373: pop
      // 374: aload 21
      // 376: aload 23
      // 378: bipush 0
      // 379: anewarray 535
      // 37c: invokestatic java/nio/file/Files.copy (Ljava/nio/file/Path;Ljava/nio/file/Path;[Ljava/nio/file/CopyOption;)Ljava/nio/file/Path
      // 37f: pop
      // 380: goto 2bd
      // 383: aload 4
      // 385: checkcast java/util/Map
      // 388: aload 19
      // 38a: aload 22
      // 38c: invokeinterface java/util/Map.put (Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object; 3
      // 391: pop
      // 392: aload 22
      // 394: invokevirtual java/lang/Object.toString ()Ljava/lang/String
      // 397: aload 30
      // 399: swap
      // 39a: invokeinterface java/util/Collection.add (Ljava/lang/Object;)Z 2
      // 39f: pop
      // 3a0: goto 0ed
      // 3a3: aload 13
      // 3a5: checkcast java/util/List
      // 3a8: nop
      // 3a9: astore 9
      // 3ab: aload 1
      // 3ac: iload 7
      // 3ae: aload 8
      // 3b0: aload 9
      // 3b2: checkcast java/lang/Iterable
      // 3b5: getstatic java/io/File.pathSeparator Ljava/lang/String
      // 3b8: dup
      // 3b9: ldc_w "pathSeparator"
      // 3bc: invokestatic kotlin/jvm/internal/Intrinsics.checkNotNullExpressionValue (Ljava/lang/Object;Ljava/lang/String;)V
      // 3bf: checkcast java/lang/CharSequence
      // 3c2: aconst_null
      // 3c3: aconst_null
      // 3c4: bipush 0
      // 3c5: aconst_null
      // 3c6: aconst_null
      // 3c7: bipush 62
      // 3c9: aconst_null
      // 3ca: invokestatic kotlin/collections/CollectionsKt.joinToString$default (Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;ILjava/lang/CharSequence;Lkotlin/jvm/functions/Function1;ILjava/lang/Object;)Ljava/lang/String
      // 3cd: invokedynamic makeConcatWithConstants (Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String; bsm=java/lang/invoke/StringConcatFactory.makeConcatWithConstants (Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite; args=[ "\u0001\u0001" ]
      // 3d2: invokeinterface java/util/List.set (ILjava/lang/Object;)Ljava/lang/Object; 3
      // 3d7: pop
      // 3d8: iinc 7 1
      // 3db: goto 018
      // 3de: return
   }

   @JvmStatic
   fun `restart$lambda$9$lambda$4`(`$helper`: Process): Int {
      return DataInputStream(`$helper`.getInputStream()).readInt()
   }

   @JvmStatic
   fun `restart$lambda$9$lambda$6`(`$attempt`: ClientRamWarning.Attempt, `$mc`: Minecraft, `$screen`: RamWarningScreen) {
      if (!`$attempt`.getCancelled$superbwarfare().get() && `$mc`.screen === `$screen`) {
         `$attempt`.setCommitted$superbwarfare(true)
         `$screen`.restarting()
         `$mc`.stop()
      } else {
         `$attempt`.cancel()
      }
   }

   @JvmStatic
   fun `restart$lambda$9$lambda$7`(`$attempt`: ClientRamWarning.Attempt) {
      RamRestartHelper.cleanup(`$attempt`.getTemporary$superbwarfare())
   }

   @JvmStatic
   fun `restart$lambda$9$lambda$8`(`$mc`: Minecraft, `$screen`: RamWarningScreen) {
      if (`$mc`.screen === `$screen`) {
         `$screen`.failed()
      }
   }

   @JvmStatic
   fun `currentCommand$lambda$13`(): IllegalStateException {
      return IllegalStateException("Original Java executable is unavailable")
   }

   @JvmStatic
   fun `preserveNatives$lambda$31$lambda$24$lambda$22`(path: Path): Boolean {
      if (Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)) {
         val var4: java.lang.String = path.getFileName().toString()
         val var10000: Locale = Locale.ROOT
         val var5: java.lang.String = var4.toLowerCase(var10000)
         if (StringsKt.endsWith$default(var5, ".dll", false, 2, null)
            || StringsKt.endsWith$default(var5, ".so", false, 2, null)
            || StringsKt.endsWith$default(var5, ".dylib", false, 2, null)
            || StringsKt.endsWith$default(var5, ".jnilib", false, 2, null)) {
            return true
         }
      }

      return false
   }

   @JvmStatic
   fun `preserveNatives$lambda$31$lambda$24$lambda$23`(`$tmp0`: Function1, p0: Any): Boolean {
      return `$tmp0`.invoke(p0) as java.lang.Boolean
   }

   public class Attempt internal constructor() {
      internal final val cancelled: AtomicBoolean = AtomicBoolean(false)
      internal final var helper: Process?
      internal final var temporary: Path?
      internal final var committed: Boolean

      public fun cancel() {
         if (!this.committed) {
            this.cancelled.set(true)
            if (this.helper != null) {
               val process: Process = this.helper
               this.helper.destroy()
               process.onExit().thenRun(ClientRamWarning.Attempt::cancel$lambda$1$lambda$0)
            }
         }
      }

      @JvmStatic
      fun `cancel$lambda$1$lambda$0`(`this$0`: ClientRamWarning.Attempt) {
         RamRestartHelper.cleanup(`this$0`.temporary)
      }
   }
}
