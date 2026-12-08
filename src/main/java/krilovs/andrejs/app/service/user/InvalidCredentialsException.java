package krilovs.andrejs.app.service.user;

public class InvalidCredentialsException extends UserException {
  public InvalidCredentialsException(String message) {
    super(message);
  }
}
