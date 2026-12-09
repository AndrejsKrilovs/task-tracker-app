package krilovs.andrejs.app.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "User who can be assigned to a task")
public record AssigneeResponse(
    @Schema(readOnly = true) String username,
    @Schema(readOnly = true) String name,
    @Schema(readOnly = true) String surname) {}
