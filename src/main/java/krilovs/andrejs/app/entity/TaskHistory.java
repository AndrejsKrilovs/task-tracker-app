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
@Table(name = "task_history_table")
@AttributeOverrides(
  {
      @AttributeOverride(
        name = "createdAt",
        column = @Column(name = "tht_created_at")
      ),
      @AttributeOverride(
        name = "updatedAt",
        column = @Column(name = "tht_updated_at")
      ),
      @AttributeOverride(
        name = "version",
        column = @Column(name = "tht_version")
      )}
)
@ToString(exclude = {"changedBy", "task"})
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TaskHistory extends BaseEntity {
  @Id
  @Column(name = "tht_id")
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  Long id;

  @Column(name = "tht_title_from")
  String titleFrom;

  @Column(name = "tht_title_to")
  String titleTo;

  @Column(name = "tht_description_from")
  String descriptionFrom;

  @Column(name = "tht_description_to")
  String descriptionTo;

  @Column(name = "tht_status_from")
  @Enumerated(EnumType.STRING)
  TaskStatus statusFrom;

  @Column(name = "tht_status_to")
  @Enumerated(EnumType.STRING)
  TaskStatus statusTo;

  @JoinColumn(name = "tht_changed_by")
  @ManyToOne(fetch = FetchType.LAZY)
  User changedBy;

  @JoinColumn(name = "tht_task_id")
  @ManyToOne(fetch = FetchType.LAZY)
  Task task;

  @PreUpdate
  @Override
  protected void onUpdate() {
    super.onUpdate();
  }
}
