package eapli.aisafe.flight.domain.service;

import eapli.aisafe.aircraft.domain.Aircraft;
import eapli.aisafe.aircraft.domain.AircraftRegistration;
import eapli.aisafe.aircraft.repositories.AircraftRepository;
import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.flight.domain.Flight;
import eapli.aisafe.flight.domain.FlightDesignator;
import eapli.aisafe.flight.repositories.FlightRepository;
import eapli.aisafe.flightRoute.domain.FlightRoute;
import eapli.aisafe.flightRoute.domain.RouteCode;
import eapli.aisafe.flightRoute.repositories.FlightRouteRepository;
import eapli.aisafe.pilotmanagement.domain.Pilot;
import eapli.aisafe.pilotmanagement.repositories.PilotRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.general.domain.model.EmailAddress;
import org.junit.Before;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class CreateFlightServiceTest {

    private FlightRepository flightRepo;
    private FlightRouteRepository routeRepo;
    private AircraftRepository aircraftRepo;
    private PilotRepository pilotRepo;
    private TransactionalContext tx;
    private CreateFlightService service;

    @Before
    public void setUp() {
        flightRepo = mock(FlightRepository.class);
        routeRepo = mock(FlightRouteRepository.class);
        aircraftRepo = mock(AircraftRepository.class);
        pilotRepo = mock(PilotRepository.class);
        tx = mock(TransactionalContext.class);

        service = new CreateFlightService(flightRepo, routeRepo, aircraftRepo, pilotRepo, tx);
    }

    @Test
    public void ensureFlightCreationSucceeds() {
        // Arrange
        when(flightRepo.ofIdentity(any(FlightDesignator.class))).thenReturn(Optional.empty());

        Pilot pilot = mock(Pilot.class);
        when(pilot.companyId()).thenReturn(1L);
        when(pilotRepo.findByEmail(any(EmailAddress.class))).thenReturn(Optional.of(pilot));

        FlightRoute route = mock(FlightRoute.class);
        AirTransportCompany routeATC = mock(AirTransportCompany.class);
        when(routeATC.identity()).thenReturn(1L);
        when(route.airTransportCompany()).thenReturn(routeATC);
        when(routeRepo.ofRouteCode(any(RouteCode.class))).thenReturn(Optional.of(route));

        Aircraft aircraft = mock(Aircraft.class);
        AirTransportCompany aircraftATC = mock(AirTransportCompany.class);
        when(aircraftATC.identity()).thenReturn(1L);
        when(aircraft.company()).thenReturn(aircraftATC);
        when(aircraftRepo.ofIdentity(any(AircraftRegistration.class))).thenReturn(Optional.of(aircraft));

        when(aircraft.isDecomissined()).thenReturn(false);
        when(route.isRouteActive(any())).thenReturn(true);

        // Act
        Flight result = service.createFlight("TP123", "TP123", "CS-TPA", "pilot@domain.com");

        // Assert
        assertNotNull(result);
        verify(tx).beginTransaction();
        verify(flightRepo).save(any(Flight.class));
        verify(tx).commit();
        verify(tx, never()).rollback();
    }

    @Test
    public void ensureFlightCreationFailsIfFlightExists() {
        // Arrange
        Flight existingFlight = mock(Flight.class);
        when(flightRepo.ofIdentity(any(FlightDesignator.class))).thenReturn(Optional.of(existingFlight));

        // Act
        try {
            service.createFlight("TP123", "TP123", "CS-TPA", "pilot@domain.com");
            fail("Should have thrown RuntimeException");
        } catch (RuntimeException e) {
            // Assert
            assertTrue(e.getCause() instanceof IllegalArgumentException);
            assertTrue(e.getCause().getMessage().contains("already exists"));
            verify(tx).rollback();
        }
    }

    @Test
    public void ensureFlightCreationFailsIfPilotNotFound() {
        // Arrange
        when(flightRepo.ofIdentity(any(FlightDesignator.class))).thenReturn(Optional.empty());
        when(pilotRepo.findByEmail(any(EmailAddress.class))).thenReturn(Optional.empty());

        // Act
        try {
            service.createFlight("TP123", "TP123", "CS-TPA", "pilot@domain.com");
            fail("Should have thrown RuntimeException");
        } catch (RuntimeException e) {
            // Assert
            assertTrue(e.getCause() instanceof IllegalArgumentException);
            assertTrue(e.getCause().getMessage().contains("Pilot with email"));
            verify(tx).rollback();
        }
    }

    @Test
    public void ensureFlightCreationFailsIfRouteNotFound() {
        // Arrange
        when(flightRepo.ofIdentity(any(FlightDesignator.class))).thenReturn(Optional.empty());
        Pilot pilot = mock(Pilot.class);
        when(pilotRepo.findByEmail(any(EmailAddress.class))).thenReturn(Optional.of(pilot));
        when(routeRepo.ofRouteCode(any(RouteCode.class))).thenReturn(Optional.empty());

        // Act
        try {
            service.createFlight("TP123", "TP123", "CS-TPA", "pilot@domain.com");
            fail("Should have thrown RuntimeException");
        } catch (RuntimeException e) {
            // Assert
            assertTrue(e.getCause() instanceof IllegalArgumentException);
            assertTrue(e.getCause().getMessage().contains("Flight route with code"));
            verify(tx).rollback();
        }
    }

    @Test
    public void ensureFlightCreationFailsIfAircraftNotFound() {
        // Arrange
        when(flightRepo.ofIdentity(any(FlightDesignator.class))).thenReturn(Optional.empty());
        Pilot pilot = mock(Pilot.class);
        when(pilotRepo.findByEmail(any(EmailAddress.class))).thenReturn(Optional.of(pilot));
        FlightRoute route = mock(FlightRoute.class);
        when(routeRepo.ofRouteCode(any(RouteCode.class))).thenReturn(Optional.of(route));
        when(aircraftRepo.ofIdentity(any(AircraftRegistration.class))).thenReturn(Optional.empty());

        // Act
        try {
            service.createFlight("TP123", "TP123", "CS-TPA", "pilot@domain.com");
            fail("Should have thrown RuntimeException");
        } catch (RuntimeException e) {
            // Assert
            assertTrue(e.getCause() instanceof IllegalArgumentException);
            assertTrue(e.getCause().getMessage().contains("Aircraft with registration"));
            verify(tx).rollback();
        }
    }

    @Test
    public void ensureFlightCreationFailsIfPilotRouteATCDoNotMatch() {
        // Arrange
        when(flightRepo.ofIdentity(any(FlightDesignator.class))).thenReturn(Optional.empty());

        Pilot pilot = mock(Pilot.class);
        when(pilot.companyId()).thenReturn(1L);
        when(pilotRepo.findByEmail(any(EmailAddress.class))).thenReturn(Optional.of(pilot));

        FlightRoute route = mock(FlightRoute.class);
        AirTransportCompany routeATC = mock(AirTransportCompany.class);
        when(routeATC.identity()).thenReturn(2L); // Mismatch
        when(route.airTransportCompany()).thenReturn(routeATC);
        when(routeRepo.ofRouteCode(any(RouteCode.class))).thenReturn(Optional.of(route));

        Aircraft aircraft = mock(Aircraft.class);
        AirTransportCompany aircraftATC = mock(AirTransportCompany.class);
        when(aircraftATC.identity()).thenReturn(1L);
        when(aircraft.company()).thenReturn(aircraftATC);
        when(aircraftRepo.ofIdentity(any(AircraftRegistration.class))).thenReturn(Optional.of(aircraft));

        // Act
        try {
            service.createFlight("TP123", "TP123", "CS-TPA", "pilot@domain.com");
            fail("Should have thrown RuntimeException");
        } catch (RuntimeException e) {
            // Assert
            assertTrue(e.getCause() instanceof IllegalArgumentException);
            assertTrue(e.getCause().getMessage().contains("does not match the Route's"));
            verify(tx).rollback();
        }
    }

    @Test
    public void ensureFlightCreationFailsIfPilotAircraftATCDoNotMatch() {
        // Arrange
        when(flightRepo.ofIdentity(any(FlightDesignator.class))).thenReturn(Optional.empty());

        Pilot pilot = mock(Pilot.class);
        when(pilot.companyId()).thenReturn(1L);
        when(pilotRepo.findByEmail(any(EmailAddress.class))).thenReturn(Optional.of(pilot));

        FlightRoute route = mock(FlightRoute.class);
        AirTransportCompany routeATC = mock(AirTransportCompany.class);
        when(routeATC.identity()).thenReturn(1L);
        when(route.airTransportCompany()).thenReturn(routeATC);
        when(routeRepo.ofRouteCode(any(RouteCode.class))).thenReturn(Optional.of(route));

        Aircraft aircraft = mock(Aircraft.class);
        AirTransportCompany aircraftATC = mock(AirTransportCompany.class);
        when(aircraftATC.identity()).thenReturn(2L); // Mismatch
        when(aircraft.company()).thenReturn(aircraftATC);
        when(aircraftRepo.ofIdentity(any(AircraftRegistration.class))).thenReturn(Optional.of(aircraft));

        // Act
        try {
            service.createFlight("TP123", "TP123", "CS-TPA", "pilot@domain.com");
            fail("Should have thrown RuntimeException");
        } catch (RuntimeException e) {
            // Assert
            assertTrue(e.getCause() instanceof IllegalArgumentException);
            assertTrue(e.getCause().getMessage().contains("does not match the Aircraft's"));
            verify(tx).rollback();
        }
    }

    @Test
    public void ensureFlightCreationFailsIfAircraftDecommissioned() {
        // Arrange
        when(flightRepo.ofIdentity(any(FlightDesignator.class))).thenReturn(Optional.empty());

        Pilot pilot = mock(Pilot.class);
        when(pilot.companyId()).thenReturn(1L);
        when(pilotRepo.findByEmail(any(EmailAddress.class))).thenReturn(Optional.of(pilot));

        FlightRoute route = mock(FlightRoute.class);
        AirTransportCompany routeATC = mock(AirTransportCompany.class);
        when(routeATC.identity()).thenReturn(1L);
        when(route.airTransportCompany()).thenReturn(routeATC);
        when(routeRepo.ofRouteCode(any(RouteCode.class))).thenReturn(Optional.of(route));

        Aircraft aircraft = mock(Aircraft.class);
        AirTransportCompany aircraftATC = mock(AirTransportCompany.class);
        when(aircraftATC.identity()).thenReturn(1L);
        when(aircraft.company()).thenReturn(aircraftATC);
        when(aircraftRepo.ofIdentity(any(AircraftRegistration.class))).thenReturn(Optional.of(aircraft));

        when(aircraft.isDecomissined()).thenReturn(true); // Retired
        when(route.isRouteActive(any())).thenReturn(true);

        // Act
        try {
            service.createFlight("TP123", "TP123", "CS-TPA", "pilot@domain.com");
            fail("Should have thrown RuntimeException");
        } catch (RuntimeException e) {
            // Assert
            assertTrue(e.getCause() instanceof RuntimeException);
            assertTrue(e.getCause().getMessage().contains("Aircraft is retired"));
            verify(tx).rollback();
        }
    }

    @Test
    public void ensureFlightCreationFailsIfRouteDeactivated() {
        // Arrange
        when(flightRepo.ofIdentity(any(FlightDesignator.class))).thenReturn(Optional.empty());

        Pilot pilot = mock(Pilot.class);
        when(pilot.companyId()).thenReturn(1L);
        when(pilotRepo.findByEmail(any(EmailAddress.class))).thenReturn(Optional.of(pilot));

        FlightRoute route = mock(FlightRoute.class);
        AirTransportCompany routeATC = mock(AirTransportCompany.class);
        when(routeATC.identity()).thenReturn(1L);
        when(route.airTransportCompany()).thenReturn(routeATC);
        when(routeRepo.ofRouteCode(any(RouteCode.class))).thenReturn(Optional.of(route));

        Aircraft aircraft = mock(Aircraft.class);
        AirTransportCompany aircraftATC = mock(AirTransportCompany.class);
        when(aircraftATC.identity()).thenReturn(1L);
        when(aircraft.company()).thenReturn(aircraftATC);
        when(aircraftRepo.ofIdentity(any(AircraftRegistration.class))).thenReturn(Optional.of(aircraft));

        when(aircraft.isDecomissined()).thenReturn(false);
        when(route.isRouteActive(any())).thenReturn(false); // Deactivated

        // Act
        try {
            service.createFlight("TP123", "TP123", "CS-TPA", "pilot@domain.com");
            fail("Should have thrown RuntimeException");
        } catch (RuntimeException e) {
            // Assert
            assertTrue(e.getCause() instanceof RuntimeException);
            assertTrue(e.getCause().getMessage().contains("The route is deactivated"));
            verify(tx).rollback();
        }
    }
}
