package krilovs.andrejs.app.entity;

import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Version;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@MappedSuperclass
@FieldDefaults(level = AccessLevel.PRIVATE)
public abstract class BaseEntity {
  Instant createdAt;

  Instant updatedAt;

  @Version Long version;

  @PrePersist
  protected void onCreate() {
    Instant now = Instant.now();
    createdAt = now;
    updatedAt = now;
  }

  /** Не callback: updatedAt обновляют сущности, которым это нужно (у User - только logout). */
  protected void onUpdate() {
    updatedAt = Instant.now();
  }
}
