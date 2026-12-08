package krilovs.andrejs.app.service;

import jakarta.enterprise.context.ApplicationScoped;
import lombok.extern.slf4j.Slf4j;
import org.mindrot.jbcrypt.BCrypt;

@Slf4j
@ApplicationScoped
public class PasswordService {
  // Valid hash used to keep login timing the same when the user does not exist
  private static final String DUMMY_HASH = BCrypt.hashpw("dummy-password", BCrypt.gensalt());

  public boolean verifyAgainstDummy(String plainPassword) {
    return BCrypt.checkpw(plainPassword, DUMMY_HASH);
  }

  public String hashPassword(String plainPassword) {
    return BCrypt.hashpw(plainPassword, BCrypt.gensalt());
  }

  public boolean verifyPassword(String plainPassword, String hashedPassword) {
    return BCrypt.checkpw(plainPassword, hashedPassword);
  }
}
