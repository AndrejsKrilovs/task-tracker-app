package krilovs.andrejs.app.service.user;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.ForbiddenException;
import krilovs.andrejs.app.dto.UserResponse;
import krilovs.andrejs.app.entity.User;
import krilovs.andrejs.app.entity.UserRole;
import krilovs.andrejs.app.mapper.user.UserMapper;
import krilovs.andrejs.app.repository.UserRepository;
import krilovs.andrejs.app.service.ServiceCommand;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequestScoped
public class AssignRoleCommand implements ServiceCommand<AssignRoleCommand.Input, UserResponse> {
  /**
   * @param actor    authenticated user performing the change (taken from the token, never from the body)
   * @param username user whose role is changed
   * @param role     new role
   */
  public record Input(String actor, String username, UserRole role) {
  }

  @Inject
  UserRepository userRepository;

  @Inject
  UserMapper userMapper;

  @Override
  @Transactional
  public UserResponse execute(Input input) {
    if (input.actor().equals(input.username())) {
      // Prevents the last product owner from locking everybody out of role administration
      throw new ForbiddenException("You cannot change your own role");
    }

    User user = userRepository
      .findUserByUsername(input.username())
      .orElseThrow(() -> new UserNotFoundException("User with username '%s' not found".formatted(input.username())));

    log.info("Changing role from '{}' to '{}'", user.getRole(), input.role());
    user.setRole(input.role());
    return userMapper.toDto(user);
  }
}
