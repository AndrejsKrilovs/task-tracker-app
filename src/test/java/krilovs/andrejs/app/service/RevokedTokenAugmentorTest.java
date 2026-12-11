package krilovs.andrejs.app.service;

import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;

import jakarta.enterprise.context.control.RequestContextController;

import io.quarkus.security.AuthenticationFailedException;
import io.quarkus.security.identity.AuthenticationRequestContext;
import io.quarkus.security.identity.SecurityIdentity;

import org.eclipse.microprofile.jwt.JsonWebToken;

import io.smallrye.mutiny.Uni;
import krilovs.andrejs.app.entity.User;
import krilovs.andrejs.app.entity.UserRole;
import krilovs.andrejs.app.repository.RevokedTokenRepository;
import krilovs.andrejs.app.repository.UserRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RevokedTokenAugmentorTest {

  @InjectMocks
  RevokedTokenAugmentor augmentor;

  @Mock
  RevokedTokenRepository revokedTokenRepository;

  @Mock
  UserRepository userRepository;

  @Mock
  RequestContextController requestContext;

  @Mock
  SecurityIdentity identity;

  @Mock
  JsonWebToken jwt;

  @Mock
  AuthenticationRequestContext context;

  // контекст запроса закрываем только если включили его сами, в том числе когда токен отозван
  @ParameterizedTest
  @CsvSource({"true,false", "false,false", "true,true", "false,true"})
  @SuppressWarnings("unchecked")
  void shouldCloseRequestContextOnlyWhenActivatedHere(Boolean activated, Boolean revoked) {
    Mockito.when(identity.getPrincipal()).thenReturn(jwt);
    Mockito.when(jwt.getTokenID()).thenReturn("jti");
    Mockito.when(revokedTokenRepository.isRevoked("jti")).thenReturn(revoked);
    // пользователь без роли и токен без групп совпадают; отозванный токен до этой проверки не доходит
    Mockito.lenient().when(userRepository.findByUsername(Mockito.any())).thenReturn(Optional.of(new User()));
    Mockito.when(requestContext.activate()).thenReturn(activated);
    Mockito.when(context.runBlocking(Mockito.any()))
      .thenAnswer(call -> Uni.createFrom().item((Supplier<SecurityIdentity>) call.getArgument(0)));

    var result = augmentor.augment(identity, context);

    if (revoked) {
      Assertions.assertThrows(AuthenticationFailedException.class, () -> result.await().indefinitely());
    }
    else {
      Assertions.assertSame(identity, result.await().indefinitely());
    }
    Mockito.verify(requestContext, Mockito.times(activated ? 1 : 0)).deactivate();
  }

  // роль в токене устарела или пользователя уже нет: нужен новый вход
  @ParameterizedTest
  @CsvSource(
    value = {"SOFTWARE_DEVELOPER,PRODUCT_OWNER", "SOFTWARE_DEVELOPER,", ",PRODUCT_OWNER", "deleted,PRODUCT_OWNER"},
    nullValues = ""
  )
  @SuppressWarnings("unchecked")
  void shouldRejectTokenThatNoLongerMatchesUser(String currentRole, String tokenRole) {
    var user = new User();
    if (currentRole != null && !"deleted".equals(currentRole)) {
      user.setRole(UserRole.valueOf(currentRole));
    }
    Mockito.when(identity.getPrincipal()).thenReturn(jwt);
    Mockito.when(jwt.getTokenID()).thenReturn("jti");
    Mockito.when(jwt.getName()).thenReturn("dev");
    // для удалённого пользователя до сравнения ролей дело не доходит
    Mockito.lenient().when(jwt.getGroups()).thenReturn(tokenRole == null ? Set.of() : Set.of(tokenRole));
    Mockito.when(revokedTokenRepository.isRevoked("jti")).thenReturn(false);
    Mockito.when(userRepository.findByUsername("dev"))
      .thenReturn("deleted".equals(currentRole) ? Optional.empty() : Optional.of(user));
    Mockito.when(requestContext.activate()).thenReturn(true);
    Mockito.when(context.runBlocking(Mockito.any()))
      .thenAnswer(call -> Uni.createFrom().item((Supplier<SecurityIdentity>) call.getArgument(0)));

    var result = augmentor.augment(identity, context);

    Assertions.assertThrows(AuthenticationFailedException.class, () -> result.await().indefinitely());
    Mockito.verify(requestContext).deactivate();
  }
}
