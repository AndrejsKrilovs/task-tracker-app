package krilovs.andrejs.app.service.user;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import krilovs.andrejs.app.dto.AvailableUserResponse;
import krilovs.andrejs.app.mapper.user.UserMapper;
import krilovs.andrejs.app.repository.UserRepository;
import krilovs.andrejs.app.service.ServiceCommand;

import java.util.List;

@RequestScoped
public class ListUsersCommand implements ServiceCommand<Void, AvailableUserResponse> {
  @Inject
  UserRepository userRepository;

  @Inject
  UserMapper userMapper;

  @Override
  public AvailableUserResponse execute(Void input) {
    // Empty role list = no role filter = every user
    return new AvailableUserResponse(
      userRepository.findUsersByRole(List.of()).stream().map(userMapper::toDto).toList()
    );
  }
}
