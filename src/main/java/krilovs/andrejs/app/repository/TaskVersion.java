package krilovs.andrejs.app.repository;

import krilovs.andrejs.app.entity.TaskStatus;

/** Задача такой, какой её прочитал клиент: обновление применяется, только если она не изменилась. */
public record TaskVersion(Long id, TaskStatus status, Long version) {
}
