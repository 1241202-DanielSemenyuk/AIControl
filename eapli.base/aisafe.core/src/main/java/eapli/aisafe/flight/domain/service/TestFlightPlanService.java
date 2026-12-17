package eapli.aisafe.flight.domain.service;

import eapli.aisafe.aircraft.domain.Aircraft;
import eapli.aisafe.flight.domain.Flight;
import eapli.aisafe.flight.domain.FlightDesignator;
import eapli.aisafe.flight.domain.FlightPlan;

import eapli.aisafe.flight.dto.FlightSimulationResultDTO;
import eapli.aisafe.flight.imports.dto.FlightPlanDTO;
import eapli.aisafe.flight.repositories.FlightRepository;
import eapli.aisafe.registerweatherdata.domain.WeatherData;
import eapli.framework.domain.repositories.TransactionalContext;

import java.util.Optional;

public class TestFlightPlanService {

    private final FlightRepository flightRepo;
    private final TransactionalContext txCtx;
    private final FlightPlanDSLVerifierService verifierService;
    private final TestFlightPlanDSLSimulatorService simulatorService;

    public TestFlightPlanService(FlightRepository flightRepo, TransactionalContext txCtx) {
        this.flightRepo = flightRepo;
        this.txCtx = txCtx;
        this.verifierService = new FlightPlanDSLVerifierService();
        this.simulatorService = new TestFlightPlanDSLSimulatorService();
    }

    public FlightSimulationResultDTO testFlightPlan(String designator, Long flightPlanId) throws Exception {

        FlightDesignator flightDesignator = new FlightDesignator(designator);

        txCtx.beginTransaction();
        FlightSimulationResultDTO resultDTO = null;

        try {
            Optional<Flight> optFlightTx = flightRepo.findByDesignator(flightDesignator);
            if (optFlightTx.isEmpty()) {
                throw new IllegalArgumentException("Flight not found.");
            }
            Flight flightTx = optFlightTx.get();
            Aircraft aircraft = flightTx.aircraft();

            Optional<FlightPlan> optPlanTx = flightRepo.findFlightPlan(flightDesignator, flightPlanId);
            if (optPlanTx.isEmpty()) {
                throw new IllegalArgumentException("Flight Plan not found.");
            }
            FlightPlan targetPlan = optPlanTx.get();

            try {
                FlightPlanDTO dto = verifierService.verifyFlightPlanContent(targetPlan.content(), targetPlan.type());
                WeatherData weather = targetPlan.weatherDataList().isEmpty() ? null
                        : targetPlan.weatherDataList().iterator().next();
                String combinedJson = FlightSimulationJsonGenerator.generateCombinedJson(aircraft.model(), aircraft.engine(),
                        weather, dto);

                resultDTO = simulatorService.simulateFlight(combinedJson);

                if (resultDTO.success && resultDTO.breguetPassed) {
                    flightTx.approveFlightPlan(targetPlan);
                } else {
                    flightTx.rejectFlightPlan(targetPlan);
                }
            } catch (Exception e) {
                flightTx.rejectFlightPlan(targetPlan);
                resultDTO = new FlightSimulationResultDTO(false, "Validation failed: " + e.getMessage(), false, 0,
                        0, 0, 0, 0);
            }
            flightRepo.save(flightTx);
            txCtx.commit();
        } catch (Exception e) {
            txCtx.rollback();
            throw e;
        }

        if (resultDTO == null) {
            throw new IllegalStateException("Failed to test flight plan.");
        }

        return resultDTO;
    }
}