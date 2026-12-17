package eapli.aisafe.airtransportcompany.application;

import eapli.aisafe.airtransportcompany.DTO.AirTransportCompanyDTO;
import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.airtransportcompany.repositories.AirTransportCompanyRepository;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class RegisterAirTransportCompanyControllerTest {
	private AuthorizationService authz;
	private TransactionalContext tx;
	private AirTransportCompanyRepository repo;
	private AirTransportCompanyController controller;

	@Before
	public void setUp() {
		authz = mock(AuthorizationService.class);
		tx = mock(TransactionalContext.class);
		repo = mock(AirTransportCompanyRepository.class);
		RepositoryFactory repoFactory = mock(RepositoryFactory.class);

		when(repoFactory.newTransactionalContext()).thenReturn(tx);
		when(repoFactory.airTransportCompanies(tx)).thenReturn(repo);
		controller = new AirTransportCompanyController(authz, repoFactory);
	}

	@Test
	public void ensureControllerCanBeCreated() {
		assertNotNull(controller);
	}

	@Test
	public void ensureAvailableAirTransportCompaniesAreDelegatedToRepository() {
		when(repo.findAll()).thenReturn(Collections.emptyList());

		Iterable<AirTransportCompany> result = controller.availableAirTransportCompanies();

		assertNotNull(result);
		verify(authz).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.ADMIN, AiSafeRoles.BACKOFFICE_OPERATOR);
		verify(repo).findAll();
	}

	@Test
	public void ensureSuccessfulRegistrationCommitsTransaction() {
		when(repo.verifyVOsUniqueness(any(), any(), any())).thenReturn(true);
		when(repo.save(any(AirTransportCompany.class))).thenAnswer(invocation -> invocation.getArgument(0));

		boolean result = controller.registerAirTransportCompany(validDTO());

		assertTrue(result);
		verify(authz).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.ADMIN, AiSafeRoles.BACKOFFICE_OPERATOR);
		verify(repo).verifyVOsUniqueness(any(), any(), any());
		verify(repo).save(any(AirTransportCompany.class));
		verify(tx).beginTransaction();
		verify(tx).commit();
		verify(tx, never()).rollback();
		verify(tx).close();
	}

	@Test
	public void ensureDuplicateIsRejectedAndRolledBack() {
		when(repo.verifyVOsUniqueness(any(), any(), any())).thenReturn(false);

		boolean result = controller.registerAirTransportCompany(validDTO());

		assertFalse(result);
		verify(authz).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.ADMIN, AiSafeRoles.BACKOFFICE_OPERATOR);
		verify(repo).verifyVOsUniqueness(any(), any(), any());
		verify(repo, never()).save(any(AirTransportCompany.class));
		verify(tx).beginTransaction();
		verify(tx, never()).commit();
		verify(tx).rollback();
		verify(tx).close();
	}

	@Test
	public void ensureExceptionsTriggerRollbackAndClose() {
		when(repo.verifyVOsUniqueness(any(), any(), any())).thenReturn(true);
		doThrow(new RuntimeException("Simulated persistence failure.")).when(repo).save(any(AirTransportCompany.class));

		try {
			controller.registerAirTransportCompany(validDTO());
			fail("Expected runtime exception to be rethrown");
		} catch (RuntimeException e) {
			assertEquals("Simulated persistence failure.", e.getMessage());
		}

		verify(authz).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.ADMIN, AiSafeRoles.BACKOFFICE_OPERATOR);
		verify(repo).verifyVOsUniqueness(any(), any(), any());
		verify(repo).save(any(AirTransportCompany.class));
		verify(tx).beginTransaction();
		verify(tx, never()).commit();
		verify(tx).rollback();
		verify(tx).close();
	}

	private AirTransportCompanyDTO validDTO() {
		return new AirTransportCompanyDTO("TAP Portugal", "TP", "TAP");
	}
}


