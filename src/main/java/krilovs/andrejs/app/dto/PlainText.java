package krilovs.andrejs.app.dto;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

/**
 * Текст без HTML-разметки: отклоняет теги и комментарии (&lt;script&gt;, &lt;/b&gt;, &lt;!--), но допускает «a &lt; b».
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target(
  {
    ElementType.RECORD_COMPONENT,
    ElementType.FIELD,
    ElementType.PARAMETER
  }
)
@Constraint(validatedBy = PlainTextValidator.class)
public @interface PlainText {

  String message() default "Markup is not allowed";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
