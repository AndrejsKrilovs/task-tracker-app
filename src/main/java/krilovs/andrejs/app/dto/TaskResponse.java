package krilovs.andrejs.app.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.List;
import krilovs.andrejs.app.entity.TaskStatus;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Task")
public record TaskResponse(
    @Schema(readOnly = true) Long id,
    @Schema(readOnly = true) String title,
    @Schema(readOnly = true) String description,
    @Schema(readOnly = true) TaskStatus status,
    @Schema(readOnly = true) String createdBy,
    @Schema(readOnly = true) AssigneeResponse assignedTo,
    @Schema(readOnly = true) Instant createdAt,
    @Schema(readOnly = true) Instant updatedAt,
    @Schema(readOnly = true, description = "Statuses the current role can move the task to")
        List<TaskStatus> nextStatuses) {}
