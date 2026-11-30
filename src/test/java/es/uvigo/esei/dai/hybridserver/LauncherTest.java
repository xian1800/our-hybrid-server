package es.uvigo.esei.dai.hybridserver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LauncherTest {
  @TempDir
  Path temporaryDirectory;

  @Test
  void invalidXmlConfigurationPrintsAnErrorAndReturnsNonzeroStatus() throws Exception {
    final Path configuration = this.temporaryDirectory.resolve("invalid.xml");
    Files.writeString(configuration, "<configuration>");

    final PrintStream originalError = System.err;
    final ByteArrayOutputStream errorOutput = new ByteArrayOutputStream();
    try (PrintStream capturedError = new PrintStream(errorOutput, true, StandardCharsets.UTF_8)) {
      System.setErr(capturedError);

      assertEquals(1, Launcher.run(new String[] {configuration.toString()}));
    } finally {
      System.setErr(originalError);
    }

    assertTrue(errorOutput.toString(StandardCharsets.UTF_8).contains("Invalid XML configuration"));
  }
}
