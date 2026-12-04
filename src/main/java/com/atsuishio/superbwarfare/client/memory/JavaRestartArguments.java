package com.atsuishio.superbwarfare.client.memory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;

public final class JavaRestartArguments {
   private static final int MAX_TEXT = 4194304;
   private static final int MAX_ARGS = 65536;
   private static final String FAILURE = "The current Java launch could not be safely prepared.";
   private static final Set<String> OPERAND_OPTIONS = Set.of(
      "-cp",
      "-classpath",
      "--class-path",
      "-p",
      "--module-path",
      "--upgrade-module-path",
      "--add-modules",
      "--limit-modules",
      "--add-exports",
      "--add-opens",
      "--add-reads",
      "--patch-module",
      "--enable-native-access",
      "--source",
      "-d",
      "--describe-module"
   );
   private static final Set<String> ENVIRONMENT_OPTIONS = Set.of("JAVA_TOOL_OPTIONS", "JDK_JAVA_OPTIONS", "_JAVA_OPTIONS");

   private JavaRestartArguments() {
   }

   public static List<String> parseWindowsCommandLine(String commandLine) {
      checkText(commandLine);
      List<String> result = new ArrayList<>();
      int i = 0;

      while (i < commandLine.length()) {
         while (i < commandLine.length() && windowsSpace(commandLine.charAt(i))) {
            i++;
         }

         if (i == commandLine.length()) {
            break;
         }

         StringBuilder token = new StringBuilder();
         boolean quoted = false;

         while (true) {
            if (i < commandLine.length()) {
               char c = commandLine.charAt(i);
               if (quoted || !windowsSpace(c)) {
                  int slashes;
                  for (slashes = 0; i < commandLine.length() && commandLine.charAt(i) == '\\'; i++) {
                     slashes++;
                  }

                  if (i < commandLine.length() && commandLine.charAt(i) == '"') {
                     token.append("\\".repeat(slashes / 2));
                     if ((slashes & 1) != 0) {
                        token.append('"');
                     } else if (quoted && i + 1 < commandLine.length() && commandLine.charAt(i + 1) == '"') {
                        token.append('"');
                        i++;
                     } else {
                        quoted = !quoted;
                     }

                     i++;
                     continue;
                  }

                  token.append("\\".repeat(slashes));
                  if (i != commandLine.length()) {
                     c = commandLine.charAt(i);
                     if (quoted || !windowsSpace(c)) {
                        token.append(c);
                        i++;
                        continue;
                     }
                  }
               }
            }

            add(result, token.toString());
            break;
         }
      }

      validateVector(result);
      return List.copyOf(result);
   }

   public static List<String> expandArgFiles(List<String> command, Path cwd) {
      validateVector(command);
      if (cwd == null) {
         throw failure();
      } else {
         List<String> result = new ArrayList<>();
         add(result, command.get(0));
         JavaRestartArguments.ExpansionState state = new JavaRestartArguments.ExpansionState();

         for (int i = 1; i < command.size(); i++) {
            String arg = command.get(i);
            if (!state.application && !state.disabled && arg.startsWith("@") && arg.length() > 1) {
               if (arg.charAt(1) == '@') {
                  appendExpanded(result, arg.substring(1), state);
               } else {
                  for (String expanded : readArgFile(cwd, arg.substring(1))) {
                     appendExpanded(result, expanded, state);
                  }
               }
            } else {
               appendExpanded(result, arg, state);
            }
         }

         launcherTargetIndex(result);
         return List.copyOf(result);
      }
   }

   public static int launcherTargetIndex(List<String> command) {
      validateVector(command);

      for (int i = 1; i < command.size(); i++) {
         String arg = command.get(i);
         if (isTargetSwitch(arg)) {
            if (i + 1 < command.size() && !command.get(i + 1).isEmpty()) {
               return i;
            }

            throw failure();
         }

         if (arg.startsWith("--module=")) {
            if (arg.length() == "--module=".length()) {
               throw failure();
            }

            return i;
         }

         if (!arg.startsWith("-")) {
            if (arg.isEmpty()) {
               throw failure();
            }

            return i;
         }

         if (OPERAND_OPTIONS.contains(arg)) {
            if (++i >= command.size()) {
               throw failure();
            }
         }
      }

      throw failure();
   }

   public static List<String> with16GiB(List<String> command) {
      int boundary = launcherTargetIndex(command);
      List<String> result = new ArrayList<>();
      add(result, command.get(0));

      for (int i = 1; i < boundary; i++) {
         String arg = command.get(i);
         rejectOptionFile(arg);
         if (!isHeapOption(arg)) {
            add(result, arg);
         }

         if (OPERAND_OPTIONS.contains(arg)) {
            add(result, command.get(++i));
         }
      }

      add(result, "-Xmx16G");

      for (int i = boundary; i < command.size(); i++) {
         add(result, command.get(i));
      }

      return List.copyOf(result);
   }

   public static List<String> windowsProcessBuilderArguments(List<String> command) {
      validateVector(command);
      if (command.get(0).indexOf(34) >= 0) {
         throw failure();
      } else {
         boolean legacy = !"false".equalsIgnoreCase(System.getProperty("jdk.lang.Process.allowAmbiguousCommands", "true"));
         List<String> result = new ArrayList<>();
         add(result, command.get(0));

         for (int i = 1; i < command.size(); i++) {
            String arg = command.get(i);
            if (!legacy) {
               if (arg.length() >= 2 && arg.startsWith("\"") && arg.endsWith("\"")) {
                  throw failure();
               }

               add(result, arg);
            } else {
               StringBuilder encoded = new StringBuilder("\"");
               int slashes = 0;

               for (int j = 0; j < arg.length(); j++) {
                  char c = arg.charAt(j);
                  if (c == '\\') {
                     slashes++;
                  } else {
                     encoded.append("\\".repeat(c == '"' ? slashes * 2 + 1 : slashes));
                     slashes = 0;
                     encoded.append(c);
                  }
               }

               encoded.append("\\".repeat(slashes * 2)).append('"');
               add(result, encoded.toString());
            }
         }

         return List.copyOf(result);
      }
   }

   public static Map<String, String> sanitizedEnvironment(Map<String, String> supplied) {
      if (supplied == null) {
         throw failure();
      } else {
         Map<String, String> result = new LinkedHashMap<>();

         for (Entry<String, String> entry : supplied.entrySet()) {
            String name = canonicalEnvironmentName(entry.getKey());
            if (name != null && entry.getValue() != null && !entry.getValue().isBlank()) {
               if (result.containsKey(name)) {
                  throw failure();
               }

               String text = entry.getValue();
               List<JavaRestartArguments.EnvironmentToken> tokens = environmentTokens(text);
               StringBuilder kept = new StringBuilder();
               boolean operand = false;

               for (JavaRestartArguments.EnvironmentToken token : tokens) {
                  if (!operand) {
                     rejectOptionFile(token.value);
                     if (name.equals("JDK_JAVA_OPTIONS") && (token.value.startsWith("@") || token.value.equals("--disable-@files"))) {
                        throw failure();
                     }

                     if (isHeapOption(token.value)) {
                        continue;
                     }
                  }

                  if (kept.length() != 0) {
                     kept.append(' ');
                  }

                  kept.append(text, token.start, token.end);
                  operand = !operand && name.equals("JDK_JAVA_OPTIONS") && OPERAND_OPTIONS.contains(token.value);
               }

               if (operand) {
                  throw failure();
               }

               if (kept.length() != 0) {
                  result.put(name, kept.toString());
               }
            }
         }

         return Map.copyOf(result);
      }
   }

   private static void appendExpanded(List<String> result, String arg, JavaRestartArguments.ExpansionState state) {
      state.characters = state.characters + arg.length();
      if (state.characters > 4194304L) {
         throw failure();
      } else {
         boolean protect = !state.application && !state.disabled && arg.startsWith("@") && arg.length() > 1;
         add(result, protect ? "@" + arg : arg);
         if (!state.application) {
            if (arg.equals("--disable-@files")) {
               state.disabled = true;
            }

            if (state.operand) {
               state.operand = false;
            } else {
               if (state.targetOperand) {
                  state.targetOperand = false;
                  state.application = true;
               } else if (isTargetSwitch(arg)) {
                  state.targetOperand = true;
               } else if (arg.startsWith("--module=") || !arg.startsWith("-")) {
                  state.application = true;
               } else if (OPERAND_OPTIONS.contains(arg)) {
                  state.operand = true;
               }
            }
         }
      }
   }

   private static List<String> readArgFile(Path cwd, String fileName) {
      try {
         Path file = cwd.resolve(fileName);
         if (Files.isRegularFile(file) && Files.size(file) <= 4194304L) {
            byte[] bytes;
            try (InputStream input = Files.newInputStream(file)) {
               bytes = input.readNBytes(4194305);
            }

            if (bytes.length > 4194304) {
               throw failure();
            } else {
               Charset nativeCharset = Charset.forName(System.getProperty("sun.jnu.encoding", Charset.defaultCharset().name()));
               String text = nativeCharset.newDecoder()
                  .onMalformedInput(CodingErrorAction.REPORT)
                  .onUnmappableCharacter(CodingErrorAction.REPORT)
                  .decode(ByteBuffer.wrap(bytes))
                  .toString();
               return argFileTokens(text);
            }
         } else {
            throw failure();
         }
      } catch (SecurityException | IllegalArgumentException | IOException var9) {
         throw failure();
      }
   }

   private static List<String> argFileTokens(String text) {
      checkText(text);
      List<String> result = new ArrayList<>();
      StringBuilder token = new StringBuilder();
      StringBuilder segment = new StringBuilder();
      char quote = 0;
      boolean active = false;
      boolean comment = false;
      boolean skipLeading = false;

      for (int i = 0; i < text.length(); i++) {
         char c = text.charAt(i);
         if (comment) {
            if (c == '\r' || c == '\n') {
               comment = false;
               active = false;
            }
         } else {
            if (skipLeading) {
               if (fileSpace(c)) {
                  continue;
               }

               skipLeading = false;
            }

            if (active || !fileSpace(c)) {
               active = true;
               if (quote != 0 && c == '\\') {
                  token.append((CharSequence)segment);
                  segment.setLength(0);
                  if (++i == text.length()) {
                     break;
                  }

                  c = text.charAt(i);
                  if (c != '\r' && c != '\n') {
                     token.append(switch (c) {
                        case 'f' -> '\f';
                        case 'n' -> '\n';
                        case 'r' -> '\r';
                        case 't' -> '\t';
                        default -> c;
                     });
                  } else {
                     skipLeading = true;
                  }
               } else if (c != '\r' && c != '\n' && (quote != 0 || !fileSpace(c))) {
                  if (quote == 0 && c == '#') {
                     segment.setLength(0);
                     comment = true;
                  } else if ((c == '"' || c == '\'') && (quote == 0 || quote == c)) {
                     token.append((CharSequence)segment);
                     segment.setLength(0);
                     quote = quote == 0 ? c : 0;
                  } else {
                     segment.append(c);
                  }
               } else {
                  token.append((CharSequence)segment);
                  add(result, token.toString());
                  token.setLength(0);
                  segment.setLength(0);
                  quote = 0;
                  active = false;
               }
            }
         }
      }

      if (!comment && active) {
         token.append((CharSequence)segment);
         if (token.length() != 0) {
            add(result, token.toString());
         }
      }

      return result;
   }

   private static List<JavaRestartArguments.EnvironmentToken> environmentTokens(String text) {
      checkText(text);
      List<JavaRestartArguments.EnvironmentToken> tokens = new ArrayList<>();
      int i = 0;

      label58:
      while (i < text.length()) {
         while (i < text.length() && environmentSpace(text.charAt(i))) {
            i++;
         }

         if (i == text.length()) {
            break;
         }

         int start = i;
         StringBuilder value = new StringBuilder();

         while (i < text.length() && !environmentSpace(text.charAt(i))) {
            char c = text.charAt(i++);
            if (c != '\'' && c != '"') {
               value.append(c);
               continue;
            }

            while (i < text.length() && text.charAt(i) != c) {
               value.append(text.charAt(i++));
            }

            if (i == text.length()) {
               throw failure();
            }

            i++;
            continue;

            if (tokens.size() == 65536) {
               throw failure();
            }

            tokens.add(new JavaRestartArguments.EnvironmentToken(start, i, value.toString()));
            continue label58;
         }
         break;
      }

      return tokens;
   }

   private static boolean isHeapOption(String arg) {
      return arg.startsWith("-Xmx") || arg.startsWith("-Xms") || arg.startsWith("-XX:MaxHeapSize=") || arg.startsWith("-XX:InitialHeapSize=");
   }

   private static void rejectOptionFile(String arg) {
      if (arg.startsWith("-XX:VMOptionsFile=") || arg.startsWith("-XX:Flags=")) {
         throw failure();
      }
   }

   private static boolean isTargetSwitch(String arg) {
      return arg.equals("-jar") || arg.equals("-m") || arg.equals("--module");
   }

   private static String canonicalEnvironmentName(String name) {
      if (name != null) {
         for (String candidate : ENVIRONMENT_OPTIONS) {
            if (candidate.equalsIgnoreCase(name)) {
               return candidate;
            }
         }
      }

      return null;
   }

   private static void validateVector(List<String> args) {
      if (args != null && !args.isEmpty() && args.size() <= 65536) {
         long length = 0L;

         for (String arg : args) {
            checkText(arg);
            length += arg.length();
            if (length > 4194304L) {
               throw failure();
            }
         }

         if (args.get(0).isBlank()) {
            throw failure();
         }
      } else {
         throw failure();
      }
   }

   private static void checkText(String text) {
      if (text == null || text.length() > 4194304 || text.indexOf(0) >= 0) {
         throw failure();
      }
   }

   private static void add(List<String> target, String value) {
      if (target.size() == 65536) {
         throw failure();
      } else {
         target.add(value);
      }
   }

   private static boolean windowsSpace(char c) {
      return c == ' ' || c == '\t';
   }

   private static boolean fileSpace(char c) {
      return windowsSpace(c) || c == '\n' || c == '\r' || c == '\f';
   }

   private static boolean environmentSpace(char c) {
      return fileSpace(c) || c == 11;
   }

   private static IllegalArgumentException failure() {
      return new IllegalArgumentException("The current Java launch could not be safely prepared.");
   }

   private static final class EnvironmentToken {
      final int start;
      final int end;
      final String value;

      EnvironmentToken(int start, int end, String value) {
         this.start = start;
         this.end = end;
         this.value = value;
      }
   }

   private static final class ExpansionState {
      long characters;
      boolean application;
      boolean disabled;
      boolean operand;
      boolean targetOperand;
   }
}
