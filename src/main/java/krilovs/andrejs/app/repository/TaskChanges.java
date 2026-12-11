package krilovs.andrejs.app.repository;

import krilovs.andrejs.app.entity.TaskStatus;

/**
 * Новые значения полей задачи: null у status, updatedBy и title значит «не менять», у description и assignedTo -
 * «очистить».
 */
public record TaskChanges(TaskStatus status, String updatedBy, String description, String assignedTo, String title) {
}
