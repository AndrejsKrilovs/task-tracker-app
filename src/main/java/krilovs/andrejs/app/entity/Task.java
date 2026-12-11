package krilovs.andrejs.app.entity;

import jakarta.persistence.AttributeOverride;
import jakarta.persistence.AttributeOverrides;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.FieldDefaults;

@Getter
@Setter
@Entity
@Table(name = "task_table")
@AttributeOverrides(
  {
      @AttributeOverride(
        name = "createdAt",
        column = @Column(name = "tt_created_at")
      ),
      @AttributeOverride(
        name = "updatedAt",
        column = @Column(name = "tt_updated_at")
      ),
      @AttributeOverride(
        name = "version",
        column = @Column(name = "tt_version")
      )}
)
@FieldDefaults(level = AccessLevel.PRIVATE)
@ToString(exclude = {"createdBy", "assignedTo"})
public class Task extends BaseEntity {
  @Id
  @Column(name = "tt_id")
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  Long id;

  @Column(name = "tt_title")
  String title;

  @Column(name = "tt_description")
  String description;

  @Column(name = "tt_status")
  @Enumerated(EnumType.STRING)
  TaskStatus status;

  @JoinColumn(name = "tt_created_by")
  @ManyToOne(fetch = FetchType.LAZY)
  User createdBy;

  @JoinColumn(name = "tt_assigned_to")
  @ManyToOne(fetch = FetchType.LAZY)
  User assignedTo;

  /** Кто изменил задачу: из этой колонки триггер БД берёт автора записи истории. */
  @Column(name = "tt_updated_by")
  String updatedBy;

  @PreUpdate
  @Override
  protected void onUpdate() {
    super.onUpdate();
  }
}
