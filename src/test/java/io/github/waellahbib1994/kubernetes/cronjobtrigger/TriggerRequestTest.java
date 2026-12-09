package io.github.waellahbib1994.kubernetes.cronjobtrigger;

import java.util.List;
import org.junit.jupiter.api.Test;

final class TriggerRequestTest {
  @Test
  void buildsCommandAndRejectsMissingFields() {
    TriggerRequest request = new TriggerRequest("C:\\Program Files\\kubectl.exe",
        "C:\\config file", "cluster context", "namespace", "my-cron");
    List<String> command = request.command();
    require(command.equals(List.of("C:\\Program Files\\kubectl.exe", "--kubeconfig", "C:\\config file",
        "--context", "cluster context", "--namespace", "namespace", "create", "job",
        "--from=cronjob/my-cron", request.jobName())), "Incorrect command");
    require(request.jobName().matches("my-cron-[a-f0-9]{10}"), "Invalid generated Job name");
    require(request.description().contains("cluster context") && request.description().contains("namespace")
        && request.description().contains("my-cron") && request.description().contains(request.jobName()),
        "Confirmation must identify the target");
    expectFailure(null, "config", "context", "namespace", "my-cron");
    expectFailure("kubectl", "", "context", "namespace", "my-cron");
    expectFailure("kubectl", "config", " ", "namespace", "my-cron");
    expectFailure("kubectl", "config", "context", null, "my-cron");
    expectFailure("kubectl", "config", "context", "namespace", "");
  }

  @Test
  void checksGeneratedNameLength() {
    String cronJob = "a".repeat(52);
    TriggerRequest request = new TriggerRequest("kubectl", "config", "context", "namespace", cronJob);
    require(request.jobName().length() == 63, "Expected a 63-character Job name");
    try {
      new TriggerRequest("kubectl", "config", "context", "namespace", cronJob + "a");
      throw new AssertionError("Expected an overly long Job name to be rejected");
    } catch (IllegalArgumentException expected) {
      require(expected.getMessage().contains("63 characters"), "Expected useful length error");
    }
  }

  private static void expectFailure(String exe, String config, String context, String ns, String cron) {
    try {
      new TriggerRequest(exe, config, context, ns, cron);
      throw new AssertionError("Expected missing field to be rejected");
    } catch (IllegalArgumentException expected) {
      require(expected.getMessage().startsWith("Missing "), "Expected useful error");
    }
  }

  private static void require(boolean value, String message) {
    if (!value) {
      throw new AssertionError(message);
    }
  }
}
