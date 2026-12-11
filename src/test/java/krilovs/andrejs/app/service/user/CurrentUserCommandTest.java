package krilovs.andrejs.app.service.user;

import org.eclipse.microprofile.jwt.JsonWebToken;

import krilovs.andrejs.app.dto.UserResponse;
import krilovs.andrejs.app.service.TokenService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CurrentUserCommandTest {

  @InjectMocks
  CurrentUserCommand currentUserCommand;

  @Mock
  TokenService tokenService;

  @Mock
  JsonWebToken jwt;

  @Test
  void shouldReturnUserBuiltFromToken() {
    var response = new UserResponse("username", null, null, null, null, null, null, null, false, false, false);
    Mockito.when(tokenService.fromToken(jwt)).thenReturn(response);
    Assertions.assertSame(response, currentUserCommand.execute(jwt));
  }
}
