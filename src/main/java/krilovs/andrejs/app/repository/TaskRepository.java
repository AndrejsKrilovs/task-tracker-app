package krilovs.andrejs.app.repository;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import java.util.List;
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
