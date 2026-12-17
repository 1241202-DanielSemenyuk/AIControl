package eapli.aisafe.app.backoffice.console.presentation.authz;

import eapli.aisafe.consultweatherdata.dto.AirControlAreaDTO;
import eapli.aisafe.consultweatherdata.dto.WeatherDataDTO;
import eapli.aisafe.flight.application.InsertWeatherDataController;
import eapli.aisafe.flight.dto.FlightPlanSummaryDTO;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.framework.domain.repositories.IntegrityViolationException;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;
import eapli.framework.presentation.console.SelectWidget;

import java.util.HashSet;
import java.util.Set;

public class InsertWeatherDataUI extends AbstractUI {

    private final InsertWeatherDataController controller = new InsertWeatherDataController(
            AuthzRegistry.authorizationService(), PersistenceContext.repositories());

    @Override
    protected boolean doShow() {
        try {
            final String flightDesignator = Console.readLine("Flight Designator:");

            Iterable<FlightPlanSummaryDTO> draftFlightPlans = controller.getDraftFlightPlans(flightDesignator);

            if (!draftFlightPlans.iterator().hasNext()) {
                System.out.println("No draft flight plans found for this flight.");
                return false;
            }

            System.out.println("\n==== SELECT A DRAFT FLIGHT PLAN ====");
            final String fpHeader = String.format("%-4s %-10s | %-10s | %-20s\n%s", 
                "OPT", "ID", "STATE", "DEPARTURE TIME", "-".repeat(52));
            
            final SelectWidget<FlightPlanSummaryDTO> flightPlanSelector = new SelectWidget<>(fpHeader,
                    draftFlightPlans, new eapli.framework.visitor.Visitor<FlightPlanSummaryDTO>() {
                        @Override
                        public void visit(FlightPlanSummaryDTO dto) {
                            System.out.printf("%-10d | %-10s | %-20s", dto.id, dto.state, dto.departureTime);
                        }
                    });
            flightPlanSelector.show();
            final FlightPlanSummaryDTO selectedFlightPlan = flightPlanSelector.selectedElement();

            if (selectedFlightPlan == null) {
                return false;
            }

            Set<Long> selectedWeatherDataIds = new HashSet<>();
            boolean addMoreFromAnotherAca = true;

            while (addMoreFromAnotherAca) {
                Iterable<AirControlAreaDTO> acas = controller.getAirControlAreas();
                System.out.println("\n==== SELECT AN AIR CONTROL AREA ====");
                final String acaHeader = String.format("%-4s %-10s | %-30s\n%s", 
                    "OPT", "CODE", "AREA NAME", "-".repeat(47));
                
                final SelectWidget<AirControlAreaDTO> acaSelector = new SelectWidget<>(acaHeader, acas,
                        new eapli.framework.visitor.Visitor<AirControlAreaDTO>() {
                            @Override
                            public void visit(AirControlAreaDTO dto) {
                                System.out.printf("%-10d | %-30s", dto.areaCode, dto.name);
                            }
                        });
                acaSelector.show();
                final AirControlAreaDTO selectedAca = acaSelector.selectedElement();

                if (selectedAca != null) {
                    Iterable<WeatherDataDTO> weatherDataList = controller.getWeatherDataForAcaAndFlightPlan(
                            selectedAca.areaCode, selectedFlightPlan.id);

                    if (!weatherDataList.iterator().hasNext()) {
                        System.out.println("No new weather data available for this Air Control Area.");
                    } else {
                        boolean selectingWeather = true;
                        while (selectingWeather) {
                            System.out.println("\n==== SELECT WEATHER DATA TO ADD ====");
                            System.out.println("NOTE: Please type the 'OPT' number (1, 2, 3...) to select, NOT the Weather ID! Type 0 to stop selecting.");
                            
                            final String wdHeader = String.format("%-4s %-10s | %-15s | %-15s | %-15s\n%s", 
                                "OPT", "ID", "DATE", "WIND SPEED", "WIND DIR.", "-".repeat(68));

                            final SelectWidget<WeatherDataDTO> weatherSelector = new SelectWidget<>(
                                    wdHeader, weatherDataList,
                                    new eapli.framework.visitor.Visitor<WeatherDataDTO>() {
                                        @Override
                                        public void visit(WeatherDataDTO wd) {
                                            System.out.printf("%-10d | %-15s | %-15.2f | %-15.2f",
                                                    wd.weatherDataId, wd.day, wd.windSpeed, wd.windDirection);
                                        }
                                    });
                            weatherSelector.show();
                            final WeatherDataDTO selectedWeather = weatherSelector.selectedElement();

                            if (selectedWeather == null) {
                                selectingWeather = false;
                            } else {
                                selectedWeatherDataIds.add(selectedWeather.weatherDataId);
                                System.out.println("Weather Data ID " + selectedWeather.weatherDataId + " selected.");
                            }
                        }
                    }
                }

                String answer = Console
                        .readLine("Do you want to add weather data from another Air Control Area? (y/n)");
                if (!answer.equalsIgnoreCase("y")) {
                    addMoreFromAnotherAca = false;
                }
            }

            if (!selectedWeatherDataIds.isEmpty()) {
                controller.addWeatherInformationToFlightPlan(flightDesignator, selectedFlightPlan.id,
                        selectedWeatherDataIds);
                System.out.println("Weather data added successfully.");
            } else {
                System.out.println("No weather data was selected.");
            }

        } catch (final IntegrityViolationException e) {
            System.out.println("You tried to enter an existing entity.");
        } catch (final Exception e) {
            System.out.println("An error occurred: " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Insert Weather Data in Flight Plan";
    }
}
