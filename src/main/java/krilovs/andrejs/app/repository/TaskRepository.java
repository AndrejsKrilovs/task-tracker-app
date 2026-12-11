package krilovs.andrejs.app.repository;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;

import krilovs.andrejs.app.entity.Task;
import krilovs.andrejs.app.entity.TaskStatus;
import krilovs.andrejs.app.entity.Task_;
import krilovs.andrejs.app.entity.User;

@RequestScoped
public class TaskRepository {
  @Inject
  EntityManager entityManager;

  public void persist(Task task, String createdBy, String assignedTo) {
    task.setCreatedBy(entityManager.getReference(User.class, createdBy));
    if (assignedTo != null) {
      task.setAssignedTo(entityManager.getReference(User.class, assignedTo));
    }
    entityManager.persist(task);
    entityManager.flush();
  }

  public int update(TaskVersion expected, Map<String, Object> changes) {
    var cb = entityManager.getCriteriaBuilder();
    var update = cb.createCriteriaUpdate(Task.class);
    var task = update.from(Task.class);
    changes.keySet().stream().filter(field -> changes.get(field) != null).forEach(field -> {
      var value = changes.get(field);
      update.set(field, field.equals(Task_.ASSIGNED_TO) ? entityManager.getReference(User.class, value) : value);
    });

    update.set(Task_.updatedAt, Instant.now());
    update.set(Task_.version, cb.sum(task.get(Task_.version), 1L));
    update.where(
      cb.equal(task.get(Task_.id), expected.id()),
      cb.equal(task.get(Task_.status), expected.status()),
      cb.equal(task.get(Task_.version), expected.version())
    );
    return entityManager.createStatement(update).execute();
  }

  public List<Task> findByStatus(TaskStatus status, Integer offset, Integer limit) {
    var query = """
      from Task t join fetch t.createdBy left join fetch t.assignedTo
      where t.status = :status order by t.createdAt desc, t.id desc
      """;
    return entityManager.createQuery(query, Task.class)
      .setParameter("status", status)
      .setFirstResult(offset)
      .setMaxResults(limit)
      .getResultList();
  }

  public boolean exists(Long id) {
    return entityManager.createQuery("select count(t) from Task t where t.id = :id", Long.class)
      .setParameter("id", id)
      .getSingleResult() > 0;
  }

  public long countByStatus(TaskStatus status) {
    return entityManager.createQuery("select count(t) from Task t where t.status = :status", Long.class)
      .setParameter("status", status)
      .getSingleResult();
  }
}
