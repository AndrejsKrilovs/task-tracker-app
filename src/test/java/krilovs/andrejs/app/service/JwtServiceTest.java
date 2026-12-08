package krilovs.andrejs.app.service;

import krilovs.andrejs.app.entity.UserRole;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JwtServiceTest {
  @InjectMocks
  JwtService jwtService;

  @Mock
  JsonWebToken jsonWebToken;

  @Test
  void shouldExposeTokenGroups() {
    when(jsonWebToken.getGroups()).thenReturn(Set.of("QA_SPECIALIST"));

    assertEquals(Set.of("QA_SPECIALIST"), jwtService.getGroups());
  }

  @Test
  void shouldReadRoleFromToken() {
    when(jsonWebToken.getGroups()).thenReturn(Set.of("QA_SPECIALIST"));

    assertEquals(UserRole.QA_SPECIALIST, jwtService.getRole());
  }

  @Test
  void shouldFallBackToUnknownWhenGroupsAreMissing() {
    when(jsonWebToken.getGroups()).thenReturn(null);

    assertEquals(UserRole.UNKNOWN, jwtService.getRole());
  }

  @Test
  void shouldFallBackToUnknownWhenGroupsAreEmpty() {
    when(jsonWebToken.getGroups()).thenReturn(Set.of());

    assertEquals(UserRole.UNKNOWN, jwtService.getRole());
  }

  @Test
  void shouldFallBackToUnknownWhenRoleIsNotRecognised() {
    when(jsonWebToken.getGroups()).thenReturn(Set.of("HACKER"));

    assertEquals(UserRole.UNKNOWN, jwtService.getRole());
  }
}
