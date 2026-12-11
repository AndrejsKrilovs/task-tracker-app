package krilovs.andrejs.app.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

/** Отозванный токен: хранится до момента, когда он и так истечёт. */
@Getter
@Setter
@Entity
@Table(name = "revoked_token_table")
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RevokedToken {
  @Id
  @Column(name = "rt_jti")
  String jti;

  @Column(name = "rt_expires_at")
  Instant expiresAt;
}
