package com.atsuishio.superbwarfare.client.memory;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.lang.ProcessBuilder.Redirect;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;
import javax.swing.JOptionPane;

public final class RamRestartHelper {
   private RamRestartHelper() {
   }

   public static void main(String[] ignored) {
      RamRestartPlan plan = null;
      Path root = null;
      boolean oldExited = false;

      try {
         plan = RamRestartPlan.read(new DataInputStream(System.in));
         root = plan.temporaryRoot();
         if (!Files.isRegularFile(Path.of(plan.command().get(0))) || !Files.isDirectory(plan.directory())) {
            throw new IllegalStateException("Restart inputs are unavailable");
         }

         ArrayList<String> arguments = new ArrayList<>(plan.command());
         if (System.getProperty("os.name").toLowerCase(Locale.ROOT).contains("win")) {
            arguments = new ArrayList<>(JavaRestartArguments.windowsProcessBuilderArguments(arguments));
            if (arguments.stream().mapToLong(s -> s.length() + 1L).sum() > 32760L) {
               throw new IllegalStateException("Restart command exceeds the Windows limit");
            }
         }

         ProcessBuilder builder = new ProcessBuilder(arguments)
            .directory(plan.directory().toFile())
            .redirectOutput(Redirect.DISCARD)
            .redirectError(Redirect.DISCARD);
         RamRestartPlan.JAVA_ENVIRONMENT.forEach(builder.environment()::remove);
         builder.environment().putAll(plan.environment());
         DataOutputStream output = new DataOutputStream(System.out);
         output.writeInt(1112952914);
         output.flush();
         Optional<ProcessHandle> old = ProcessHandle.of(plan.parentPid());
         if (old.isPresent()) {
            old.get().onExit().get(10L, TimeUnit.MINUTES);
         }

         oldExited = true;
         Process game = null;

         for (int attempt = 0; attempt < 20; attempt++) {
            try {
               game = builder.start();
               break;
            } catch (IOException var15) {
               Thread.sleep(250L);
            }
         }

         if (game == null) {
            throw new IllegalStateException("Restart did not start");
         }

         plan.forgetSensitiveData();
         builder.command().clear();
         builder.environment().keySet().removeAll(RamRestartPlan.JAVA_ENVIRONMENT);
         long started = System.nanoTime();
         if (game.onExit().get().exitValue() != 0 && System.nanoTime() - started < TimeUnit.MINUTES.toNanos(2L)) {
            reportFailure();
         }
      } catch (Throwable var16) {
         if (plan != null) {
            plan.forgetSensitiveData();
         }

         if (oldExited) {
            reportFailure();
         }
      } finally {
         cleanup(root);
      }
   }

   public static void cleanup(Path root) {
      if (root != null) {
         Path absolute = root.toAbsolutePath().normalize();
         if (absolute.getFileName() != null && absolute.getFileName().toString().startsWith("bvp-ram-restart-")) {
            try {
               Path expectedParent = Path.of(System.getProperty("java.io.tmpdir")).toAbsolutePath().normalize().toRealPath();
               if (!Files.exists(absolute)
                  || !absolute.getParent().toRealPath().equals(expectedParent)
                  || !absolute.toRealPath().getParent().equals(expectedParent)
                  || Files.isSymbolicLink(absolute)) {
                  return;
               }
            } catch (SecurityException | IOException var10) {
               return;
            }

            try (Stream<Path> paths = Files.walk(absolute)) {
               for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) {
                  if (path.toAbsolutePath().normalize().startsWith(absolute)) {
                     try {
                        Files.deleteIfExists(path);
                     } catch (IOException var7) {
                        path.toFile().deleteOnExit();
                     }
                  }
               }
            } catch (IOException var9) {
            }
         }
      }
   }

   private static void reportFailure() {
      try {
         JOptionPane.showMessageDialog(
            null, "Minecraft could not restart with 16GB. Open the modpack from your launcher to try again.", "Bert’s Vehicle Pack", 0
         );
      } catch (Throwable var1) {
      }
   }
}
