package krilovs.andrejs.app.dto;

import java.util.List;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Page of tasks in a status")
public record TaskListResponse(
    @Schema(
      readOnly = true,
      description = "Tasks of the requested page, newest first"
    )
    List<TaskResponse> tasks,
    @Schema(
      readOnly = true,
      description = "Total number of tasks in the status"
    )
    long tasksCount) {
}
