package krilovs.andrejs.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "New task; status is always READY_FOR_DEVELOPMENT, author is the current user")
public record TaskCreateRequest(
    @NotBlank(message = "Title is required")
    @PlainText
    @Size(
      max = 100,
      message = "Title must be at most 100 characters"
    )
    @Schema(
      required = true,
      maxLength = 100,
      title = "Title",
      description = "Task title"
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
      title = "Description",
      description = "Details"
    )
    String description,
    @PlainText
    @Schema(
      nullable = true,
      title = "Assigned to",
      description = "Username; empty = unassigned"
    )
    String assignedTo) {
}
