package krilovs.andrejs.app.repository;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import krilovs.andrejs.app.entity.Task;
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
}
