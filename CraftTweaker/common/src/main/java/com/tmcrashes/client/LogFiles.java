package com.tmcrashes.client;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;
import com.tmcrashes.platform.TmPlatform;

public final class LogFiles {
   static final int MAX_CHARS = 4000000;

   private LogFiles() {
   }

   public static Path latestLog() {
      return TmPlatform.INSTANCE.gameDir().resolve("logs").resolve("latest.log");
   }

   public static Path newestCrashReport() {
      Path dir = TmPlatform.INSTANCE.gameDir().resolve("crash-reports");
      if (!Files.isDirectory(dir)) {
         return null;
      } else {
         try {
            Path var2;
            try (Stream<Path> s = Files.list(dir)) {
               var2 = s.filter(p -> p.getFileName().toString().endsWith(".txt")).max(Comparator.comparingLong(LogFiles::modified)).orElse(null);
            }

            return var2;
         } catch (IOException var6) {
            return null;
         }
      }
   }

   private static long modified(Path p) {
      try {
         return Files.getLastModifiedTime(p).toMillis();
      } catch (IOException var2) {
         return 0L;
      }
   }

   static String read(Path file) throws IOException {
      String text;
      try (InputStream in = Files.newInputStream(file)) {
         text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
      }

      if (text.length() > 4000000) {
         text = "[TmCrashes: log too long, only the last part is copied]\n" + text.substring(text.length() - 4000000);
      }

      return text;
   }
}
