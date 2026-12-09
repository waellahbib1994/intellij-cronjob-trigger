package io.github.waellahbib1994.kubernetes.cronjobtrigger;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

final class TriggerRequest {
  private final String kubectl;
  private final String config;
  private final String context;
  private final String namespace;
  private final String cronJob;
  private final String job;

  TriggerRequest(String kubectl, String config, String context, String namespace, String cronJob) {
    this.kubectl = required(kubectl, "kubectl path");
    this.config = required(config, "kubeconfig path");
    this.context = required(context, "context");
    this.namespace = required(namespace, "namespace");
    this.cronJob = required(cronJob, "CronJob name");
    this.job = this.cronJob + "-" + UUID.randomUUID().toString().replace("-", "").substring(0, 10);
    if (this.job.length() > 63) {
      throw new IllegalArgumentException("The generated Job name exceeds 63 characters. "
          + "The CronJob name must be at most 52 characters to include the random suffix.");
    }
  }

  private static String required(String value, String label) {
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException("Missing " + label);
    }
    return value;
  }

  List<String> command() {
    List<String> args = new ArrayList<>();
    args.add(kubectl);
    args.add("--kubeconfig");
    args.add(config);
    args.add("--context");
    args.add(context);
    args.add("--namespace");
    args.add(namespace);
    args.add("create");
    args.add("job");
    args.add("--from=cronjob/" + cronJob);
    args.add(job);
    return List.copyOf(args);
  }

  String description() {
    return "Cluster context: " + context + "\nNamespace: " + namespace
        + "\nCronJob: " + cronJob + "\nNew Job: " + job
        + "\n\nA manual Job can overlap with scheduled runs. Continue?";
  }

  String jobName() {
    return job;
  }
}
