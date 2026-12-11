package krilovs.andrejs.app.entity;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Entity
@Table(name = "user_table")
@AttributeOverrides(
  {
      @AttributeOverride(
        name = "createdAt",
        column = @Column(name = "ut_created_at")
      ),
      @AttributeOverride(
        name = "updatedAt",
        column = @Column(name = "ut_updated_at")
      ),
      @AttributeOverride(
        name = "version",
        column = @Column(name = "ut_version")
      )}
)
@ToString(exclude = {"password"})
@FieldDefaults(level = AccessLevel.PRIVATE)
public class User extends BaseEntity {
  @Id
  @Column(name = "ut_username")
  String username;

  @Column(name = "ut_password")
  String password;

  @Column(name = "ut_email")
  String email;

  @Column(name = "ut_role")
  @Enumerated(EnumType.STRING)
  UserRole role;

  @Column(name = "ut_name")
  String name;

  @Column(name = "ut_surname")
  String surname;
}
