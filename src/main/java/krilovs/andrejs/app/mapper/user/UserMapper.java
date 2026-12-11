package krilovs.andrejs.app.mapper.user;

import krilovs.andrejs.app.dto.AssigneeResponse;
import krilovs.andrejs.app.dto.UserRegistrationRequest;
import krilovs.andrejs.app.dto.UserResponse;
import krilovs.andrejs.app.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

@Mapper(componentModel = MappingConstants.ComponentModel.JAKARTA)
public interface UserMapper {

  @Mapping(
    target = "role",
    ignore = true
  )
  @Mapping(
    target = "name",
    ignore = true
  )
  @Mapping(
    target = "email",
    ignore = true
  )
  @Mapping(
    target = "surname",
    ignore = true
  )
  @Mapping(
    target = "version",
    ignore = true
  )
  @Mapping(
    target = "password",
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
  User toEntity(UserRegistrationRequest request);

  @Mapping(
    target = "canManageUsers",
    ignore = true
  )
  @Mapping(
    target = "canCreateTask",
    ignore = true
  )
  @Mapping(
    target = "canDeleteUsers",
    ignore = true
  )
  @Mapping(
    target = "availableStatuses",
    ignore = true
  )
  @Mapping(
    target = "lastLoginAt",
    source = "updatedAt"
  )
  UserResponse toDto(User user);

  AssigneeResponse toAssignee(User user);
}
