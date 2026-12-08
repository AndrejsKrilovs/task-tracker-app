package krilovs.andrejs.app.repository;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import krilovs.andrejs.app.entity.Task;
import krilovs.andrejs.app.entity.TaskStatus;
import krilovs.andrejs.app.entity.User;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Optional;

@Slf4j
@RequestScoped
public class TaskRepository {
  @Inject
  EntityManager entityManager;

  public void persistTask(Task taskEntity) {
    // Task has no cascade to User: link to existing users by reference instead of transient stubs
    taskEntity.setUser(toUserReference(taskEntity.getUser()));
    taskEntity.setAssignedTo(toUserReference(taskEntity.getAssignedTo()));
    entityManager.persist(taskEntity);
    log.info("Persisted task '{}' into database", taskEntity.getId());
  }

  public Optional<Task> findTaskById(Long id) {
    return id == null ? Optional.empty() : Optional.ofNullable(entityManager.find(Task.class, id));
  }

  /**
   * One UPDATE, no prior SELECT. Title, description and assignee are replaced (null clears description/assignee),
   * status is kept when not provided, version is bumped by hand and must match.
   *
   * @return updated rows: 0 when the task does not exist or the version is outdated
   */
  public int updateTask(TaskUpdate update) {
    var assignee = isNotBlank(update.assignTo()) ? entityManager.getReference(User.class, update.assignTo()) : null;

    return entityManager.createStatement("""
        update Task t set
          t.title = :title,
          t.description = :description,
          t.status = coalesce(:status, t.status),
          t.assignedTo = :assignee,
          t.modifiedAt = :modifiedAt,
          t.version = t.version + 1
        where t.id = :id and t.version = :version
        """)
      .setParameter("title", update.title())
      .setParameter("description", update.description())
      .setParameter("status", update.status())
      .setParameter("assignee", assignee)
      .setParameter("modifiedAt", update.modifiedAt())
      .setParameter("id", update.id())
      .setParameter("version", update.version())
      .execute();
  }

  public List<Task> findTasksByStatus(TaskStatus status, int offset, int limit) {
    var cb = entityManager.getCriteriaBuilder();
    var select = cb.createQuery(Task.class);
    var root = select.from(Task.class);

    var statusParam = cb.parameter(TaskStatus.class, "status");
    select.select(root)
      .where(cb.equal(root.get("status"), statusParam))
      .orderBy(cb.desc(root.get("createdAt")));

    log.info("Finding tasks with status '{}'", status);
    return entityManager.createQuery(select)
      .setParameter("status", status)
      .setFirstResult(offset)
      .setMaxResults(limit)
      .getResultList();
  }

  public long countTasksByStatus(TaskStatus status) {
    var cb = entityManager.getCriteriaBuilder();
    var countQuery = cb.createQuery(Long.class);
    var root = countQuery.from(Task.class);

    countQuery.select(cb.count(root)).where(cb.equal(root.get("status"), status));
    log.info("Getting total count for tasks with status '{}'", status);
    return entityManager.createQuery(countQuery).getSingleResult();
  }

  private User toUserReference(User user) {
    if (user == null || !isNotBlank(user.getUsername())) {
      return null;
    }
    return entityManager.getReference(User.class, user.getUsername());
  }

  private static boolean isNotBlank(String value) {
    return value != null && !value.isBlank();
  }
}
