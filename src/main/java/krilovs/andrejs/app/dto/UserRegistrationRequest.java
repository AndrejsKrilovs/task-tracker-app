package krilovs.andrejs.app.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "User registration request. Request to register in our system")
public record UserRegistrationRequest(
    @PlainText
    @NotNull(message = "Username is required")
    @NotBlank(message = "Username is required")
    @Pattern(
      regexp = "^[A-Za-z0-9_.-]+$",
      message = "Username may contain only letters, digits, '_', '.', '-'"
    )
    @Size(
      min = 4,
      max = 30,
      message = "Username must be between 4 and 30 characters"
    )
    @Schema(
      minLength = 4,
      maxLength = 30,
      required = true,
      title = "Username",
      defaultValue = "username",
      description = "Represents user login"
    )
    String username,

    @PlainText
    @NotNull(message = "Password is required")
    @NotBlank(message = "Password is required")
    @Size(
      min = 8,
      max = 72,
      message = "Password must be between 8 and 72 characters"
    )
    @Schema(
      minLength = 8,
      maxLength = 72,
      required = true,
      writeOnly = true,
      title = "Password",
      defaultValue = "password",
      description = "Represents user password"
    )
    String password) {
}
