# Kubernetes CronJob Trigger

An IntelliJ IDEA plugin that adds **Trigger CronJob...** to the Kubernetes resource menu. It creates
a Job from a selected CronJob after showing a confirmation with the cluster context, namespace,
CronJob, and generated Job name.

## Requirements and compatibility

- IntelliJ IDEA 2026.2 (build 262.11879.100 or newer); compatibility is declared through the 2026.2
  release line. Other IDE release lines are not currently declared compatible.
- The bundled Kubernetes plugin, enabled in the IDE.
- `kubectl` available on the IDE's PATH or configured in the Kubernetes settings.
- A local kubeconfig for the selected context; remote and WSL kubeconfigs are not supported.

## Install

Once published, install it from JetBrains Marketplace under **Settings > Plugins > Marketplace**.
Alternatively, install a built ZIP through **Settings > Plugins > gear > Install Plugin from Disk**.
The plugin is installed for the IDE, not just the current project.

## Build and verify

Open `pom.xml` as a Maven project. Build with Maven and JDK 25 or later; the IntelliJ libraries
contain Java 25 bytecode even though the plugin itself targets Java 21.

```shell
mvn clean package
```

The build uses the local IntelliJ installation at `C:\Program Files\IntelliJ IDEA 2026.2.2` by
default (currently IDE 2026.2.4 after an update). If your IDE is elsewhere, pass
`"-Didea.home=C:\path\to\IntelliJ IDEA"` to Maven. The installable ZIP is
`target\cronjob-trigger-1.0.0.zip`.

The plugin uses internal Kubernetes plugin APIs. Verify the ZIP with the standalone
[IntelliJ Plugin Verifier](https://plugins.jetbrains.com/docs/intellij/verifying-plugin-compatibility.html)
and test in the IDE before publishing or expanding the compatible build range.

## Publishing

Build and verify the ZIP, then upload it through your
[JetBrains Marketplace account](https://plugins.jetbrains.com/). Complete the publisher and plugin
listing details and wait for JetBrains' review. Increase the Maven project version and update
`change-notes` in `plugin.xml` for each release. The plugin descriptor's version is filled from
the Maven version during packaging.

## Usage and safety

Right-click a single CronJob in **Services** and choose **Trigger CronJob...**. The plugin invokes
`kubectl` with the selected context and local kubeconfig. Creating the Job requires Kubernetes
permission to create Jobs.

Generated Job names use `<cron-job-name>-<random-string>`, for example `my-cron-a3d7598176`. The
10-character random suffix makes collisions unlikely but does not guarantee uniqueness. CronJob
names must be at most 52 characters so the generated Job name fits Kubernetes' 63-character limit.
A manually created Job may overlap with a scheduled run regardless of the CronJob concurrency
policy. If the command times out, check whether the Job exists before retrying.

## License and support

Released under the MIT License. For support, visit
[Wael's GitHub profile](https://github.com/waellahbib1994).
