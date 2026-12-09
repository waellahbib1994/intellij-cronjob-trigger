package io.github.waellahbib1994.kubernetes.cronjobtrigger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

final class KubectlPathTest {
  @Test
  void prefersConfiguredPathWithoutSearching() {
    assertEquals("configured", KubectlPath.resolve("configured", () -> {
      throw new AssertionError("Should not search PATH");
    }));
  }

  @Test
  void discoversExecutableWhenConfigurationIsMissing() {
    assertEquals("discovered", KubectlPath.resolve(null, () -> "discovered"));
    assertEquals("discovered", KubectlPath.resolve("  ", () -> "discovered"));
  }

  @Test
  void explainsHowToFixMissingExecutable() {
    IllegalArgumentException error =
        assertThrows(IllegalArgumentException.class, () -> KubectlPath.resolve(null, () -> null));
    assertTrue(error.getMessage().contains("PATH"));
    assertTrue(error.getMessage().contains("Kubernetes settings"));
    assertThrows(IllegalArgumentException.class, () -> KubectlPath.resolve("", () -> " "));
  }
}
