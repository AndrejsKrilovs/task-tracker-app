package krilovs.andrejs.app.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "User registration request. Request to register in our system")
public record UserRegistrationRequest(
  @NotNull(message = "Username is required")
  @NotBlank(message = "Username is required")
  @Size(min = 4, max = 30, message = "Username must be between 4 and 30 characters")
  @Schema(
    minLength = 4,
    maxLength = 30,
    required = true,
    title = "Username",
    defaultValue = "username",
    description = "Represents user login"
  )
  String username,

  @NotNull(message = "Password is required")
  @NotBlank(message = "Password is required")
  @Size(min = 4, max = 10, message = "Password must be between 4 and 10 characters")
  @Schema(
    minLength = 4,
    maxLength = 10,
    required = true,
    writeOnly = true,
    title = "Password",
    defaultValue = "password",
    description = "Represents user password"
  )
  String password,

  @Email(message = "Invalid email format")
  @Size(max = 100, message = "Email must be at most 100 characters")
  @Schema(
    title = "Email",
    defaultValue = "some@test.email",
    description = "Represents user email"
  )
  String email,

  @Size(max = 50, message = "Name must be at most 50 characters")
  @Schema(maxLength = 50, title = "First Name", description = "Users first name")
  String name,

  @Size(max = 50, message = "Surname must be at most 50 characters")
  @Schema(maxLength = 50, title = "Last Name", description = "Users last name")
  String surname
) {
}
