package krilovs.andrejs.app.service.user;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.PersistenceException;
import jakarta.transaction.Transactional;

import krilovs.andrejs.app.entity.UserRole;
import krilovs.andrejs.app.mapper.exception.UserForbiddenException;
import krilovs.andrejs.app.mapper.exception.UserInUseException;
import krilovs.andrejs.app.mapper.exception.UserNotFoundException;
import krilovs.andrejs.app.repository.PersistenceErrors;
import krilovs.andrejs.app.repository.UserRepository;
import krilovs.andrejs.app.service.ServiceCommand;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequestScoped
public class DeleteUserCommand implements ServiceCommand<DeleteUserCommand.Input, Void> {

  public record Input(String actor, UserRole actorRole, String username) {
  }

  @Inject
  UserRepository userRepository;

  @Override
  @Transactional
  public Void execute(Input input) {
    if (input.actorRole() == null || !input.actorRole().canManageUsers()) {
      throw new UserForbiddenException("Only managers can delete users");
    }
    if (input.actor().equals(input.username())) {
      throw new UserForbiddenException("You cannot delete yourself");
    }

    var target = userRepository.findByUsername(input.username())
      .orElseThrow(() -> new UserNotFoundException("User with username '%s' not found".formatted(input.username())));
    if (target.getRole() == UserRole.PRODUCT_OWNER && input.actorRole() != UserRole.PRODUCT_OWNER) {
      throw new UserForbiddenException("Only a product owner can delete a product owner");
    }

    try {
      if (userRepository.delete(input.username()) == 0) {
        throw new UserNotFoundException("User with username '%s' not found".formatted(input.username()));
      }
      log.info("User '{}' deleted", input.username());
      return null;
    }
    catch (PersistenceException e) {
      if (!PersistenceErrors.isConstraintViolation(e)) {
        throw e;
      }
      log.warn("User '{}' is assigned to some tasks", input.username());
      throw new UserInUseException("User '%s' cannot be deleted: it has related tasks".formatted(input.username()));
    }
  }
}
