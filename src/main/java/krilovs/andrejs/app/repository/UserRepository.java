package krilovs.andrejs.app.repository;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.JoinType;
import krilovs.andrejs.app.dto.UserProfileRequest;
import krilovs.andrejs.app.entity.Profile;
import krilovs.andrejs.app.entity.User;
import krilovs.andrejs.app.entity.UserRole;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Slf4j
@RequestScoped
public class UserRepository {
  @Inject
  EntityManager entityManager;

  public Optional<User> findUserByUsername(String username) {
    log.info("Finding if user '{}' exists", username);

    var cb = entityManager.getCriteriaBuilder();
    var query = cb.createQuery(User.class);
    var root = query.from(User.class);

    var usernameParam = cb.parameter(String.class, "username");
    root.fetch("profile", JoinType.LEFT);
    query.select(root).where(cb.equal(root.get("username"), usernameParam));

    return entityManager.createQuery(query)
                        .setParameter("username", username)
                        .getResultStream()
                        .findFirst();
  }

  public void persistUser(User userEntity) {
    entityManager.persist(userEntity);
    log.info("Persisted user '{}' into database", userEntity.getUsername());
  }

  public Integer updateUserLastVisitForUser(String username) {
    log.info("Updating last visit date for user '{}'", username);
    var user = entityManager.find(User.class, username);
    if (user == null) {
      return 0;
    }

    user.setLastVisitAt(LocalDateTime.now());
    return 1;
  }

  public void updateUserProfile(User userEntity, UserProfileRequest request) {
    if (isNotBlank(request.email())) {
      userEntity.setEmail(request.email());
    }
    if (request.role() != null && request.role() != UserRole.UNKNOWN) {
      userEntity.setRole(request.role());
    }
    if (isNotBlank(request.name()) || isNotBlank(request.surname())) {
      var profile = Objects.requireNonNullElseGet(userEntity.getProfile(), () -> {
        var created = new Profile();
        created.setUser(userEntity);
        userEntity.setProfile(created);
        return created;
      });

      if (isNotBlank(request.name())) {
        profile.setName(request.name());
      }
      if (isNotBlank(request.surname())) {
        profile.setSurname(request.surname());
      }
    }
  }

  public List<User> findUsersByRole(List<UserRole> roles) {
    var cb = entityManager.getCriteriaBuilder();
    var cq = cb.createQuery(User.class);
    var root = cq.from(User.class);
    root.fetch("profile", JoinType.LEFT);

    if (Objects.nonNull(roles) && !roles.isEmpty()) {
      cq.where(root.get("role").in(roles));
    }

    cq.orderBy(cb.asc(root.get("username")));
    return entityManager.createQuery(cq).getResultList();
  }

  private static boolean isNotBlank(String value) {
    return value != null && !value.isBlank();
  }
}
