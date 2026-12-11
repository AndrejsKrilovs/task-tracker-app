package krilovs.andrejs.app.service.user;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.PersistenceException;
import jakarta.transaction.Transactional;

import krilovs.andrejs.app.dto.UserRegistrationRequest;
import krilovs.andrejs.app.dto.UserResponse;
import krilovs.andrejs.app.mapper.exception.UserAlreadyExistsException;
import krilovs.andrejs.app.mapper.user.UserMapper;
import krilovs.andrejs.app.repository.PersistenceErrors;
import krilovs.andrejs.app.repository.UserRepository;
import krilovs.andrejs.app.service.PasswordService;
import krilovs.andrejs.app.service.ServiceCommand;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequestScoped
public class RegistrationCommand implements ServiceCommand<UserRegistrationRequest, UserResponse> {

  @Inject
  UserRepository userRepository;

  @Inject
  UserMapper userMapper;

  @Inject
  PasswordService passwordService;

  @Override
  @Transactional
  public UserResponse execute(UserRegistrationRequest input) {
    var userEntity = userMapper.toEntity(input);
    log.info("Hashing password");
    userEntity.setPassword(passwordService.hashPassword(input.password()));

    try {
      userRepository.persistUser(userEntity);
      log.info("Persisted user {} into database", input.username());
    }
    catch (PersistenceException e) {
      if (!PersistenceErrors.isConstraintViolation(e)) {
        throw e;
      }
      log.warn("User {} not created. Username already exists", input.username());
      throw new UserAlreadyExistsException("User with username '%s' already exists".formatted(input.username()));
    }

    return userMapper.toDto(userEntity);
  }
}
