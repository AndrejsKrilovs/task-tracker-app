package krilovs.andrejs.app.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "User who can be assigned to a task")
public record AssigneeResponse(
    @Schema(readOnly = true)
    String username,
    @Schema(readOnly = true)
    String name,
    @Schema(readOnly = true)
    String surname) {
}
