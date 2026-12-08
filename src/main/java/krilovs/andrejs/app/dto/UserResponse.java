package krilovs.andrejs.app.dto;

import krilovs.andrejs.app.entity.UserRole;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "User response. User response for register in our system")
public record UserResponse(
  @Schema(readOnly = true, title = "Username", description = "Represents user login")
  String username,

  @Schema(readOnly = true, title = "Email", description = "Represents user email")
  String email,

  @Schema(
    readOnly = true,
    nullable = true,
    title = "User role",
    description = "User role; null until a product owner assigns it"
  )
  UserRole role,

  @Schema(readOnly = true, title = "First Name", description = "Users first name")
  String name,

  @Schema(readOnly = true, title = "Last Name", description = "Users last name")
  String surname,

  @Schema(readOnly = true, title = "Date when user is created", description = "Date when user is created")
  Instant createdAt,

  @Schema(readOnly = true, title = "Date when last login", description = "Date when last login")
  Instant updatedAt
) {
}
