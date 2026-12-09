package io.github.waellahbib1994.kubernetes.cronjobtrigger;

import java.util.function.Supplier;

final class KubectlPath {
  private KubectlPath() {}

  static String resolve(String configured, Supplier<String> discover) {
    if (configured != null && !configured.isBlank()) {
      return configured;
    }
    String found = discover.get();
    if (found == null || found.isBlank()) {
      throw new IllegalArgumentException("kubectl was not found on the IDE's PATH. "
          + "Install kubectl and restart IntelliJ, or configure its path in Kubernetes settings.");
    }
    return found;
  }
}
