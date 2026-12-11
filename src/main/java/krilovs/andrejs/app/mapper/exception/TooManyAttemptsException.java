package krilovs.andrejs.app.mapper.exception;

public class TooManyAttemptsException extends UserException {

  public TooManyAttemptsException(String message) {
    super(message);
  }
}
