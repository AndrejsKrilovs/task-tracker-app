package krilovs.andrejs.app.repository;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import krilovs.andrejs.app.entity.Task;
import krilovs.andrejs.app.entity.TaskStatus;
import krilovs.andrejs.app.entity.User;

@RequestScoped
public class TaskRepository {
  @Inject EntityManager entityManager;

  public void persist(Task task, String createdBy, String assignedTo) {
    task.setCreatedBy(entityManager.getReference(User.class, createdBy));
    if (assignedTo != null) {
      task.setAssignedTo(entityManager.getReference(User.class, assignedTo));
    }
    entityManager.persist(task);
    entityManager.flush();
  }

  /**
   * Один UPDATE без чтения задачи: только если она всё ещё в статусе from. Ключи changes - поля
   * задачи, null не обновляется; assignedTo - username исполнителя.
   */
  public int update(Long id, TaskStatus from, Map<String, Object> changes) {
    var cb = entityManager.getCriteriaBuilder();
    var update = cb.createCriteriaUpdate(Task.class);
    var task = update.from(Task.class);
    changes.forEach((field, value) -> {
      if (value == null) return;
      update.set(
          field,
          field.equals("assignedTo") ? entityManager.getReference(User.class, value) : value);
    });
    update.set("updatedAt", Instant.now());
    update.set(task.<Long>get("version"), cb.sum(task.get("version"), 1L));
    update.where(cb.equal(task.get("id"), id), cb.equal(task.get("status"), from));
    return entityManager.createStatement(update).execute();
  }

  public List<Task> findByStatus(TaskStatus status, int offset, int limit) {
    return entityManager
        .createQuery(
            """
            from Task t join fetch t.createdBy left join fetch t.assignedTo
            where t.status = :status order by t.createdAt desc
            """,
            Task.class)
        .setParameter("status", status)
        .setFirstResult(offset)
        .setMaxResults(limit)
        .getResultList();
  }

  public long countByStatus(TaskStatus status) {
    return entityManager
        .createQuery("select count(t) from Task t where t.status = :status", Long.class)
        .setParameter("status", status)
        .getSingleResult();
  }
}
