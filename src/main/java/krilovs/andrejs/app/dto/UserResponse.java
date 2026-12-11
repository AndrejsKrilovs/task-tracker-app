package krilovs.andrejs.app.dto;

import java.time.Instant;
import java.util.List;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import com.fasterxml.jackson.annotation.JsonInclude;
import krilovs.andrejs.app.entity.TaskStatus;
import krilovs.andrejs.app.entity.UserRole;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "User response. User response for register in our system")
public record UserResponse(
    @Schema(
      readOnly = true,
      title = "Username",
      description = "Represents user login"
    )
    String username,
    @Schema(
      readOnly = true,
      title = "Email",
      description = "Represents user email"
    )
    String email,
    @Schema(
      readOnly = true,
      nullable = true,
      title = "User role",
      description = "User role; null until a product owner assigns it"
    )
    UserRole role,
    @Schema(
      readOnly = true,
      title = "First Name",
      description = "Users first name"
    )
    String name,
    @Schema(
      readOnly = true,
      title = "Last Name",
      description = "Users last name"
    )
    String surname,
    @Schema(
      readOnly = true,
      title = "Date when user is created",
      description = "Date when user is created"
    )
    Instant createdAt,
    @Schema(
      readOnly = true,
      title = "Date when user last logged in",
      description = "Date when user last logged in"
    )
    Instant lastLoginAt,
    @Schema(
      readOnly = true,
      title = "Available task statuses",
      description = "Task statuses the user role can work with; empty until a role is assigned"
    )
    List<TaskStatus> availableStatuses,
    @Schema(
      readOnly = true,
      title = "Can manage users",
      description = "True when the user role may view and edit all users"
    )
    Boolean canManageUsers,
    @Schema(
      readOnly = true,
      title = "Can create tasks",
      description = "True when the user role may create tasks"
    )
    Boolean canCreateTask,
    @Schema(
      readOnly = true,
      title = "Can delete users",
      description = "True when the user role may delete other users"
    )
    Boolean canDeleteUsers) {
}
