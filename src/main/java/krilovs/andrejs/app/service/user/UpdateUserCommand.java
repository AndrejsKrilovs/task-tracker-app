package krilovs.andrejs.app.service.user;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.util.LinkedHashMap;
import krilovs.andrejs.app.dto.UserUpdateRequest;
import krilovs.andrejs.app.entity.UserRole;
import krilovs.andrejs.app.mapper.exception.UserForbiddenException;
import krilovs.andrejs.app.mapper.exception.UserNotFoundException;
import krilovs.andrejs.app.repository.UserRepository;
import krilovs.andrejs.app.service.ServiceCommand;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequestScoped
public class UpdateUserCommand implements ServiceCommand<UpdateUserCommand.Input, Void> {
  /** actor и actorRole берутся из токена, а не из тела запроса. */
  public record Input(
      String actor, UserRole actorRole, String username, UserUpdateRequest request) {}

  @Inject UserRepository userRepository;

  @Override
  @Transactional
  public Void execute(Input input) {
    var isManager = input.actorRole() != null && input.actorRole().canManageUsers();
    if (!isManager && !input.actor().equals(input.username())) {
      throw new UserForbiddenException("You can edit only your own profile");
    }

    var request = input.request();
    var changes = new LinkedHashMap<String, Object>();
    if (isManager && request.role() != null) {
      changes.put("role", request.role().isBlank() ? null : UserRole.valueOf(request.role()));
    }
    putText(changes, "email", request.email());
    putText(changes, "name", request.name());
    putText(changes, "surname", request.surname());

    if (userRepository.update(input.username(), changes) == 0) {
      throw new UserNotFoundException(
          "User with username '%s' not found".formatted(input.username()));
    }
    log.info("User '{}' updated, fields {}", input.username(), changes.keySet());
    return null;
  }

  private static void putText(LinkedHashMap<String, Object> changes, String field, String value) {
    if (value != null) changes.put(field, value.isBlank() ? null : value.trim());
  }
}
