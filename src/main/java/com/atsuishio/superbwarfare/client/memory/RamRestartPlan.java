package com.atsuishio.superbwarfare.client.memory;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;

public final class RamRestartPlan {
   public static final int READY = 1112952914;
   private static final int MAX_BYTES = 8388608;
   public static final Set<String> JAVA_ENVIRONMENT = Set.of("JAVA_TOOL_OPTIONS", "_JAVA_OPTIONS", "JDK_JAVA_OPTIONS");
   private final long parentPid;
   private final Path directory;
   private final Path temporaryRoot;
   private final ArrayList<String> command;
   private final LinkedHashMap<String, String> environment;

   public RamRestartPlan(long parentPid, Path directory, Path temporaryRoot, List<String> command, Map<String, String> environment) {
      if (parentPid > 0L
         && !command.isEmpty()
         && command.size() <= 16384
         && !command.stream().anyMatch(s -> s.indexOf(0) >= 0)
         && command.stream().mapToLong(String::length).sum() <= 4194304L
         && !environment.values().stream().anyMatch(s -> s.indexOf(0) >= 0 || s.length() > 1048576)
         && JAVA_ENVIRONMENT.containsAll(environment.keySet())) {
         this.parentPid = parentPid;
         this.directory = directory.toAbsolutePath().normalize();
         this.temporaryRoot = temporaryRoot.toAbsolutePath().normalize();
         this.command = new ArrayList<>(command);
         this.environment = new LinkedHashMap<>(environment);
      } else {
         throw new IllegalArgumentException("Invalid restart plan");
      }
   }

   public long parentPid() {
      return this.parentPid;
   }

   public Path directory() {
      return this.directory;
   }

   public Path temporaryRoot() {
      return this.temporaryRoot;
   }

   public List<String> command() {
      return this.command;
   }

   public Map<String, String> environment() {
      return this.environment;
   }

   public void write(DataOutputStream output) throws IOException {
      output.writeInt(1112952914);
      output.writeLong(this.parentPid);
      writeText(output, this.directory.toString());
      writeText(output, this.temporaryRoot.toString());
      output.writeInt(this.command.size());

      for (String argument : this.command) {
         writeText(output, argument);
      }

      output.writeInt(this.environment.size());

      for (Entry<String, String> entry : this.environment.entrySet()) {
         writeText(output, entry.getKey());
         writeText(output, entry.getValue());
      }

      output.flush();
   }

   public static RamRestartPlan read(DataInputStream input) throws IOException {
      if (input.readInt() != 1112952914) {
         throw new IOException("Invalid restart handshake");
      } else {
         long pid = input.readLong();
         Path directory = Path.of(readText(input));
         Path root = Path.of(readText(input));
         int count = input.readInt();
         if (count >= 1 && count <= 16384) {
            ArrayList<String> command = new ArrayList<>(count);
            long characters = 0L;

            for (int i = 0; i < count; i++) {
               String value = readText(input);
               characters += value.length();
               if (characters > 4194304L) {
                  throw new IOException("Restart plan is too large");
               }

               command.add(value);
            }

            int variables = input.readInt();
            if (variables >= 0 && variables <= JAVA_ENVIRONMENT.size()) {
               LinkedHashMap<String, String> environment = new LinkedHashMap<>();

               for (int i = 0; i < variables; i++) {
                  environment.put(readText(input), readText(input));
               }

               return new RamRestartPlan(pid, directory, root, command, environment);
            } else {
               throw new IOException("Invalid restart environment");
            }
         } else {
            throw new IOException("Invalid restart argument count");
         }
      }
   }

   private static void writeText(DataOutputStream output, String value) throws IOException {
      byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
      if (bytes.length > 1048576) {
         throw new IOException("Restart argument is too large");
      } else {
         output.writeInt(bytes.length);
         output.write(bytes);
      }
   }

   private static String readText(DataInputStream input) throws IOException {
      int size = input.readInt();
      if (size >= 0 && size <= 1048576) {
         byte[] bytes = input.readNBytes(size);
         if (bytes.length != size) {
            throw new IOException("Incomplete restart handshake");
         } else {
            return new String(bytes, StandardCharsets.UTF_8);
         }
      } else {
         throw new IOException("Invalid restart argument length");
      }
   }

   public void forgetSensitiveData() {
      this.command.clear();
      this.environment.clear();
   }

   @Override
   public String toString() {
      return "RamRestartPlan[launch details redacted]";
   }
}
