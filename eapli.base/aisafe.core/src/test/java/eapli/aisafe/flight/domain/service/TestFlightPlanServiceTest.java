package eapli.aisafe.flight.domain.service;

import eapli.aisafe.aircraft.domain.Aircraft;
import eapli.aisafe.flight.domain.Flight;
import eapli.aisafe.flight.domain.FlightPlan;
import eapli.aisafe.flight.dto.FlightSimulationResultDTO;
import eapli.aisafe.flight.imports.dto.FlightPlanDTO;
import eapli.aisafe.flight.repositories.FlightRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.MockitoAnnotations;

import java.util.Optional;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

public class TestFlightPlanServiceTest {

    @Mock
    private FlightRepository flightRepo;

    @Mock
    private TransactionalContext txCtx;

    @Before
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testFlightPlan_RejectsIfFlightNotFound() {
        TestFlightPlanService service = new TestFlightPlanService(flightRepo, txCtx);
        when(flightRepo.findByDesignator(any())).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.testFlightPlan("TP123", 1L));
        verify(txCtx).rollback();
    }

    @Test
    public void testFlightPlan_RejectsIfFlightPlanNotFound() {
        TestFlightPlanService service = new TestFlightPlanService(flightRepo, txCtx);
        Flight flight = mock(Flight.class);
        when(flightRepo.findByDesignator(any())).thenReturn(Optional.of(flight));
        when(flightRepo.findFlightPlan(any(), any())).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> service.testFlightPlan("TP123", 1L));
        verify(txCtx).rollback();
    }

    @Test
    public void testFlightPlan_DslWithError_RejectsFlightPlan() throws Exception {
        // Arrange
        Flight flight = mock(Flight.class);
        FlightPlan plan = mock(FlightPlan.class);
        Aircraft aircraft = mock(Aircraft.class);

        when(flight.aircraft()).thenReturn(aircraft);
        when(flightRepo.findByDesignator(any())).thenReturn(Optional.of(flight));
        when(flightRepo.findFlightPlan(any(), any())).thenReturn(Optional.of(plan));

        try (MockedConstruction<FlightPlanDSLVerifierService> mockedVerifier = mockConstruction(FlightPlanDSLVerifierService.class,
                (mock, context) -> {
                    // DSL Verifier throws an exception to simulate Lexical/Syntactic/Semantic Error
                    when(mock.verifyFlightPlanContent(any(), any())).thenThrow(new IllegalArgumentException("DSL Syntax Error at line 5"));
                });
             MockedConstruction<TestFlightPlanDSLSimulatorService> mockedSimulator = mockConstruction(TestFlightPlanDSLSimulatorService.class)) {

            TestFlightPlanService service = new TestFlightPlanService(flightRepo, txCtx);

            // Act
            FlightSimulationResultDTO result = service.testFlightPlan("TP123", 1L);

            // Assert
            assertFalse(result.success);
            verify(flight).rejectFlightPlan(plan);
            verify(flightRepo).save(flight);
            verify(txCtx).commit();

            // Simulator should never be called since DSL was invalid
            TestFlightPlanDSLSimulatorService simulatorInstance = mockedSimulator.constructed().get(0);
            verifyNoInteractions(simulatorInstance);
        }
    }

    @Test
    public void testFlightPlan_DslValid_SimulatorError_RejectsFlightPlan() throws Exception {
        // Arrange
        Flight flight = mock(Flight.class);
        FlightPlan plan = mock(FlightPlan.class);
        Aircraft aircraft = mock(Aircraft.class);

        when(flight.aircraft()).thenReturn(aircraft);
        when(flightRepo.findByDesignator(any())).thenReturn(Optional.of(flight));
        when(flightRepo.findFlightPlan(any(), any())).thenReturn(Optional.of(plan));

        try (MockedConstruction<FlightPlanDSLVerifierService> mockedVerifier = mockConstruction(FlightPlanDSLVerifierService.class,
                (mock, context) -> {
                    FlightPlanDTO validDto = new FlightPlanDTO(null, null, null, null);
                    when(mock.verifyFlightPlanContent(any(), any())).thenReturn(validDto);
                });
             MockedConstruction<TestFlightPlanDSLSimulatorService> mockedSimulator = mockConstruction(TestFlightPlanDSLSimulatorService.class,
                (mock, context) -> {
                    FlightSimulationResultDTO failedSimResult = new FlightSimulationResultDTO(false, "Crashed", false, 0, 0, 0, 0, 0);
                    when(mock.simulateFlight(any())).thenReturn(failedSimResult);
                });
             org.mockito.MockedStatic<FlightSimulationJsonGenerator> mockedJsonGen = mockStatic(FlightSimulationJsonGenerator.class)) {

            mockedJsonGen.when(() -> FlightSimulationJsonGenerator.generateCombinedJson(any(), any(), any(), any())).thenReturn("{\"valid\": \"json\"}");

            TestFlightPlanService service = new TestFlightPlanService(flightRepo, txCtx);

            // Act
            FlightSimulationResultDTO result = service.testFlightPlan("TP123", 1L);

            // Assert
            assertFalse(result.success);
            verify(flight).rejectFlightPlan(plan);
            verify(flightRepo).save(flight);
            verify(txCtx).commit();

            TestFlightPlanDSLSimulatorService simulatorInstance = mockedSimulator.constructed().get(0);
            verify(simulatorInstance).simulateFlight(any());
        }
    }

    @Test
    public void testFlightPlan_DslValid_SimulatorSuccess_ApprovesFlightPlan() throws Exception {
        // Arrange
        Flight flight = mock(Flight.class);
        FlightPlan plan = mock(FlightPlan.class);
        Aircraft aircraft = mock(Aircraft.class);

        when(flight.aircraft()).thenReturn(aircraft);
        when(flightRepo.findByDesignator(any())).thenReturn(Optional.of(flight));
        when(flightRepo.findFlightPlan(any(), any())).thenReturn(Optional.of(plan));

        try (MockedConstruction<FlightPlanDSLVerifierService> mockedVerifier = mockConstruction(FlightPlanDSLVerifierService.class,
                (mock, context) -> {
                    FlightPlanDTO validDto = new FlightPlanDTO(null, null, null, null);
                    when(mock.verifyFlightPlanContent(any(), any())).thenReturn(validDto);
                });
             MockedConstruction<TestFlightPlanDSLSimulatorService> mockedSimulator = mockConstruction(TestFlightPlanDSLSimulatorService.class,
                (mock, context) -> {
                    FlightSimulationResultDTO successSimResult = new FlightSimulationResultDTO(true, "", true, 1000, 5000, 1000, 10000, 3600);
                    when(mock.simulateFlight(any())).thenReturn(successSimResult);
                });
             org.mockito.MockedStatic<FlightSimulationJsonGenerator> mockedJsonGen = mockStatic(FlightSimulationJsonGenerator.class)) {

            mockedJsonGen.when(() -> FlightSimulationJsonGenerator.generateCombinedJson(any(), any(), any(), any())).thenReturn("{\"valid\": \"json\"}");

            TestFlightPlanService service = new TestFlightPlanService(flightRepo, txCtx);

            // Act
            FlightSimulationResultDTO result = service.testFlightPlan("TP123", 1L);

            // Assert
            assertTrue(result.success);
            assertTrue(result.breguetPassed);

            // Ensure it approves the plan
            verify(flight).approveFlightPlan(plan);
            verify(flightRepo).save(flight);
            verify(txCtx).commit();

            TestFlightPlanDSLSimulatorService simulatorInstance = mockedSimulator.constructed().get(0);
            verify(simulatorInstance).simulateFlight(any());
        }
    }
}
