package eapli.aisafe.registercollaborator.application;

import static org.mockito.Mockito.*;

import org.junit.Before;
import org.junit.Test;

import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.airtransportcompany.repositories.AirTransportCompanyRepository;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;

public class ListCustomerCollaboratorsControllerTest {

    private ListCustomerCollaboratorsController controller;
    private AuthorizationService authzMock;
    private AirTransportCompanyRepository companyRepoMock;
    private AirControlAreaRepository areaRepoMock;

    // Novo Mock para o Application Service
    private ListCustomerCollaboratorsService serviceMock;

    @Before
    public void setUp() {
        authzMock = mock(AuthorizationService.class);
        companyRepoMock = mock(AirTransportCompanyRepository.class);
        areaRepoMock = mock(AirControlAreaRepository.class);

        // Mock do nosso serviço orquestrador
        serviceMock = mock(ListCustomerCollaboratorsService.class);

        controller = new ListCustomerCollaboratorsController(authzMock, companyRepoMock, areaRepoMock, serviceMock);
    }

    @Test(expected = IllegalStateException.class)
    public void ensureMustBeAuthorizedToListCompanies() {
        System.out.println("Test: ensureMustBeAuthorizedToListCompanies");

        // Arrange - Forçar o serviço a atirar IllegalStateException
        doThrow(new IllegalStateException("User not authorized")).when(authzMock)
                .ensureAuthenticatedUserHasAnyOf(AiSafeRoles.BACKOFFICE_OPERATOR, AiSafeRoles.ADMIN);

        // Act
        controller.availableCompanies();
    }

    @Test(expected = IllegalStateException.class)
    public void ensureMustBeAuthorizedToListAreas() {
        System.out.println("Test: ensureMustBeAuthorizedToListAreas");

        doThrow(new IllegalStateException("User not authorized")).when(authzMock)
                .ensureAuthenticatedUserHasAnyOf(AiSafeRoles.BACKOFFICE_OPERATOR, AiSafeRoles.ADMIN);

        controller.availableAirControlAreas();
    }

    @Test
    public void ensureControllerDelegatesToCompanyRepository() {
        System.out.println("Test: ensureControllerDelegatesToCompanyRepository");

        // Act
        controller.availableCompanies();

        // Assert - Verifica se foi buscar a lista de companhias para a seleção
        verify(companyRepoMock, times(1)).findAll();
    }

    @Test
    public void ensureControllerDelegatesToAreaRepository() {
        System.out.println("Test: ensureControllerDelegatesToAreaRepository");

        // Act
        controller.availableAirControlAreas();

        // Assert
        verify(areaRepoMock, times(1)).findAll();
    }

    @Test
    public void ensureControllerDelegatesToServiceForCompanyCollaborators() {
        System.out.println("Test: ensureControllerDelegatesToServiceForCompanyCollaborators");

        // Arrange
        AirTransportCompany dummyCompany = mock(AirTransportCompany.class);
        int page = 0;
        int limit = 10;

        // Act
        controller.activeCollaboratorsForCompany(dummyCompany, page, limit);

        // Assert - Verifica se a chamada foi delegada para o Application Service com a paginação correta
        verify(serviceMock, times(1)).activeCollaboratorsForCompany(dummyCompany, page, limit);
    }

    @Test
    public void ensureControllerDelegatesToServiceForAreaCollaborators() {
        System.out.println("Test: ensureControllerDelegatesToServiceForAreaCollaborators");

        // Arrange
        AirControlArea dummyArea = mock(AirControlArea.class);
        int page = 1;
        int limit = 20;

        // Act
        controller.activeCollaboratorsForArea(dummyArea, page, limit);

        // Assert
        verify(serviceMock, times(1)).activeCollaboratorsForArea(dummyArea, page, limit);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureCompanyCannotBeNull() {
        System.out.println("Test: ensureCompanyCannotBeNull");
        controller.activeCollaboratorsForCompany(null, 0, 10);
    }

    @Test(expected = IllegalArgumentException.class)
    public void ensureAreaCannotBeNull() {
        System.out.println("Test: ensureAreaCannotBeNull");
        controller.activeCollaboratorsForArea(null, 0, 10);
    }
}
