package krilovs.andrejs.app.service.user;

public class UserAlreadyExistsException extends UserException {
  public UserAlreadyExistsException(String message) {
    super(message);
  }
}
