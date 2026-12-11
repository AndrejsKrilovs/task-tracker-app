package krilovs.andrejs.app.dto;

import java.util.regex.Pattern;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PlainTextValidator implements ConstraintValidator<PlainText, String> {

  // «<» перед буквой, «/», «!» или «?» начинает тег, закрывающий тег, комментарий или инструкцию
  private static final Pattern MARKUP = Pattern.compile("<[A-Za-z/!?]");

  @Override
  public boolean isValid(String value, ConstraintValidatorContext context) {
    return value == null || !MARKUP.matcher(value).find();
  }
}
