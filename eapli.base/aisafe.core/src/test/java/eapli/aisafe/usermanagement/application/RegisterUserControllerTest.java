package eapli.aisafe.usermanagement.application;

import org.mockito.Mockito;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Set;

import org.junit.Test;
import org.mockito.ArgumentCaptor;

import eapli.aisafe.usermanagement.application.dto.SkillAssessmentDTO;
import eapli.aisafe.usermanagement.application.dto.UserRegistryDTO;
import eapli.aisafe.usermanagement.domain.UserBuilderHelper;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.domain.model.Role;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;

public class RegisterUserControllerTest {

    @Test
    public void ensureAddUserDelegatesToServiceWhenDataIsValid() {
        // Arrange
        final AuthorizationService authz = mock(AuthorizationService.class);
        final UserRegistrationService service = mock(UserRegistrationService.class);
        final SystemUser created = buildUser("controller.user", "controller.user@email.local");
        final UserRegistryDTO dto = validDTO();

        when(service.registerUser(dto)).thenReturn(created);

        final RegisterUserController subject = new RegisterUserController(authz, service);

        // Act
        final SystemUser result = subject.addUser(dto);

        // Assert
        assertSame(created, result);
        verify(authz).ensureAuthenticatedUserHasAnyOf(anyRole());
        verify(service).registerUser(dto);
    }

    @Test(expected = IllegalStateException.class)
    public void ensureAddUserPropagatesAuthorizationFailure() {
        // Arrange
        final AuthorizationService authz = mock(AuthorizationService.class);
        final UserRegistrationService service = mock(UserRegistrationService.class);
        final RegisterUserController subject = new RegisterUserController(authz, service);

        whenThrowAuthorization(authz);

        // Act
        subject.addUser(validDTO());
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureAddUserRejectsNullSecurityClearanceDate() {
        // Arrange
        final AuthorizationService authz = mock(AuthorizationService.class);
        final UserRegistrationService service = mock(UserRegistrationService.class);
        final RegisterUserController subject = new RegisterUserController(authz, service);

        // Act
        subject.addUser(new UserRegistryDTO(
                "controller.user", "Password1", "Controller", "User", "controller.user@email.local",
                "ADMIN", "+351912345678", Collections.singletonList(new SkillAssessmentDTO("IFR", LocalDate.now())),
                null));
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureAddUserRejectsEmptyUsername() {
        // Arrange
        final AuthorizationService authz = mock(AuthorizationService.class);
        final UserRegistrationService service = mock(UserRegistrationService.class);
        final RegisterUserController subject = new RegisterUserController(authz, service);

        // Act
        subject.addUser(new UserRegistryDTO(
                "", "Password1", "Controller", "User", "controller.user@email.local",
                "ADMIN", "+351912345678", Collections.singletonList(new SkillAssessmentDTO("IFR", LocalDate.now())),
                LocalDate.now().plusDays(1)));
    }

    @Test
    public void ensureGetRoleTypesReturnsConfiguredRoles() {
        // Arrange
        final RegisterUserController subject = new RegisterUserController(
                mock(AuthorizationService.class), mock(UserRegistrationService.class));

        // Act
        final Role[] roles = subject.getRoleTypes();

        // Assert
        assertNotNull(roles);
        assertTrue(roles.length > 0);
    }

    @Test
    public void ensureAddUserNormalizesUsernameAndEmailToLowerCase() {
        // Arrange
        final AuthorizationService authz = mock(AuthorizationService.class);
        final UserRegistrationService service = mock(UserRegistrationService.class);
        final SystemUser created = buildUser("controller.user", "controller.user@email.local");
        final ArgumentCaptor<UserRegistryDTO> dtoCaptor = ArgumentCaptor.forClass(UserRegistryDTO.class);

        when(service.registerUser(dtoCaptor.capture())).thenReturn(created);

        final RegisterUserController subject = new RegisterUserController(authz, service);

        // Act
        final SystemUser result = subject.addUser(
                "Controller.User",
                "Password1",
                "Controller",
                "User",
                "Controller.User@Email.Local",
                Role.valueOf("ADMIN"),
                "+351912345678",
                Collections.singletonList(new SkillAssessmentDTO("IFR", LocalDate.now())),
                LocalDate.now().plusDays(1));

        // Assert
        assertSame(created, result);
        assertEquals("controller.user", dtoCaptor.getValue().username());
        assertEquals("controller.user@email.local", dtoCaptor.getValue().email());
    }

    private static UserRegistryDTO validDTO() {
        return new UserRegistryDTO(
                "controller.user", "Password1", "Controller", "User", "controller.user@email.local",
                "ADMIN", "+351912345678", Collections.singletonList(new SkillAssessmentDTO("IFR", LocalDate.now())),
                LocalDate.now().plusDays(1));
    }

    private static SystemUser buildUser(final String username, final String email) {
        return UserBuilderHelper.builder()
                .withUsername(username)
                .withPassword("Password1")
                .withName("Controller", "User")
                .withEmail(email)
                .withRoles(Set.of(Role.valueOf("ADMIN")))
                .build();
    }

    private static Role anyRole() {
        return Role.valueOf("ADMIN");
    }

    private static void whenThrowAuthorization(final AuthorizationService authz) {
        Mockito.doThrow(new IllegalStateException("forbidden"))
                .when(authz)
                .ensureAuthenticatedUserHasAnyOf(anyRole());
    }
}
