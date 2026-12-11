package krilovs.andrejs.app.repository;

import java.time.Instant;
import java.util.List;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaUpdate;
import jakarta.persistence.metamodel.SingularAttribute;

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

  public int update(TaskVersion expected, TaskChanges changes) {
    var cb = entityManager.getCriteriaBuilder();
    var update = cb.createCriteriaUpdate(Task.class);
    var task = update.from(Task.class);
    setIfPresent(update, Task_.status, changes.status());
    setIfPresent(update, Task_.updatedBy, changes.updatedBy());
    setIfPresent(update, Task_.title, changes.title());
    setNullable(update, Task_.description, changes.description());

    var assignee = changes.assignedTo() == null ? null : entityManager.getReference(User.class, changes.assignedTo());
    setNullable(update, Task_.assignedTo, assignee);

    update.set(Task_.updatedAt, Instant.now());
    update.set(Task_.version, cb.sum(task.get(Task_.version), 1L));
    update.where(
      cb.equal(task.get(Task_.id), expected.id()),
      cb.equal(task.get(Task_.status), expected.status()),
      cb.equal(task.get(Task_.version), expected.version())
    );
    return entityManager.createStatement(update).execute();
  }

  private static <V> void setIfPresent(CriteriaUpdate<Task> update, SingularAttribute<Task, V> attribute, V value) {
    if (value != null) {
      update.set(attribute, value);
    }
  }

  private <V> void setNullable(CriteriaUpdate<Task> update, SingularAttribute<Task, V> attribute, V value) {
    if (value == null) {
      update.set(attribute, entityManager.getCriteriaBuilder().nullLiteral(attribute.getJavaType()));
    }
    else {
      update.set(attribute, value);
    }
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
