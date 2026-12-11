package krilovs.andrejs.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "User login request. Request to login in our system")
public record UserLoginRequest(
    @NotBlank(message = "Username is required")
    @Size(
      max = 30,
      message = "Username must be at most 30 characters"
    )
    @Schema(
      required = true,
      maxLength = 30,
      title = "Username",
      defaultValue = "username",
      description = "Represents user login"
    )
    String username,
    @NotBlank(message = "Password is required")
    @Size(
      max = 72,
      message = "Password must be at most 72 characters"
    )
    @Schema(
      required = true,
      maxLength = 72,
      writeOnly = true,
      title = "Password",
      defaultValue = "password",
      description = "Represents user password"
    )
    String password) {
}
