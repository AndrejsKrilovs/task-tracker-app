package krilovs.andrejs.app.repository;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import krilovs.andrejs.app.entity.User;

import java.util.Optional;

@RequestScoped
public class UserRepository {
    @Inject
    EntityManager entityManager;

    public void persistUser(User userEntity) {
        entityManager.persist(userEntity);
        entityManager.flush();
    }

    public Optional<User> findByUsername(String username) {
        return Optional.ofNullable(entityManager.find(User.class, username));
    }
}
