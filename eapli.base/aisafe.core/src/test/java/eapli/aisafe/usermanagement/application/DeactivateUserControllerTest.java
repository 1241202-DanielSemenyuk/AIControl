package eapli.aisafe.usermanagement.application;

import static org.junit.Assert.assertSame;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Collections;

import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.application.UserManagementService;
import eapli.framework.infrastructure.authz.domain.model.Role;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import org.junit.Test;
import org.mockito.ArgumentMatchers;

public class DeactivateUserControllerTest {

    @Test
    public void ensureActiveUsersDelegatesWhenAuthorized() {
        // Arrange
        final AuthorizationService authz = mock(AuthorizationService.class);
        final UserManagementService userSvc = mock(UserManagementService.class);
        final Iterable<SystemUser> activeUsers = Collections.emptyList();

        when(userSvc.activeUsers()).thenReturn(activeUsers);

        final DeactivateUserController subject = new DeactivateUserController(authz, userSvc);

        // Act
        final Iterable<SystemUser> result = subject.activeUsers();

        // Assert
        assertSame(activeUsers, result);
        verify(userSvc).activeUsers();
    }

    @Test
    public void ensureDeactivateUserDelegatesWhenAuthorized() {
        // Arrange
        final AuthorizationService authz = mock(AuthorizationService.class);
        final UserManagementService userSvc = mock(UserManagementService.class);
        final SystemUser user = mock(SystemUser.class);

        when(userSvc.deactivateUser(user)).thenReturn(user);

        final DeactivateUserController subject = new DeactivateUserController(authz, userSvc);

        // Act
        final SystemUser result = subject.deactivateUser(user);

        // Assert
        assertSame(user, result);
        verify(userSvc).deactivateUser(user);
    }

    @Test(expected = IllegalStateException.class)
    public void ensureDeactivateUserPropagatesAuthorizationFailure() {
        // Arrange
        final AuthorizationService authz = mock(AuthorizationService.class);
        final UserManagementService userSvc = mock(UserManagementService.class);
        final SystemUser user = mock(SystemUser.class);

        doThrow(new IllegalStateException("forbidden"))
                .when(authz)
                .ensureAuthenticatedUserHasAnyOf(ArgumentMatchers.<Role>any(), ArgumentMatchers.<Role>any());

        final DeactivateUserController subject = new DeactivateUserController(authz, userSvc);

        try {
            // Act
            subject.deactivateUser(user);
        } finally {
            // Assert
            verify(userSvc, never()).deactivateUser(user);
        }
    }

    @Test(expected = IllegalStateException.class)
    public void ensureActiveUsersPropagatesAuthorizationFailure() {
        // Arrange
        final AuthorizationService authz = mock(AuthorizationService.class);
        final UserManagementService userSvc = mock(UserManagementService.class);

        doThrow(new IllegalStateException("forbidden"))
                .when(authz)
                .ensureAuthenticatedUserHasAnyOf(ArgumentMatchers.<Role>any(), ArgumentMatchers.<Role>any());

        final DeactivateUserController subject = new DeactivateUserController(authz, userSvc);

        try {
            // Act
            subject.activeUsers();
        } finally {
            // Assert
            verify(userSvc, never()).activeUsers();
        }
    }
}
