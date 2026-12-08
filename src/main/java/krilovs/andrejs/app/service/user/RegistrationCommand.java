package krilovs.andrejs.app.service.user;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.PersistenceException;
import org.hibernate.exception.ConstraintViolationException;
import krilovs.andrejs.app.entity.UserRole;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import jakarta.transaction.Transactional;
import krilovs.andrejs.app.dto.UserRegistrationRequest;
import krilovs.andrejs.app.dto.UserResponse;
import krilovs.andrejs.app.entity.User;
import krilovs.andrejs.app.mapper.user.UserMapper;
import krilovs.andrejs.app.repository.UserRepository;
import krilovs.andrejs.app.service.PasswordService;
import krilovs.andrejs.app.service.ServiceCommand;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.Optional;

@Slf4j
@RequestScoped
public class RegistrationCommand implements ServiceCommand<UserRegistrationRequest, UserResponse> {
  @Inject
  UserRepository userRepository;

  @Inject
  UserMapper userMapper;

  @Inject
  PasswordService passwordService;

  @ConfigProperty(name = "app.bootstrap.product-owner")
  Optional<String> bootstrapProductOwner;

  @Override
  @Transactional
  public UserResponse execute(UserRegistrationRequest input) {
    User userEntity = userMapper.toEntity(input);
    log.info("Hashing password");
    userEntity.setPassword(passwordService.hashPassword(input.password()));

    boolean bootstrapUser = bootstrapProductOwner.filter(name -> !name.isBlank()).map(input.username()::equals).orElse(false);
    userEntity.setRole(bootstrapUser ? UserRole.PRODUCT_OWNER : UserRole.UNKNOWN);
    log.info("Setting creation date");
    userEntity.setCreatedAt(LocalDateTime.now());

    try {
      // No "exists?" pre-check: the primary key is the single source of truth and also covers concurrent registrations
      userRepository.persistUser(userEntity);
    } catch (PersistenceException e) {
      if (isConstraintViolation(e)) {
        log.warn("User not created. Username already exists");
        throw new UserAlreadyExistsException("User with username '%s' already exists".formatted(input.username()));
      }
      throw e;
    }

    return userMapper.toDto(userEntity);
  }

  private static boolean isConstraintViolation(Throwable error) {
    for (Throwable cause = error; cause != null; cause = cause.getCause()) {
      if (cause instanceof ConstraintViolationException) {
        return true;
      }
    }
    return false;
  }
}
