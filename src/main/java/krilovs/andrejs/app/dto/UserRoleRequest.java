package krilovs.andrejs.app.dto;

import jakarta.validation.constraints.NotNull;
import krilovs.andrejs.app.entity.UserRole;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Request to assign a role to a user. Allowed only for product owners")
public record UserRoleRequest(
  @NotNull(message = "User role is required")
  @Schema(
    required = true,
    title = "User role",
    description = "Role to assign. UNKNOWN removes the role (user loses access to tasks)",
    enumeration = {
      "PRODUCT_OWNER",
      "BUSINESS_ANALYST",
      "SCRUM_MASTER",
      "SOFTWARE_DEVELOPER",
      "QA_SPECIALIST",
      "UNKNOWN"
    }
  )
  UserRole role
) {
}
