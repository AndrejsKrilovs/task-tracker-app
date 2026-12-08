package krilovs.andrejs.app.repository;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import krilovs.andrejs.app.entity.Task;
import krilovs.andrejs.app.entity.TaskStatus;
import krilovs.andrejs.app.entity.User;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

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
    log.info("Persisted task '{}' into database", taskEntity.getTitle());
  }

  public void updateTask(Task taskEntity) {
    var task = entityManager.find(Task.class, taskEntity.getId());
    if (task == null) {
      log.warn("Task with id '{}' not found, nothing to update", taskEntity.getId());
      return;
    }

    // Managed entity: changes are flushed by dirty checking on transaction commit
    if (isNotBlank(taskEntity.getTitle())) {
      task.setTitle(taskEntity.getTitle());
    }
    if (isNotBlank(taskEntity.getDescription())) {
      task.setDescription(taskEntity.getDescription());
    }
    if (taskEntity.getStatus() != null && taskEntity.getStatus() != TaskStatus.UNKNOWN) {
      task.setStatus(taskEntity.getStatus());
    }
    // null username = assignee not provided (keep as is), blank = explicitly unassigned
    if (taskEntity.getAssignedTo() != null && taskEntity.getAssignedTo().getUsername() != null) {
      task.setAssignedTo(toUserReference(taskEntity.getAssignedTo()));
    }
    // Task.user is the author and is never changed on update
    task.setModifiedAt(taskEntity.getModifiedAt());
    log.info("Updated task to {} into database", task);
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
