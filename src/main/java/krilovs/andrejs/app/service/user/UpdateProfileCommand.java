package krilovs.andrejs.app.service.user;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import krilovs.andrejs.app.dto.UserProfileRequest;
import krilovs.andrejs.app.dto.UserResponse;
import krilovs.andrejs.app.entity.UserRole;
import krilovs.andrejs.app.mapper.user.UserMapper;
import krilovs.andrejs.app.repository.UserRepository;
import krilovs.andrejs.app.service.JwtService;
import krilovs.andrejs.app.service.PasswordService;
import krilovs.andrejs.app.service.ServiceCommand;
import lombok.extern.slf4j.Slf4j;

/**
 * Updates the profile with plain UPDATE statements (no SELECT). The response is built from the request and the
 * token (role, permissions, email fallback), so it does not carry createdAt / lastVisitAt.
 */
@Slf4j
@RequestScoped
public class UpdateProfileCommand implements ServiceCommand<UserProfileRequest, UserResponse> {
  @Inject
  UserRepository userRepository;

  @Inject
  UserMapper userMapper;

  @Inject
  PasswordService passwordService;

  @Inject
  JwtService jwtService;

  @Override
  @Transactional
  public UserResponse execute(UserProfileRequest input) {
    String email = isBlank(input.email()) ? null : input.email();
    String hashedPassword = null;
    if (!isBlank(input.password())) {
      log.info("Hashing password");
      hashedPassword = passwordService.hashPassword(input.password());
    }

    log.info("Updating profile data");
    if (userRepository.updateUser(input.username(), email, hashedPassword) == 0) {
      throw new UserNotFoundException("User with username '%s' not found".formatted(input.username()));
    }
    userRepository.saveProfile(input.username(), input.name(), input.surname());

    UserRole role = jwtService.getRole();
    return new UserResponse(
      input.username(),
      email != null ? email : jwtService.getEmail(),
      role,
      null,
      null,
      userMapper.mapRole(role),
      input.name(),
      input.surname()
    );
  }
  private static boolean isBlank(String value) {
    return value == null || value.isBlank();
  }
}