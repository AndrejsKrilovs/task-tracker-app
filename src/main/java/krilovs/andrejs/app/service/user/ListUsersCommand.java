package krilovs.andrejs.app.service.user;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import java.util.List;
import krilovs.andrejs.app.dto.UserResponse;
import krilovs.andrejs.app.entity.UserRole;
import krilovs.andrejs.app.mapper.user.UserMapper;
import krilovs.andrejs.app.repository.UserRepository;
import krilovs.andrejs.app.service.ServiceCommand;
import lombok.extern.slf4j.Slf4j;

/** Менеджеры видят всех, остальные - только себя. Роль берётся из токена: один select. */
@Slf4j
@RequestScoped
public class ListUsersCommand
    implements ServiceCommand<ListUsersCommand.Input, List<UserResponse>> {
  public record Input(String actor, UserRole role) {}

  @Inject UserRepository userRepository;

  @Inject UserMapper userMapper;

  @Override
  public List<UserResponse> execute(Input input) {
    var users =
        input.role() != null && input.role().canManageUsers()
            ? userRepository.findAll()
            : userRepository.findByUsername(input.actor()).stream();
    var result = users.map(userMapper::toDto).toList();
    log.info(
        "Returned {}", result.size() == 1 ? "single user" : "%d users".formatted(result.size()));
    return result;
  }
}
