package krilovs.andrejs.app.repository;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import krilovs.andrejs.app.entity.User;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequestScoped
public class UserRepository {
    @Inject
    EntityManager entityManager;

    public void persistUser(User userEntity) {
        entityManager.persist(userEntity);
        entityManager.flush();
        log.info("Persisted new user into database");
    }
}
