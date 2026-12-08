package krilovs.andrejs.app.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import krilovs.andrejs.app.entity.UserRole;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "User response. User response for register in our system")
public record UserResponse(
    @Schema(readOnly = true, title = "Username", description = "Represents user login")
        String username,
    @Schema(readOnly = true, title = "Email", description = "Represents user email") String email,
    @Schema(
            readOnly = true,
            nullable = true,
            title = "User role",
            description = "User role; null until a product owner assigns it")
        UserRole role,
    @Schema(readOnly = true, title = "First Name", description = "Users first name") String name,
    @Schema(readOnly = true, title = "Last Name", description = "Users last name") String surname,
    @Schema(
            readOnly = true,
            title = "Date when user is created",
            description = "Date when user is created")
        Instant createdAt,
    @Schema(
            readOnly = true,
            title = "Date when user last logged in",
            description = "Date when user last logged in")
        Instant lastLoginAt) {}
