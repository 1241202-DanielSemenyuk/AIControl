package eapli.aisafe.aircontrolareamanagement.application;

import eapli.aisafe.aircontrolareamanagement.DTO.CoordinateInputDTO;
import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.aircontrolareamanagement.domain.Boundaries;
import eapli.aisafe.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class RegisterAirControlAreaControllerTest {
	private AuthorizationService authz;
	private TransactionalContext tx;
	private AirControlAreaRepository repo;
	private RegisterAirControlAreaController controller;

	@Before
	public void setUp() {
		authz = mock(AuthorizationService.class);
		tx = mock(TransactionalContext.class);
		repo = mock(AirControlAreaRepository.class);
		RepositoryFactory repoFactory = mock(RepositoryFactory.class);

		when(repoFactory.newTransactionalContext()).thenReturn(tx);
		when(repoFactory.airControlAreas(tx)).thenReturn(repo);
		controller = new RegisterAirControlAreaController(authz, repoFactory);
	}

	@Test
	public void ensureControllerCanBeCreated() {
		assertNotNull(controller);
	}

	@Test
	public void ensureAvailableAirControlAreasAreDelegatedToRepository() {
		when(repo.findAll()).thenReturn(Collections.emptyList());

		Iterable<AirControlArea> result = controller.availableAirControlAreas();

		assertNotNull(result);
		verify(authz).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.ADMIN, AiSafeRoles.BACKOFFICE_OPERATOR);
		verify(repo).findAll();
	}

	@Test
	public void ensureSuccessfulRegistrationCommitsTransaction() {
		when(repo.findOverlappingCoordinates(any(Boundaries.class))).thenReturn(false);
		when(repo.save(any(AirControlArea.class))).thenAnswer(invocation -> invocation.getArgument(0));

		boolean result = controller.registerAirControlArea(validInputs());

		assertTrue(result);
		verify(authz).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.ADMIN, AiSafeRoles.BACKOFFICE_OPERATOR);
		verify(tx).beginTransaction();
		verify(tx).commit();
		verify(tx, never()).rollback();
		verify(tx).close();

		final ArgumentCaptor<Boundaries> checked = ArgumentCaptor.forClass(Boundaries.class);
		final ArgumentCaptor<AirControlArea> saved = ArgumentCaptor.forClass(AirControlArea.class);
		verify(repo).findOverlappingCoordinates(checked.capture());
		verify(repo).save(saved.capture());
		assertEquals(checked.getValue(), saved.getValue().boundaries());
	}

	@Test
	public void ensureOverlappingAreaIsRejectedAndRolledBack() {
		when(repo.findOverlappingCoordinates(any(Boundaries.class))).thenReturn(true);

		boolean result = controller.registerAirControlArea(validInputs());

		assertFalse(result);
		verify(authz).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.ADMIN, AiSafeRoles.BACKOFFICE_OPERATOR);
		verify(tx).beginTransaction();
		verify(tx, never()).commit();
		verify(tx).rollback();
		verify(tx).close();
		verify(repo, never()).save(any(AirControlArea.class));
	}

	@Test
	public void ensureExceptionsTriggerRollbackAndClose() {
		when(repo.findOverlappingCoordinates(any(Boundaries.class))).thenReturn(false);
		doThrow(new RuntimeException("Simulated persistence failure.")).when(repo).save(any(AirControlArea.class));

		try {
			controller.registerAirControlArea(validInputs());
			fail("Expected runtime exception to be rethrown");
		} catch (RuntimeException e) {
			assertEquals("Simulated persistence failure.", e.getMessage());
		}

		verify(authz).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.ADMIN, AiSafeRoles.BACKOFFICE_OPERATOR);
		verify(tx).beginTransaction();
		verify(tx, never()).commit();
		verify(tx).rollback();
		verify(tx).close();
		verify(repo).save(any(AirControlArea.class));
	}

	private List<CoordinateInputDTO> validInputs() {
		return Arrays.asList(
				new CoordinateInputDTO(10.0, 10.0, 100),
				new CoordinateInputDTO(10.0, 20.0, 100),
				new CoordinateInputDTO(20.0, 20.0, 100),
				new CoordinateInputDTO(20.0, 10.0, 100)
		);
	}
}
