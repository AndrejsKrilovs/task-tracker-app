package krilovs.andrejs.app.mapper.task;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import krilovs.andrejs.app.dto.AssigneeResponse;
import krilovs.andrejs.app.dto.TaskCreateRequest;
import krilovs.andrejs.app.dto.TaskResponse;
import krilovs.andrejs.app.entity.Task;
import krilovs.andrejs.app.entity.TaskStatus;
import krilovs.andrejs.app.entity.User;
import krilovs.andrejs.app.mapper.user.UserMapper;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.Named;

@Mapper(
  componentModel = MappingConstants.ComponentModel.JAKARTA,
  uses = UserMapper.class
)
public interface TaskMapper {

  @Mapping(
    target = "id",
    ignore = true
  )
  @Mapping(
    target = "version",
    ignore = true
  )
  @Mapping(
    target = "createdBy",
    ignore = true
  )
  @Mapping(
    target = "createdAt",
    ignore = true
  )
  @Mapping(
    target = "updatedAt",
    ignore = true
  )
  @Mapping(
    target = "assignedTo",
    ignore = true
  )
  @Mapping(
    target = "updatedBy",
    ignore = true
  )
  @Mapping(
    target = "status",
    constant = "READY_FOR_DEVELOPMENT"
  )
  Task toEntity(TaskCreateRequest request);

  @Mapping(
    target = "createdBy",
    source = "author"
  )
  @Mapping(
    target = "assignedTo",
    source = "assignee"
  )
  @Mapping(
    target = "nextStatuses",
    ignore = true
  )
  TaskResponse toDto(Task task, String author, String assignee);

  @Mapping(
    target = "createdBy",
    qualifiedByName = "displayName"
  )
  TaskResponse toDto(Task task, List<TaskStatus> nextStatuses);

  /** Только что созданная задача: известен лишь username исполнителя. */
  default AssigneeResponse assigneeOf(String username) {
    return username == null ? null : new AssigneeResponse(username, null, null);
  }

  @Named("displayName")
  default String displayName(User user) {
    if (user == null)
      return null;
    var fullName = Stream
      .of(user.getName(), user.getSurname())
      .filter(part -> part != null && !part.isBlank())
      .collect(Collectors.joining(" "));
    return fullName.isEmpty() ? user.getUsername() : fullName;
  }
}
