package com.atsuishio.superbwarfare.client.memory;

import com.atsuishio.superbwarfare.Mod;
import com.sun.jna.Function;
import com.sun.jna.Pointer;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.InputStream;
import java.io.Serializable;
import java.lang.ProcessBuilder.Redirect;
import java.lang.ProcessHandle.Info;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.io.CloseableKt;
import kotlin.jdk7.AutoCloseableKt;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.Intrinsics;
import kotlin.text.StringsKt;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent.Init.Post;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.loading.FMLPaths;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@EventBusSubscriber(value = Dist.CLIENT, modid = "superbwarfare")
public final class ClientRamWarning {
   @NotNull
   public static final ClientRamWarning INSTANCE = new ClientRamWarning();
   private static boolean shown;

   private ClientRamWarning() {
   }

   private final Path getPreference() {
      return FMLPaths.CONFIGDIR.get().resolve("berts_vehicle_pack_startup.properties");
   }

   @SubscribeEvent(priority = EventPriority.LOW)
   public static void __sub_title_1(@NotNull Post event) {
      INSTANCE.title(event);
   }

   public final void title(@NotNull Post event) {
      Intrinsics.checkNotNullParameter(event, "event");
      Screen hidden = event.getScreen();
      TitleScreen var10000 = hidden instanceof TitleScreen ? (TitleScreen)hidden : null;
      if ((hidden instanceof TitleScreen ? (TitleScreen)hidden : null) != null) {
         TitleScreen screen = var10000;
         Minecraft mc = Minecraft.getInstance();
         if (mc.screen == screen && !shown) {
            boolean maximum;
            try {
               maximum = RamWarningPolicy.hidden(this.getPreference());
            } catch (Exception var7) {
               maximum = false;
            }

            long maximumx = Runtime.getRuntime().maxMemory();
            if (RamWarningPolicy.shouldWarn(maximumx, maximum, shown)) {
               shown = true;
               mc.setScreen(new RamWarningScreen((Screen)screen, maximumx));
            }
         }
      }
   }

   public final boolean hide() {
      boolean var1;
      try {
         RamWarningPolicy.hide(this.getPreference());
         var1 = true;
      } catch (Exception var3) {
         var1 = false;
      }

      return var1;
   }

   @NotNull
   public final ClientRamWarning.Attempt restart(@NotNull RamWarningScreen screen) {
      Intrinsics.checkNotNullParameter(screen, "screen");
      ClientRamWarning.Attempt attempt = new ClientRamWarning.Attempt();
      Minecraft mc = Minecraft.getInstance();
      Thread var4 = new Thread(() -> ClientRamWarning.restart$lambda$9(attempt, mc, screen), "BVP memory restart preparation");
      int $i$a$_apply_ClientRamWarning$restart$2 = 0;
      var4.setDaemon(true);
      var4.start();
      return attempt;
   }

   private final List<String> currentCommand() {
      Info info = ProcessHandle.current().info();
      Optional direct = info.arguments();
      if (direct.isPresent() && info.command().isPresent()) {
         Collection var16 = CollectionsKt.listOf(info.command().get());
         Object var10001 = direct.get();
         Intrinsics.checkNotNullExpressionValue(var10001, "get(...)");
         return CollectionsKt.plus(var16, (Object[])var10001);
      } else {
         String var10000 = System.getProperty("os.name");
         Intrinsics.checkNotNullExpressionValue(var10000, "getProperty(...)");
         String pointer = var10000;
         Locale var13 = Locale.ROOT;
         Intrinsics.checkNotNullExpressionValue(Locale.ROOT, "ROOT");
         var10000 = pointer.toLowerCase(var13);
         Intrinsics.checkNotNullExpressionValue(var10000, "toLowerCase(...)");
         if (!StringsKt.contains(var10000, "win", false)) {
            int $i$a$_check_ClientRamWarning$currentCommand$1 = 0;
            String var10 = "Original Java arguments are unavailable";
            throw new IllegalStateException(var10.toString());
         } else {
            Pointer var15 = Function.getFunction("kernel32", "GetCommandLineW", 63).invokePointer(new Object[0]);
            if (var15 == null) {
               throw new IllegalStateException("Original Java arguments are unavailable".toString());
            } else {
               Pointer pointerx = var15;
               List command = JavaRestartArguments.parseWindowsCommandLine(pointerx.getWideString(0L));
               Intrinsics.checkNotNull(command);
               if (command.isEmpty()) {
                  int $i$a$_check_ClientRamWarning$currentCommand$2 = 0;
                  String var11 = "Original Java arguments are unavailable";
                  throw new IllegalStateException(var11.toString());
               } else {
                  String expected = info.command().orElseThrow(ClientRamWarning::currentCommand$lambda$13);
                  try {
                     if (!Files.isSameFile(Path.of((String)CollectionsKt.first(command)), Path.of(expected))) {
                        int $i$a$_check_ClientRamWarning$currentCommand$3 = 0;
                        String var12 = "Original Java executable did not match";
                        throw new IllegalStateException(var12.toString());
                     } else {
                        return command;
                     }
                  } catch (java.io.IOException e) {
                     throw new java.io.UncheckedIOException(e);
                  }
               }
            }
         }
      }
   }

   private final Path currentDirectory() {
      String var10000 = System.getProperty("os.name");
      Intrinsics.checkNotNullExpressionValue(var10000, "getProperty(...)");
      String proc = var10000;
      Locale var8 = Locale.ROOT;
      Intrinsics.checkNotNullExpressionValue(Locale.ROOT, "ROOT");
      var10000 = proc.toLowerCase(var8);
      Intrinsics.checkNotNullExpressionValue(var10000, "toLowerCase(...)");
      if (StringsKt.contains(var10000, "win", false)) {
         char[] buffer = new char[32768];
         Function var11 = Function.getFunction("kernel32", "GetCurrentDirectoryW", 63);
         Serializable[] var3 = new Serializable[]{buffer.length, buffer};
         int count = var11.invokeInt(var3);
         if (1 <= count ? count >= buffer.length : true) {
            int $i$a$_check_ClientRamWarning$currentDirectory$1 = 0;
            String var7 = "Current game directory is unavailable";
            throw new IllegalStateException(var7.toString());
         } else {
            Path var12 = Path.of(new String(buffer, 0, count));
            Intrinsics.checkNotNullExpressionValue(var12, "of(...)");
            return var12;
         }
      } else {
         Path procx = Path.of("/proc/self/cwd");
         Path var10;
         if (Files.exists(procx)) {
            try {
               var10 = procx.toRealPath();
               Intrinsics.checkNotNullExpressionValue(var10, "toRealPath(...)");
            } catch (java.io.IOException e) {
               throw new java.io.UncheckedIOException(e);
            }
         } else {
            var10 = Path.of(System.getProperty("user.dir")).toAbsolutePath();
            Intrinsics.checkNotNullExpressionValue(var10, "toAbsolutePath(...)");
         }

         return var10;
      }
   }

   private final Path helperClasspath(Path root) {
      Path path = root.resolve("helper-classes");
      Class[] var4 = new Class[]{RamRestartHelper.class, RamRestartPlan.class, JavaRestartArguments.class};
      List types = CollectionsKt.listOf(var4);
      Iterable $this$flatMap$iv = types;
      int $i$f$flatMap = 0;
      var destination$iv$iv = new ArrayList();
      int $i$f$flatMapTo = 0;

      for (Object element$iv$iv : $this$flatMap$iv) {
         Class it = (Class)element$iv$iv;
         int $i$a$_flatMap_ClientRamWarning$helperClasspath$1 = 0;
         Collection var10000 = CollectionsKt.listOf(it);
         Class[] var10001 = it.getDeclaredClasses();
         Intrinsics.checkNotNullExpressionValue(var10001, "getDeclaredClasses(...)");
         Iterable list$iv$iv = CollectionsKt.plus(var10000, ArraysKt.toList(var10001));
         CollectionsKt.addAll(destination$iv$iv, list$iv$iv);
      }

      for (Object _typeObj : (List)destination$iv$iv) {
         Class type = (Class)_typeObj;
         String var30 = type.getName();
         Intrinsics.checkNotNullExpressionValue(var30, "getName(...)");
         String entry = StringsKt.replace(var30, '.', '/', false) + ".class";
         Path destination = path.resolve(entry);
         try {
            Files.createDirectories(destination.getParent());
            try (InputStream input = type.getResourceAsStream("/" + entry)) {
               if (input == null) {
                  String var29 = "Restart helper class is unavailable";
                  throw new IllegalStateException(var29.toString());
               }
               Files.copy(input, destination);
            }
         } catch (java.io.IOException e) {
            throw new java.io.UncheckedIOException(e);
         }
      }

      Intrinsics.checkNotNull(path);
      return path;
   }

   private final void preserveNatives(List<String> command, Path directory, Path root) {
      HashMap copied = new HashMap();
      long total = 0L;
      int count = 0;
      int boundary = JavaRestartArguments.launcherTargetIndex(command);

      for (int index = 1; index < boundary; index++) {
         String[] $this$map$iv = new String[]{"-Djava.library.path=", "-Dorg.lwjgl.librarypath="};
         Iterable $this$firstOrNull$iv = CollectionsKt.listOf($this$map$iv);
         int $i$f$firstOrNull = 0;
         Iterator $this$mapTo$iv$iv = $this$firstOrNull$iv.iterator();

         Object var10000;
         while (true) {
            if (!$this$mapTo$iv$iv.hasNext()) {
               var10000 = null;
               break;
            }

            Object element$iv = $this$mapTo$iv$iv.next();
            String it = (String)element$iv;
            int $i$a$_firstOrNull_ClientRamWarning$preserveNatives$prefix$1 = 0;
            if (StringsKt.startsWith((String)command.get(index), it, false)) {
               var10000 = element$iv;
               break;
            }
         }

         var10000 = (String)var10000;
         if ((String)var10000 != null) {
            String prefix = (String)var10000;
            var10000 = ((String)command.get(index)).substring(prefix.length());
            Intrinsics.checkNotNullExpressionValue(var10000, "substring(...)");
            var10000 = (CharSequence)var10000;
            char[] var38 = new char[]{File.pathSeparatorChar};
            Iterable $this$map$ivx = StringsKt.split((CharSequence)var10000, var38, false, 0);
            $i$f$firstOrNull = 0;
            var destination$iv$iv = new ArrayList(CollectionsKt.collectionSizeOrDefault($this$map$ivx, 10));
            int $i$f$mapTo = 0;

            for (Object item$iv$iv : $this$map$ivx) {
               String value = (String)item$iv$iv;
               int $i$a$_map_ClientRamWarning$preserveNatives$paths$1 = 0;
               Path source = directory.resolve(value).toAbsolutePath().normalize();
               if (!Files.isDirectory(source)) {
                  var10000 = value;
               } else {
                  var10000 = (Path)copied.get(source);
                  if (var10000 != null) {
                     Path it = (Path)var10000;
                     int $i$a$_let_ClientRamWarning$preserveNatives$paths$1$1 = 0;
                     var10000 = it.toString();
                  } else {
                     List var49;
                     try (Stream<Path> stream = Files.walk(source, 4)) {
                        var49 = stream.filter(_a0 -> ClientRamWarning.preserveNatives$lambda$31$lambda$24$lambda$22(_a0)).limit(257L).toList();
                     } catch (java.io.IOException e) {
                        throw new java.io.UncheckedIOException(e);
                     }

                     Intrinsics.checkNotNull(var49);
                     var var53 = var49;
                     boolean var44 = false;
                     boolean var69;
                     if (var53 instanceof Collection && ((Collection)var53).isEmpty()) {
                        var69 = true;
                     } else {
                        Iterator var50 = var53.iterator();

                        while (true) {
                           if (!var50.hasNext()) {
                              var69 = true;
                              break;
                           }

                           Object element$iv = var50.next();
                           Path it = (Path)element$iv;
                           int $i$a$_none_ClientRamWarning$preserveNatives$paths$1$2 = 0;
                           String var27 = it.getFileName().toString();
                           var10000 = Locale.ROOT;
                           Intrinsics.checkNotNullExpressionValue(Locale.ROOT, "ROOT");
                           var10000 = var27.toLowerCase((Locale)var10000);
                           Intrinsics.checkNotNullExpressionValue(var10000, "toLowerCase(...)");
                           String name = (String)var10000;
                           int $i$a$_let_ClientRamWarning$preserveNatives$paths$1$2$1 = 0;
                           if (StringsKt.contains(name, "lwjgl", false)
                              || StringsKt.contains(name, "glfw", false)
                              || StringsKt.contains(name, "openal", false)) {
                              var69 = false;
                              break;
                           }
                        }
                     }

                     if (var69) {
                        var10000 = value;
                     } else {
                        if (var49.size() > 256) {
                           int $i$a$_check_ClientRamWarning$preserveNatives$paths$1$3 = 0;
                           String var47 = "Native library set is too large";
                           throw new IllegalStateException(var47.toString());
                        }

                        Path targetx = root.resolve("natives-" + copied.size());

                        for (Path file : (java.lang.Iterable<Path>)(var49)) {
                           if (++count > 256) {
                              int $i$a$_check_ClientRamWarning$preserveNatives$paths$1$4 = 0;
                              String var60 = "Native library set is too large";
                              throw new IllegalStateException(var60.toString());
                           }

                           try {
                              total += Files.size(file);
                              if (total > 268435456L) {
                                 int $i$a$_check_ClientRamWarning$preserveNatives$paths$1$5 = 0;
                                 String var58 = "Native library set is too large";
                                 throw new IllegalStateException(var58.toString());
                              }

                              Path destination = targetx.resolve(source.relativize(file)).normalize();
                              if (!destination.startsWith(root)) {
                                 int $i$a$_check_ClientRamWarning$preserveNatives$paths$1$6 = 0;
                                 String var62 = "Invalid native library path";
                                 throw new IllegalStateException(var62.toString());
                              }

                              Files.createDirectories(destination.getParent());
                              Files.copy(file, destination);
                           } catch (java.io.IOException e) {
                              throw new java.io.UncheckedIOException(e);
                           }
                        }

                        copied.put(source, targetx);
                        var10000 = targetx.toString();
                     }
                  }
               }

               destination$iv$iv.add(var10000);
            }

            List paths = (List)destination$iv$iv;
            Iterable var10003 = paths;
            String var10004 = File.pathSeparator;
            Intrinsics.checkNotNullExpressionValue(File.pathSeparator, "pathSeparator");
            command.set(index, prefix + CollectionsKt.joinToString(var10003, var10004, "", "", -1, "...", null));
         }
      }
   }

   private static final Integer restart$lambda$9$lambda$4(Process $helper) {
      try {
         return new DataInputStream($helper.getInputStream()).readInt();
      } catch (java.io.IOException e) {
         throw new java.io.UncheckedIOException(e);
      }
   }

   private static final void restart$lambda$9$lambda$6(ClientRamWarning.Attempt $attempt, Minecraft $mc, RamWarningScreen $screen) {
      Intrinsics.checkNotNullParameter($attempt, "$attempt");
      Intrinsics.checkNotNullParameter($screen, "$screen");
      if (!$attempt.getCancelled$superbwarfare().get() && $mc.screen == $screen) {
         $attempt.setCommitted$superbwarfare(true);
         $screen.restarting();
         $mc.stop();
      } else {
         $attempt.cancel();
      }
   }

   private static final void restart$lambda$9$lambda$7(ClientRamWarning.Attempt $attempt) {
      Intrinsics.checkNotNullParameter($attempt, "$attempt");
      RamRestartHelper.cleanup($attempt.getTemporary$superbwarfare());
   }

   private static final void restart$lambda$9$lambda$8(Minecraft $mc, RamWarningScreen $screen) {
      Intrinsics.checkNotNullParameter($screen, "$screen");
      if ($mc.screen == $screen) {
         $screen.failed();
      }
   }

   // $VF: Could not verify finally blocks. A semaphore variable has been added to preserve control flow.
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   private static final void restart$lambda$9(ClientRamWarning.Attempt $attempt, Minecraft $mc, RamWarningScreen $screen) {
      Intrinsics.checkNotNullParameter($attempt, "$attempt");
      Intrinsics.checkNotNullParameter($screen, "$screen");
      Path temporary = null;
      Object plan = null;
      boolean var31 = false /* VF: Semaphore variable */;

      label409: {
         label438: {
            label439: {
               try {
                  var31 = true;
                  Path failure = INSTANCE.currentDirectory();
                  List command = INSTANCE.currentCommand();
                  List expanded = JavaRestartArguments.expandArgFiles(command, failure);
                  List var76 = JavaRestartArguments.with16GiB(expanded);
                  Intrinsics.checkNotNullExpressionValue(var76, "with16GiB(...)");
                  List replacement = CollectionsKt.toMutableList(var76);
                  Set var77 = RamRestartPlan.JAVA_ENVIRONMENT;
                  Intrinsics.checkNotNullExpressionValue(RamRestartPlan.JAVA_ENVIRONMENT, "JAVA_ENVIRONMENT");
                  Iterable environment = var77;
                  int helperClasses = 0;
                  var java = new ArrayList();
                  int helperCommand = 0;
                  int helper = 0;

                  for (Object element$iv$iv$iv : environment) {
                     int $i$a$_forEach_CollectionsKt___CollectionsKt$mapNotNullTo$1$iv$iv = 0;
                     String name = (String)element$iv$iv$iv;
                     int $i$a$_mapNotNull_ClientRamWarning$restart$1$javaEnvironment$1 = 0;
                     String var78 = System.getenv(name);
                     Pair var79;
                     if (var78 != null) {
                        String it = var78;
                        int $i$a$_let_ClientRamWarning$restart$1$javaEnvironment$1$1 = 0;
                        var79 = TuplesKt.to(name, it);
                     } else {
                        var79 = null;
                     }

                     if (var79 != null) {
                        Object it$iv$iv = var79;
                        int $i$a$_let_CollectionsKt___CollectionsKt$mapNotNullTo$1$1$iv$iv = 0;
                        java.add(it$iv$iv);
                     }
                  }

                  Map javaEnvironment = MapsKt.toMap(java);
                  Map environmentx = JavaRestartArguments.sanitizedEnvironment(javaEnvironment);
                  temporary = Files.createTempDirectory("bvp-ram-restart-");
                  $attempt.setTemporary$superbwarfare(temporary);
                  ClientRamWarning var80 = INSTANCE;
                  Intrinsics.checkNotNull(temporary);
                  var80.preserveNatives(replacement, failure, temporary);
                  plan = new RamRestartPlan(ProcessHandle.current().pid(), failure, temporary, replacement, environmentx);
                  ClientRamWarning var81 = INSTANCE;
                  Intrinsics.checkNotNull(temporary);
                  Path helperClassesx = var81.helperClasspath(temporary);
                  String var82 = System.getProperty("os.name");
                  Intrinsics.checkNotNullExpressionValue(var82, "getProperty(...)");
                  String var42 = var82;
                  Locale var83 = Locale.ROOT;
                  Intrinsics.checkNotNullExpressionValue(Locale.ROOT, "ROOT");
                  String var84 = var42.toLowerCase(var83);
                  Intrinsics.checkNotNullExpressionValue(var84, "toLowerCase(...)");
                  boolean windows = StringsKt.contains(var84, "win", false);
                  String var85 = System.getProperty("java.home");
                  String[] var44 = new String[]{"bin", windows ? "javaw.exe" : "java"};
                  Path javax = Path.of(var85, var44);
                  if (!Files.isRegularFile(javax)) {
                     int $i$a$_check_ClientRamWarning$restart$1$1 = 0;
                     String var48 = "Java helper is unavailable";
                     throw new IllegalStateException(var48.toString());
                  }

                  String[] builder = new String[]{
                     javax.toString(),
                     "-Xmx64M",
                     "-Djava.io.tmpdir=" + temporary.getParent(),
                     "-cp",
                     helperClassesx.toString(),
                     RamRestartHelper.class.getName()
                  };
                  List helperCommandx = CollectionsKt.listOf(builder);
                  ProcessBuilder builderx = new ProcessBuilder(windows ? JavaRestartArguments.windowsProcessBuilderArguments(helperCommandx) : helperCommandx)
                     .directory(failure.toFile())
                     .redirectError(Redirect.DISCARD);
                  Set var86 = RamRestartPlan.JAVA_ENVIRONMENT;
                  Intrinsics.checkNotNullExpressionValue(RamRestartPlan.JAVA_ENVIRONMENT, "JAVA_ENVIRONMENT");
                  Iterable var49 = var86;
                  Map var51 = builderx.environment();
                  int $i$f$forEach = 0;

                  for (Object element$iv : var49) {
                     String p0 = (String)element$iv;
                     int $i$a$_forEach_ClientRamWarning$restart$1$2 = 0;
                     var51.remove(p0);
                  }

                  if ($attempt.getCancelled$superbwarfare().get()) {
                     var31 = false;
                     break label409;
                  }

                  Process helperx = builderx.start();
                  $attempt.setHelper$superbwarfare(helperx);
                  var var52 = new DataOutputStream(helperx.getOutputStream());
                  Throwable var55 = null;

                  try {
                     DataOutputStream it = var52;
                     int $i$a$_use_ClientRamWarning$restart$1$3 = 0;
                     ((RamRestartPlan)plan).write(it);
                     Unit var58 = Unit.INSTANCE;
                  } catch (Throwable var36) {
                     var55 = var36;
                     throw var36;
                  } finally {
                     CloseableKt.closeFinally(var52, var55);
                  }

                  Integer acknowledgement = (Integer)CompletableFuture.supplyAsync(() -> ClientRamWarning.restart$lambda$9$lambda$4(helperx)).get(10L, TimeUnit.SECONDS);
                  $i$f$forEach = 1112952914;
                  if (acknowledgement == null || acknowledgement != $i$f$forEach) {
                     int $i$a$_check_ClientRamWarning$restart$1$4 = 0;
                     String var60 = "Restart helper did not acknowledge";
                     throw new IllegalStateException(var60.toString());
                  }

                  ((RamRestartPlan)plan).forgetSensitiveData();
                  if ($attempt.getCancelled$superbwarfare().get()) {
                     $attempt.cancel();
                     var31 = false;
                     break label438;
                  }

                  $mc.execute(() -> ClientRamWarning.restart$lambda$9$lambda$6($attempt, $mc, $screen));
                  var31 = false;
               } catch (Throwable var38) {
                  Process var71 = $attempt.getHelper$superbwarfare();
                  if (var71 != null) {
                     var71.destroy();
                  }

                  var71 = $attempt.getHelper$superbwarfare();
                  if (var71 != null) {
                     CompletableFuture var73 = var71.onExit();
                     if (var73 != null) {
                        var73.thenRun(() -> ClientRamWarning.restart$lambda$9$lambda$7($attempt));
                     }
                  }

                  Mod.LOGGER.warn("BVP memory restart preparation failed ({})", var38.getClass().getSimpleName());
                  $mc.execute(() -> ClientRamWarning.restart$lambda$9$lambda$8($mc, $screen));
                  var31 = false;
                  break label439;
               } finally {
                  if (var31) {
                     RamRestartPlan var10000 = (RamRestartPlan)plan;
                     if ((RamRestartPlan)plan != null) {
                        var10000.forgetSensitiveData();
                     }

                     Process var70 = $attempt.getHelper$superbwarfare();
                     if (var70 != null ? !var70.isAlive() : true) {
                        RamRestartHelper.cleanup(temporary);
                     }
                  }
               }

               ((RamRestartPlan)plan).forgetSensitiveData();
               Process var88 = $attempt.getHelper$superbwarfare();
               if (var88 != null ? !var88.isAlive() : true) {
                  RamRestartHelper.cleanup(temporary);
               }

               return;
            }

            RamRestartPlan var74 = (RamRestartPlan)plan;
            if ((RamRestartPlan)plan != null) {
               var74.forgetSensitiveData();
            }

            Process var75 = $attempt.getHelper$superbwarfare();
            if (var75 != null ? !var75.isAlive() : true) {
               RamRestartHelper.cleanup(temporary);
            }

            return;
         }

         ((RamRestartPlan)plan).forgetSensitiveData();
         Process var89 = $attempt.getHelper$superbwarfare();
         if (var89 != null ? !var89.isAlive() : true) {
            RamRestartHelper.cleanup(temporary);
         }

         return;
      }

      ((RamRestartPlan)plan).forgetSensitiveData();
      Process var90 = $attempt.getHelper$superbwarfare();
      if (var90 != null ? !var90.isAlive() : true) {
         RamRestartHelper.cleanup(temporary);
      }
   }

   private static final IllegalStateException currentCommand$lambda$13() {
      return new IllegalStateException("Original Java executable is unavailable");
   }

   private static final boolean preserveNatives$lambda$31$lambda$24$lambda$22(Path path) {
      LinkOption[] var1 = new LinkOption[]{LinkOption.NOFOLLOW_LINKS};
      if (Files.isRegularFile(path, var1)) {
         String var4 = path.getFileName().toString();
         Locale var10000 = Locale.ROOT;
         Intrinsics.checkNotNullExpressionValue(Locale.ROOT, "ROOT");
         String var5 = var4.toLowerCase(var10000);
         Intrinsics.checkNotNullExpressionValue(var5, "toLowerCase(...)");
         String it = var5;
         int $i$a$_let_ClientRamWarning$preserveNatives$paths$1$files$1$1$1 = 0;
         if (StringsKt.endsWith(it, ".dll", false)
            || StringsKt.endsWith(it, ".so", false)
            || StringsKt.endsWith(it, ".dylib", false)
            || StringsKt.endsWith(it, ".jnilib", false)) {
            return true;
         }
      }

      return false;
   }

   private static final boolean preserveNatives$lambda$31$lambda$24$lambda$23(Function1 $tmp0, Object p0) {
      Intrinsics.checkNotNullParameter($tmp0, "$tmp0");
      return (Boolean)$tmp0.invoke(p0);
   }

      public static final class Attempt {
      @NotNull
      private final AtomicBoolean cancelled = new AtomicBoolean(false);
      @Nullable
      private volatile Process helper;
      @Nullable
      private volatile Path temporary;
      private volatile boolean committed;

      @NotNull
      public final AtomicBoolean getCancelled$superbwarfare() {
         return this.cancelled;
      }

      @Nullable
      public final Process getHelper$superbwarfare() {
         return this.helper;
      }

      public final void setHelper$superbwarfare(@Nullable Process var1) {
         this.helper = var1;
      }

      @Nullable
      public final Path getTemporary$superbwarfare() {
         return this.temporary;
      }

      public final void setTemporary$superbwarfare(@Nullable Path var1) {
         this.temporary = var1;
      }

      public final boolean getCommitted$superbwarfare() {
         return this.committed;
      }

      public final void setCommitted$superbwarfare(boolean var1) {
         this.committed = var1;
      }

      public final void cancel() {
         if (!this.committed) {
            this.cancelled.set(true);
            if (this.helper != null) {
               Process process = this.helper;
               int $i$a$_let_ClientRamWarning$Attempt$cancel$1 = 0;
               process.destroy();
               process.onExit().thenRun(() -> ClientRamWarning.Attempt.cancel$lambda$1$lambda$0(this));
            }
         }
      }

      private static final void cancel$lambda$1$lambda$0(ClientRamWarning.Attempt this$0) {
         Intrinsics.checkNotNullParameter(this$0, "this$0");
         RamRestartHelper.cleanup(this$0.temporary);
      }
   }
}
