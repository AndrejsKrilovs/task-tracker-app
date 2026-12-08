package krilovs.andrejs.app.service.user;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import krilovs.andrejs.app.dto.UserResponse;
import krilovs.andrejs.app.mapper.user.UserMapper;
import krilovs.andrejs.app.repository.UserRepository;
import krilovs.andrejs.app.service.ServiceCommand;

@RequestScoped
public class CurrentUserCommand implements ServiceCommand<String, UserResponse> {
  @Inject
  UserRepository userRepository;

  @Inject
  UserMapper userMapper;

  @Override
  public UserResponse execute(String username) {
    return userRepository
      .findUserByUsername(username)
      .map(userMapper::toDto)
      // Valid token for a user that no longer exists: treat as an invalid session
      .orElseThrow(() -> new UserUnauthorizedException("User '%s' no longer exists".formatted(username)));
  }
}
