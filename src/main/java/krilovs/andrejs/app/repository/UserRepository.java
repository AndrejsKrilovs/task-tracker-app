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
    log.debug("Looking up user by username");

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
    entityManager.flush();
    log.info("Persisted new user into database");
  }

  public Integer updateUserLastVisitForUser(String username) {
    log.debug("Updating last visit date");
    return entityManager
      .createStatement("update User u set u.lastVisitAt = :now where u.username = :username")
      .setParameter("now", LocalDateTime.now())
      .setParameter("username", username)
      .execute();
  }

  public int updateUser(String username, String email, String hashedPassword) {
    return entityManager.createStatement("""
        update User u set
          u.email = coalesce(:email, u.email),
          u.password = coalesce(:password, u.password)
        where u.username = :username
        """)
      .setParameter("email", email)
      .setParameter("password", hashedPassword)
      .setParameter("username", username)
      .execute();
  }

  /**
   * Replaces name and surname: UPDATE first, INSERT only when the user has no profile row yet.
   */
  public void saveProfile(String username, String name, String surname) {
    int updated = entityManager
      .createStatement("update Profile p set p.name = :name, p.surname = :surname where p.username = :username")
      .setParameter("name", name)
      .setParameter("surname", surname)
      .setParameter("username", username)
      .execute();
    if (updated == 0) {
      var profile = new Profile();
      profile.setUser(entityManager.getReference(User.class, username));
      profile.setName(name);
      profile.setSurname(surname);
      entityManager.persist(profile);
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
