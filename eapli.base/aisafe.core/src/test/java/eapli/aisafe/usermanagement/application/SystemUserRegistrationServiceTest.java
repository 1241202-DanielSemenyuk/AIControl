package eapli.aisafe.usermanagement.application;

import static org.junit.Assert.assertSame;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;

import org.junit.Test;

import eapli.aisafe.usermanagement.application.dto.SkillAssessmentDTO;
import eapli.aisafe.usermanagement.application.dto.UserRegistryDTO;
import eapli.aisafe.usermanagement.application.policies.UserPolicy;
import eapli.aisafe.usermanagement.application.policies.UserPolicyFactory;
import eapli.aisafe.usermanagement.domain.UserBuilderHelper;
import eapli.framework.infrastructure.authz.application.UserManagementService;
import eapli.framework.infrastructure.authz.domain.model.Role;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.repositories.UserRepository;

public class SystemUserRegistrationServiceTest {

    @Test
    public void ensureRegisterUserCreatesNewUserWhenUsernameDoesNotExist() {
        // Arrange
        final UserPolicyFactory policyFactory = mock(UserPolicyFactory.class);
        final UserPolicy policy = mock(UserPolicy.class);
        final UserManagementService userService = mock(UserManagementService.class);
        final UserRepository userRepository = mock(UserRepository.class);

        final SystemUser created = buildUser("new.user", "new.user@email.local");
        final UserRegistryDTO dto = dto("new.user", "ADMIN", "new.user@email.local");

        when(userService.userOfIdentity(any())).thenReturn(Optional.empty());
        when(policyFactory.resolvePolicy(Role.valueOf("ADMIN"))).thenReturn(policy);
        when(userService.registerNewUser(any(), any(), any(), any(), any(), anySet(), any())).thenReturn(created);

        final SystemUserRegistrationService subject = new SystemUserRegistrationService(policyFactory, userService,
                userRepository);

        // Act
        final SystemUser result = subject.registerUser(dto);

        // Assert
        assertSame(created, result);
        verify(policy).ensure(dto);
        verify(userService).registerNewUser(any(), any(), any(), any(), any(), anySet(), any());
        verify(userService, never()).activateUser(any());
        verify(userRepository, never()).delete(any());
    }


    @Test(expected = IllegalStateException.class)
    public void ensureRegisterUserRejectsExistingActiveUser() {
        // Arrange
        final UserPolicyFactory policyFactory = mock(UserPolicyFactory.class);
        final UserManagementService userService = mock(UserManagementService.class);
        final UserRepository userRepository = mock(UserRepository.class);

        final SystemUser active = buildUser("active.user", "active.user@email.local");
        when(userService.userOfIdentity(any())).thenReturn(Optional.of(active));

        final SystemUserRegistrationService subject = new SystemUserRegistrationService(policyFactory, userService,
                userRepository);

        // Act
        subject.registerUser(dto("active.user", "ADMIN", "active.user@email.local"));
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureRegisterUserRejectsUnknownRole() {
        // Arrange
        final UserPolicyFactory policyFactory = mock(UserPolicyFactory.class);
        final UserManagementService userService = mock(UserManagementService.class);
        final UserRepository userRepository = mock(UserRepository.class);
        when(userService.userOfIdentity(any())).thenReturn(Optional.empty());
        when(policyFactory.resolvePolicy(any())).thenThrow(new IllegalArgumentException("Unknown role"));

        final SystemUserRegistrationService subject = new SystemUserRegistrationService(policyFactory, userService,
                userRepository);

        // Act
        subject.registerUser(dto("x", "UNKNOWN_ROLE", "x@email.local"));
    }

    @Test(expected = NullPointerException.class)
    public void ensureConstructorRejectsNullPolicyFactory() {
        // Arrange + Act
        new SystemUserRegistrationService(null, mock(UserManagementService.class), mock(UserRepository.class));
    }

    @Test(expected = NullPointerException.class)
    public void ensureConstructorRejectsNullUserManagementService() {
        // Arrange + Act
        new SystemUserRegistrationService(mock(UserPolicyFactory.class), null, mock(UserRepository.class));
    }

    @Test(expected = NullPointerException.class)
    public void ensureConstructorRejectsNullUserRepository() {
        // Arrange + Act
        new SystemUserRegistrationService(mock(UserPolicyFactory.class), mock(UserManagementService.class), null);
    }

    @Test
    public void ensureRegisterUserNormalizesUsernameAndEmailToLowerCase() {
        // Arrange
        final UserPolicyFactory policyFactory = mock(UserPolicyFactory.class);
        final UserPolicy policy = mock(UserPolicy.class);
        final UserManagementService userService = mock(UserManagementService.class);
        final UserRepository userRepository = mock(UserRepository.class);

        final SystemUser created = buildUser("new.user", "new.user@email.local");
        final UserRegistryDTO dto = dto("New.User", "ADMIN", "New.User@Email.Local");

        when(userService.userOfIdentity(eq(eapli.framework.infrastructure.authz.domain.model.Username.valueOf("new.user"))))
                .thenReturn(Optional.empty());
        when(policyFactory.resolvePolicy(Role.valueOf("ADMIN"))).thenReturn(policy);
        when(userService.registerNewUser(eq("new.user"), any(), any(), any(), eq("new.user@email.local"), anySet(), any()))
                .thenReturn(created);

        final SystemUserRegistrationService subject = new SystemUserRegistrationService(policyFactory, userService,
                userRepository);

        // Act
        final SystemUser result = subject.registerUser(dto);

        // Assert
        assertSame(created, result);
        verify(userService).userOfIdentity(eq(eapli.framework.infrastructure.authz.domain.model.Username.valueOf("new.user")));
        verify(userService).registerNewUser(eq("new.user"), any(), any(), any(), eq("new.user@email.local"), anySet(), any());
    }

    private static UserRegistryDTO dto(final String username, final String role, final String email) {
        return new UserRegistryDTO(
                username,
                "Password1",
                "John",
                "Doe",
                email,
                role,
                "+351912345678",
                Collections.emptyList(),
                LocalDate.now().plusMonths(1));
    }

    private static SystemUser buildUser(final String username, final String email) {
        return UserBuilderHelper.builder()
                .withUsername(username)
                .withPassword("Password1")
                .withName("First", "Last")
                .withEmail(email)
                .withRoles(Set.of(Role.valueOf("ADMIN")))
                .build();
    }
}
