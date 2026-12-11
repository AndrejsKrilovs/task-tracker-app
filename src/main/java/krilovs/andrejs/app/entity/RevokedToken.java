package krilovs.andrejs.app.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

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
