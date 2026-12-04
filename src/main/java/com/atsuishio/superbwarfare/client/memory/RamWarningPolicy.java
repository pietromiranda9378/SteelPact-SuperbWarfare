package com.atsuishio.superbwarfare.client.memory;

import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

public final class RamWarningPolicy {
   public static final long GIB = 1073741824L;
   public static final long MINIMUM_HEAP = 8589934592L;
   public static final long RESTART_HEAP = 17179869184L;
   private static final String HIDDEN = "hide_low_memory_warning";

   private RamWarningPolicy() {
   }

   public static boolean shouldWarn(long maximumHeap, boolean hidden, boolean shownThisStartup) {
      return maximumHeap > 0L && maximumHeap < 8589934592L && !hidden && !shownThisStartup;
   }

   public static boolean hidden(Path file) throws IOException {
      if (!Files.exists(file)) {
         return false;
      } else if (Files.size(file) > 4096L) {
         throw new IOException("Invalid startup preference file");
      } else {
         Properties properties = new Properties();
         properties.load(new StringReader(Files.readString(file)));
         return Boolean.parseBoolean(properties.getProperty("hide_low_memory_warning", "false"));
      }
   }

   public static void hide(Path file) throws IOException {
      Files.createDirectories(file.toAbsolutePath().getParent());
      Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
      Files.writeString(temporary, "hide_low_memory_warning=true\n");
      Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
   }
}
