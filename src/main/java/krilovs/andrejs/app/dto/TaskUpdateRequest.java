package krilovs.andrejs.app.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import krilovs.andrejs.app.entity.TaskStatus;

@Schema(description = "New task fields; empty description and assignee clear them, title is kept when absent")
public record TaskUpdateRequest(
    @NotNull(message = "Current status is required")
    @Schema(
      required = true,
      description = "Status the task is in now"
    )
    TaskStatus currentStatus,
    @NotNull(message = "Status is required")
    @Schema(
      required = true,
      description = "Target status; same as current keeps it"
    )
    TaskStatus status,
    @NotNull(message = "Version is required")
    @Schema(
      required = true,
      description = "Version of the task the client read; a task changed since then is rejected with 409"
    )
    Long version,
    @PlainText
    @Size(
      max = 100,
      message = "Title must be at most 100 characters"
    )
    @Schema(
      nullable = true,
      maxLength = 100,
      description = "Applied only for roles that create tasks"
    )
    String title,
    @PlainText
    @Size(
      max = 5000,
      message = "Description must be at most 5000 characters"
    )
    @Schema(
      nullable = true,
      maxLength = 5000,
      description = "Details"
    )
    String description,
    @PlainText
    @Schema(
      nullable = true,
      description = "Username of the assignee"
    )
    String assignedTo) {
}
