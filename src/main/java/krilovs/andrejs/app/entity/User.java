package krilovs.andrejs.app.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "user_table")
@ToString(exclude = {"password", "tasks"})
@FieldDefaults(level = AccessLevel.PRIVATE)
public class User {
  @Id
  @Column(name = "ut_username")
  String username;

  @Column(name = "ut_password")
  String password;

  @Column(name = "ut_email")
  String email;

  @Column(name = "ut_role")
  @Enumerated(value = EnumType.STRING)
  UserRole role;

  @Column(name = "ut_registered")
  LocalDateTime createdAt;

  @Column(name = "ut_last_visit")
  LocalDateTime lastVisitAt;

  // Mirrors fk_task_user ON DELETE CASCADE. Tasks are created via TaskRepository, so only REMOVE is cascaded.
  // Tasks assigned to the user are not owned by it: fk_assign_task_user (ON DELETE SET NULL) is handled by the DB.
  @OneToMany(mappedBy = "user", cascade = CascadeType.REMOVE)
  List<Task> tasks;

  @OneToOne(
    mappedBy = "user",
    orphanRemoval = true,
    cascade = { CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REMOVE }
  )
  Profile profile;
}
