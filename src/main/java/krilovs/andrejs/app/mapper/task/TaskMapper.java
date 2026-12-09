package krilovs.andrejs.app.mapper.task;

import krilovs.andrejs.app.dto.TaskCreateRequest;
import krilovs.andrejs.app.dto.TaskResponse;
import krilovs.andrejs.app.entity.Task;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA)
public interface TaskMapper {
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "version", ignore = true)
  @Mapping(target = "createdBy", ignore = true)
  @Mapping(target = "createdAt", ignore = true)
  @Mapping(target = "updatedAt", ignore = true)
  @Mapping(target = "assignedTo", ignore = true)
  @Mapping(target = "status", constant = "READY_FOR_DEVELOPMENT")
  Task toEntity(TaskCreateRequest request);

  @Mapping(target = "createdBy", source = "author")
  @Mapping(target = "assignedTo", source = "assignee")
  TaskResponse toDto(Task task, String author, String assignee);
}
