package krilovs.andrejs.app.service.user;

public class UserNotFoundException extends UserException {
  public UserNotFoundException(String message) {
    super(message);
  }
}
