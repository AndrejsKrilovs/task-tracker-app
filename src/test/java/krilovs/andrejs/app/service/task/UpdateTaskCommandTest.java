package krilovs.andrejs.app.service.task;

import jakarta.persistence.PersistenceException;
import java.util.LinkedHashMap;
import krilovs.andrejs.app.dto.TaskUpdateRequest;
import krilovs.andrejs.app.entity.TaskStatus;
import krilovs.andrejs.app.entity.UserRole;
import krilovs.andrejs.app.mapper.exception.UserForbiddenException;
import krilovs.andrejs.app.mapper.exception.UserNotFoundException;
import krilovs.andrejs.app.repository.TaskRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UpdateTaskCommandTest {
  @InjectMocks UpdateTaskCommand command;

  @Mock TaskRepository taskRepository;

  // исполнитель: текст обрезается, пустой и null не назначаются; title - только создателям задач
  @ParameterizedTest
  @CsvSource(
      nullValues = "null",
      value = {
        "SOFTWARE_DEVELOPER,CODE_REVIEW,READY_FOR_TEST,' dev ',dev,false",
        "SOFTWARE_DEVELOPER,IN_DEVELOPMENT,IN_DEVELOPMENT,' ',null,false",
        "PRODUCT_OWNER,READY_FOR_DEVELOPMENT,IN_DEVELOPMENT,null,null,true"
      })
  void shouldUpdateTask(
      UserRole role,
      TaskStatus from,
      TaskStatus to,
      String assignedTo,
      String expectedAssignee,
      boolean withTitle) {
    var changes = new LinkedHashMap<String, Object>();
    changes.put("status", to);
    changes.put("updatedBy", "actor");
    changes.put("description", "details");
    changes.put("assignedTo", expectedAssignee);
    if (withTitle) changes.put("title", "title");
    Mockito.when(taskRepository.update(1L, from, changes)).thenReturn(1);

    command.execute(new UpdateTaskCommand.Input("actor", role, 1L, request(from, to, assignedTo)));

    Mockito.verify(taskRepository).update(1L, from, changes);
  }

  @ParameterizedTest
  @CsvSource(
      nullValues = "null",
      value = {
        "null,IN_TESTING,COMPLETED",
        "SOFTWARE_DEVELOPER,CODE_REVIEW,COMPLETED",
        "SOFTWARE_DEVELOPER,READY_FOR_TEST,READY_FOR_TEST",
        "PRODUCT_OWNER,COMPLETED,COMPLETED"
      })
  void shouldForbidTransitionOrStatusOutsideRole(UserRole role, TaskStatus from, TaskStatus to) {
    var input = new UpdateTaskCommand.Input("actor", role, 1L, request(from, to, null));
    Assertions.assertThrows(UserForbiddenException.class, () -> command.execute(input));
  }

  @Test
  void shouldThrowNotFoundWhenNothingUpdated() {
    Mockito.when(taskRepository.update(Mockito.eq(1L), Mockito.any(), Mockito.anyMap()))
        .thenReturn(0);
    Assertions.assertThrows(UserNotFoundException.class, () -> command.execute(ownerInput()));
  }

  @Test
  void shouldThrowNotFoundWhenAssigneeDoesNotExist() {
    Mockito.when(taskRepository.update(Mockito.eq(1L), Mockito.any(), Mockito.anyMap()))
        .thenThrow(new PersistenceException("fk"));
    Assertions.assertThrows(UserNotFoundException.class, () -> command.execute(ownerInput()));
  }

  private UpdateTaskCommand.Input ownerInput() {
    var request = request(TaskStatus.READY_FOR_DEVELOPMENT, TaskStatus.IN_DEVELOPMENT, "ghost");
    return new UpdateTaskCommand.Input("actor", UserRole.PRODUCT_OWNER, 1L, request);
  }

  private TaskUpdateRequest request(TaskStatus from, TaskStatus to, String assignedTo) {
    return new TaskUpdateRequest(from, to, "title", "details", assignedTo);
  }
}
