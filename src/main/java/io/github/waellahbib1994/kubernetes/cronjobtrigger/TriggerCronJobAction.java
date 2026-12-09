package io.github.waellahbib1994.kubernetes.cronjobtrigger;

import com.intellij.execution.ExecutionException;
import com.intellij.execution.configurations.GeneralCommandLine;
import com.intellij.execution.configurations.PathEnvironmentVariableUtil;
import com.intellij.execution.process.CapturingProcessHandler;
import com.intellij.execution.process.ProcessOutput;
import com.intellij.kubernetes.api.config.Context;
import com.intellij.kubernetes.api.settings.KubernetesApiGlobalSettings;
import com.intellij.kubernetes.view.ui.actions.ActionUtilsKt;
import com.intellij.kubernetes.view.ui.actions.SelectedKubernetesResource;
import com.intellij.openapi.actionSystem.ActionUpdateThread;
import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.progress.ProgressIndicator;
import com.intellij.openapi.progress.Task;
import com.intellij.openapi.project.DumbAwareAction;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.vfs.VirtualFile;
import io.kubernetes.client.openapi.models.V1CronJob;
import io.kubernetes.client.openapi.models.V1ObjectMeta;
import java.io.File;
import java.util.List;
import org.jetbrains.annotations.NotNull;

public final class TriggerCronJobAction extends DumbAwareAction {
  @Override
  public @NotNull ActionUpdateThread getActionUpdateThread() {
    return ActionUpdateThread.EDT;
  }

  @Override
  public void update(@NotNull AnActionEvent event) {
    event.getPresentation().setEnabledAndVisible(selectedCronJob(event) != null);
  }

  @Override
  public void actionPerformed(@NotNull AnActionEvent event) {
    Project project = event.getProject();
    V1CronJob cronJob = selectedCronJob(event);
    Context context = ActionUtilsKt.getKubernetesContext(event.getDataContext());
    if (project == null || cronJob == null || context == null) {
      Messages.showErrorDialog(project, "Unable to identify the selected CronJob and Kubernetes context.", "Trigger CronJob");
      return;
    }

    V1ObjectMeta metadata = cronJob.getMetadata();
    VirtualFile config = context.getKubeConfigFile();
    if (metadata == null || config == null || !config.isInLocalFileSystem()) {
      Messages.showErrorDialog(project, "The selected CronJob or local kubeconfig is unavailable.", "Trigger CronJob");
      return;
    }

    TriggerRequest request;
    try {
      String kubectl = KubectlPath.resolve(
          KubernetesApiGlobalSettings.getInstance().getKubectlPathString(), () -> {
            File executable = PathEnvironmentVariableUtil.findExecutableInPathOnAnyOS("kubectl");
            return executable == null ? null : executable.getAbsolutePath();
          });
      request = new TriggerRequest(kubectl,
          config.getPath(), context.getName(), metadata.getNamespace(), metadata.getName());
    } catch (IllegalArgumentException ex) {
      Messages.showErrorDialog(project, ex.getMessage(), "Trigger CronJob");
      return;
    }

    if (Messages.showYesNoDialog(project, request.description(), "Trigger CronJob",
        "Create Job", "Cancel", Messages.getWarningIcon()) != Messages.YES) {
      return;
    }

    new Task.Backgroundable(project, "Creating kubernetes job", false) {
      @Override
      public void run(@NotNull ProgressIndicator indicator) {
        try {
          GeneralCommandLine command = new GeneralCommandLine(request.command());
          ProcessOutput output = new CapturingProcessHandler(command).runProcess(60_000);
          if (output.isTimeout()) {
            showResult(project, "Timed out. The Job may still have been created; check the cluster before retrying.", true);
          } else if (output.getExitCode() != 0) {
            String details = output.getStderr().isBlank() ? output.getStdout() : output.getStderr();
            showResult(project, "Unable to create the Job (exit code " + output.getExitCode() + "):\n" + details, true);
          } else {
            showResult(project, "Created Job " + request.jobName() + ".\n\n" + output.getStdout(), false);
          }
        } catch (ExecutionException ex) {
          showResult(project, "Could not run kubectl: " + ex.getMessage(), true);
        }
      }
    }.queue();
  }

  private static V1CronJob selectedCronJob(AnActionEvent event) {
    List<SelectedKubernetesResource> resources = ActionUtilsKt.getSelectedKubernetesResources(event);
    if (resources == null || resources.size() != 1 || resources.getFirst().getSelectedAll()) {
      return null;
    }
    Object selected = resources.getFirst().getSelectedValue();
    return selected instanceof V1CronJob cronJob ? cronJob : null;
  }

  private static void showResult(Project project, String message, boolean error) {
    ApplicationManager.getApplication().invokeLater(() -> {
      if (project.isDisposed()) {
        return;
      }
      if (error) {
        Messages.showErrorDialog(project, message, "Trigger CronJob");
      } else {
        Messages.showInfoMessage(project, message, "Trigger CronJob");
      }
    });
  }
}
