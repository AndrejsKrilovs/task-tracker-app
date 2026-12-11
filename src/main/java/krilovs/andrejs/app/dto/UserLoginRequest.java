package krilovs.andrejs.app.dto;

import jakarta.validation.constraints.NotBlank;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "User login request. Request to login in our system")
public record UserLoginRequest(
    @NotBlank(message = "Username is required")
        @Schema(
            required = true,
            title = "Username",
            defaultValue = "username",
            description = "Represents user login")
        String username,
    @NotBlank(message = "Password is required")
        @Schema(
            required = true,
            writeOnly = true,
            title = "Password",
            defaultValue = "password",
            description = "Represents user password")
        String password) {}
