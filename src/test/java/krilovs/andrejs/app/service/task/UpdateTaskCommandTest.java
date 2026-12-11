package krilovs.andrejs.app.service.task;

import java.util.LinkedHashMap;
import java.util.stream.Stream;

import jakarta.persistence.PersistenceException;

import krilovs.andrejs.app.dto.TaskUpdateRequest;
import krilovs.andrejs.app.entity.TaskStatus;
import krilovs.andrejs.app.entity.UserRole;
import krilovs.andrejs.app.mapper.exception.TaskConflictException;
import krilovs.andrejs.app.mapper.exception.UserForbiddenException;
import krilovs.andrejs.app.mapper.exception.UserNotFoundException;
import krilovs.andrejs.app.repository.TaskRepository;
import krilovs.andrejs.app.repository.TaskVersion;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UpdateTaskCommandTest {

  @InjectMocks
  UpdateTaskCommand command;

  @Mock
  TaskRepository taskRepository;

  @Spy
  TaskWorkflow taskWorkflow = new TaskWorkflow();

  // исполнитель: текст обрезается, пустой и null не назначаются; title - только создателям задач
  @ParameterizedTest
  @MethodSource("updates")
  void shouldUpdateTask(Update update) {
    var changes = new LinkedHashMap<String, Object>();
    changes.put("status", update.to());
    changes.put("updatedBy", "actor");
    changes.put("description", "details");
    changes.put("assignedTo", update.expectedAssignee());
    if (update.withTitle())
      changes.put("title", "title");
    Mockito.when(taskRepository.update(new TaskVersion(1L, update.from(), 1L), changes)).thenReturn(1);

    var request = request(update.from(), update.to(), update.assignedTo());
    command.execute(new UpdateTaskCommand.Input("actor", update.role(), 1L, request));

    Mockito.verify(taskRepository).update(new TaskVersion(1L, update.from(), 1L), changes);
  }

  static Stream<Update> updates() {
    return Stream.of(
      new Update(UserRole.SOFTWARE_DEVELOPER, TaskStatus.CODE_REVIEW, TaskStatus.READY_FOR_TEST, " dev ", "dev", false),
      new Update(UserRole.SOFTWARE_DEVELOPER, TaskStatus.IN_DEVELOPMENT, TaskStatus.IN_DEVELOPMENT, " ", null, false),
      new Update(UserRole.PRODUCT_OWNER, TaskStatus.READY_FOR_DEVELOPMENT, TaskStatus.IN_DEVELOPMENT, null, null, true)
    );
  }

  record Update(
    UserRole role,
    TaskStatus from,
    TaskStatus to,
    String assignedTo,
    String expectedAssignee,
    boolean withTitle) {
  }

  @ParameterizedTest
  @CsvSource(
    nullValues = "null",
    value = {
        "null,IN_TESTING,COMPLETED",
        "SOFTWARE_DEVELOPER,CODE_REVIEW,COMPLETED",
        "SOFTWARE_DEVELOPER,READY_FOR_TEST,READY_FOR_TEST",
        "PRODUCT_OWNER,COMPLETED,COMPLETED"}
  )
  void shouldForbidTransitionOrStatusOutsideRole(UserRole role, TaskStatus from, TaskStatus to) {
    var input = new UpdateTaskCommand.Input("actor", role, 1L, request(from, to, null));
    Assertions.assertThrows(UserForbiddenException.class, () -> command.execute(input));
  }

  @Test
  void shouldThrowNotFoundWhenNothingUpdated() {
    Mockito.when(taskRepository.update(Mockito.any(), Mockito.anyMap())).thenReturn(0);
    Assertions.assertThrows(UserNotFoundException.class, () -> command.execute(ownerInput()));
  }

  @Test
  void shouldThrowConflictWhenTaskWasChanged() {
    Mockito.when(taskRepository.update(Mockito.any(), Mockito.anyMap())).thenReturn(0);
    Mockito.when(taskRepository.exists(1L)).thenReturn(true);
    Assertions.assertThrows(TaskConflictException.class, () -> command.execute(ownerInput()));
  }

  @Test
  void shouldThrowNotFoundWhenAssigneeDoesNotExist() {
    Mockito.when(taskRepository.update(Mockito.any(), Mockito.anyMap())).thenThrow(new PersistenceException("fk"));
    Assertions.assertThrows(UserNotFoundException.class, () -> command.execute(ownerInput()));
  }

  private UpdateTaskCommand.Input ownerInput() {
    var request = request(TaskStatus.READY_FOR_DEVELOPMENT, TaskStatus.IN_DEVELOPMENT, "ghost");
    return new UpdateTaskCommand.Input("actor", UserRole.PRODUCT_OWNER, 1L, request);
  }

  private TaskUpdateRequest request(TaskStatus from, TaskStatus to, String assignedTo) {
    return new TaskUpdateRequest(from, to, 1L, "title", "details", assignedTo);
  }
}
