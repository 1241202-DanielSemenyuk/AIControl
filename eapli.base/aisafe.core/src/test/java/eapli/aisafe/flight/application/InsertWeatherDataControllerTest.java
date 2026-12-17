package eapli.aisafe.flight.application;

import eapli.aisafe.consultweatherdata.dto.AirControlAreaDTO;
import eapli.aisafe.consultweatherdata.dto.WeatherDataDTO;
import eapli.aisafe.flight.dto.FlightPlanSummaryDTO;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.*;

public class InsertWeatherDataControllerTest {

    private AuthorizationService authzMock;
    private RepositoryFactory repoFactoryMock;
    private InsertWeatherDataController controller;

    @Before
    public void setUp() {
        authzMock = mock(AuthorizationService.class);
        repoFactoryMock = mock(RepositoryFactory.class);
        
        // Ensure newTransactionalContext does not return null for Service init
        when(repoFactoryMock.newTransactionalContext()).thenReturn(null);
        when(repoFactoryMock.flights(any())).thenReturn(null);
        when(repoFactoryMock.airControlAreas(any())).thenReturn(null);
        when(repoFactoryMock.weatherData(any())).thenReturn(null);

        controller = new InsertWeatherDataController(authzMock, repoFactoryMock);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetDraftFlightPlans_NullDesignator() {
        controller.getDraftFlightPlans(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetDraftFlightPlans_EmptyDesignator() {
        controller.getDraftFlightPlans("   ");
    }

    @Test
    public void testGetDraftFlightPlans_ValidAuthzCalled() {
        try {
            controller.getDraftFlightPlans("TP123");
        } catch (Exception ignored) {
            // Service will throw NPE because repos are null, but authz should be called first
        }
        verify(authzMock).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.PILOT);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetWeatherDataForAcaAndFlightPlan_NullAcaId() {
        controller.getWeatherDataForAcaAndFlightPlan(null, 1L);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetWeatherDataForAcaAndFlightPlan_NullFlightPlanId() {
        controller.getWeatherDataForAcaAndFlightPlan(1L, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddWeatherInformationToFlightPlan_NullDesignator() {
        controller.addWeatherInformationToFlightPlan(null, 1L, Collections.singleton(1L));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddWeatherInformationToFlightPlan_EmptyDesignator() {
        controller.addWeatherInformationToFlightPlan("  ", 1L, Collections.singleton(1L));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddWeatherInformationToFlightPlan_NullFlightPlanId() {
        controller.addWeatherInformationToFlightPlan("TP123", null, Collections.singleton(1L));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddWeatherInformationToFlightPlan_NullWeatherDataIds() {
        controller.addWeatherInformationToFlightPlan("TP123", 1L, null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testAddWeatherInformationToFlightPlan_EmptyWeatherDataIds() {
        controller.addWeatherInformationToFlightPlan("TP123", 1L, new HashSet<>());
    }

    @Test
    public void testGetAirControlAreas_ValidAuthzCalled() {
        try {
            controller.getAirControlAreas();
        } catch (Exception ignored) {
        }
        verify(authzMock).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.PILOT);
    }

    @Test
    public void testGetWeatherDataForAcaAndFlightPlan_ValidAuthzCalled() {
        try {
            controller.getWeatherDataForAcaAndFlightPlan(1L, 2L);
        } catch (Exception ignored) {
        }
        verify(authzMock).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.PILOT);
    }

    @Test
    public void testAddWeatherInformationToFlightPlan_ValidAuthzCalled() {
        try {
            controller.addWeatherInformationToFlightPlan("TP123", 1L, Collections.singleton(1L));
        } catch (Exception ignored) {
        }
        verify(authzMock).ensureAuthenticatedUserHasAnyOf(AiSafeRoles.PILOT);
    }
}
