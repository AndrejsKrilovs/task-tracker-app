package krilovs.andrejs.app.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

/**
 * Изменённые поля: отсутствующее (null) не меняется, пустая строка очищает значение. Роль строкой, чтобы отличать «не
 * прислали» от «снять роль».
 */
@Schema(description = "Only changed fields; absent field is kept, blank value clears it")
public record UserUpdateRequest(
    @Pattern(
      regexp = "^(PRODUCT_OWNER|BUSINESS_ANALYST|SCRUM_MASTER|SOFTWARE_DEVELOPER|QA_SPECIALIST)?$",
      message = "Invalid role"
    )
    @Schema(
      nullable = true,
      title = "User role",
      description = "Only product owner, business analyst and scrum master can change it; blank removes" + " the role"
    )
    String role,
    @Email(message = "Invalid email format")
    @Size(
      max = 100,
      message = "Email must be at most 100 characters"
    )
    @Schema(
      nullable = true,
      maxLength = 100,
      title = "Email",
      description = "User email"
    )
    String email,
    @Pattern(
      regexp = "^[\\p{L} .'-]*$",
      message = "Name may contain only letters, spaces, '.', '-'"
    )
    @Size(
      max = 50,
      message = "Name must be at most 50 characters"
    )
    @Schema(
      nullable = true,
      maxLength = 50,
      title = "First Name",
      description = "First name"
    )
    String name,
    @Pattern(
      regexp = "^[\\p{L} .'-]*$",
      message = "Surname may contain only letters, spaces, '.', '-'"
    )
    @Size(
      max = 50,
      message = "Surname must be at most 50 characters"
    )
    @Schema(
      nullable = true,
      maxLength = 50,
      title = "Last Name",
      description = "Last name"
    )
    String surname) {
}
