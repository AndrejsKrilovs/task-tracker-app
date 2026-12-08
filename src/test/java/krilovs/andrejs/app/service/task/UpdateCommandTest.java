package krilovs.andrejs.app.service.task;

import jakarta.persistence.OptimisticLockException;
import jakarta.ws.rs.BadRequestException;
import krilovs.andrejs.app.dto.CreateUpdateTaskRequest;
import krilovs.andrejs.app.dto.TaskResponse;
import krilovs.andrejs.app.entity.Task;
import krilovs.andrejs.app.entity.TaskStatus;
import krilovs.andrejs.app.repository.TaskRepository;
import krilovs.andrejs.app.repository.TaskUpdate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UpdateCommandTest {
  @InjectMocks
  UpdateCommand updateCommand;

  @Mock
  TaskRepository taskRepository;

  private CreateUpdateTaskRequest request(TaskStatus status, Long version) {
    return new CreateUpdateTaskRequest(1L, "Updated task", "desc", status, "username", "bob", version);
  }

  @Test
  void shouldUpdateWithSingleStatementAndNoSelect() {
    when(taskRepository.updateTask(any())).thenReturn(1);

    TaskResponse response = updateCommand.execute(request(TaskStatus.CODE_REVIEW, 3L));

    assertEquals(1L, response.id());
    assertEquals("Updated task", response.title());
    assertEquals(TaskStatus.CODE_REVIEW, response.status());
    assertEquals("bob", response.assignTo());
    assertEquals(4L, response.version());
    assertNotNull(response.modifiedAt());
    verify(taskRepository, never()).findTaskById(any());

    ArgumentCaptor<TaskUpdate> update = ArgumentCaptor.forClass(TaskUpdate.class);
    verify(taskRepository).updateTask(update.capture());
    assertEquals(3L, update.getValue().version());
  }

  @Test
  void shouldRequireVersion() {
    assertThrows(BadRequestException.class, () -> updateCommand.execute(request(null, null)));
    verify(taskRepository, never()).updateTask(any());
  }

  @Test
  void shouldTreatUnknownStatusAsNotProvided() {
    when(taskRepository.updateTask(any())).thenReturn(1);

    assertNull(updateCommand.execute(request(TaskStatus.UNKNOWN, 1L)).status());
  }

  @Test
  void shouldThrowNotFoundWhenNothingMatchedAndTaskIsMissing() {
    when(taskRepository.updateTask(any())).thenReturn(0);
    when(taskRepository.findTaskById(1L)).thenReturn(Optional.empty());

    assertThrows(TaskNotFoundException.class, () -> updateCommand.execute(request(null, 1L)));
  }

  @Test
  void shouldThrowConflictWhenTaskExistsButVersionIsOutdated() {
    when(taskRepository.updateTask(any())).thenReturn(0);
    when(taskRepository.findTaskById(1L)).thenReturn(Optional.of(new Task()));

    assertThrows(OptimisticLockException.class, () -> updateCommand.execute(request(null, 2L)));
  }
}
