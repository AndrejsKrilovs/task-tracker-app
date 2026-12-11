package krilovs.andrejs.app.repository;

import krilovs.andrejs.app.entity.TaskStatus;

/** Новые значения полей задачи; null значит «не менять». */
public record TaskChanges(TaskStatus status, String updatedBy, String description, String assignedTo, String title) {
}
