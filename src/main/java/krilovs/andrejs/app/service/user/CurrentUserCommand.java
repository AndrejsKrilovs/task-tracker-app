package krilovs.andrejs.app.service.user;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;

import org.eclipse.microprofile.jwt.JsonWebToken;

import krilovs.andrejs.app.dto.UserResponse;
import krilovs.andrejs.app.service.ServiceCommand;
import krilovs.andrejs.app.service.TokenService;

/** Текущий пользователь из claims токена, без запроса в БД: роль актуальна на момент входа. */
@RequestScoped
public class CurrentUserCommand implements ServiceCommand<JsonWebToken, UserResponse> {

  @Inject
  TokenService tokenService;

  @Override
  public UserResponse execute(JsonWebToken jwt) {
    return tokenService.fromToken(jwt);
  }
}
