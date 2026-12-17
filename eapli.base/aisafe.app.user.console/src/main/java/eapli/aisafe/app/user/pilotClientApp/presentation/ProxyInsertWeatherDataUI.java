package eapli.aisafe.app.user.pilotClientApp.presentation;

import eapli.aisafe.app.user.pilotClientApp.application.PilotProxyFlightController;
import eapli.aisafe.app.user.pilotClientApp.application.PilotProxyConsultController;
import eapli.aisafe.app.user.pilotClientApp.application.PilotProxyInsertController;
import eapli.aisafe.app.user.weatherpersonClientApp.DTO.AirControlAreaDTO;
import eapli.aisafe.app.user.weatherpersonClientApp.DTO.WeatherDataDTO;
import eapli.framework.io.util.Console;
import eapli.framework.presentation.console.AbstractUI;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import eapli.aisafe.app.user.pilotClientApp.DTO.FlightPlanDTO;

public class ProxyInsertWeatherDataUI extends AbstractUI {

    private final PilotProxyFlightController flightController;
    private final PilotProxyConsultController consultController;
    private final PilotProxyInsertController insertController;

    public ProxyInsertWeatherDataUI(PilotProxyFlightController flightController,
                                    PilotProxyConsultController consultController,
                                    PilotProxyInsertController insertController) {
        this.flightController = flightController;
        this.consultController = consultController;
        this.insertController = insertController;
    }

    @Override
    protected boolean doShow() {
        try {
            final String flightDesignator = Console.readLine("Flight Designator:");

            List<FlightPlanDTO> draftPlans = flightController.getDraftFlightPlans(flightDesignator);
            if (draftPlans.isEmpty()) {
                System.out.println("No draft flight plans found for this flight.");
                return false;
            }

            System.out.println("\n==== SELECT A DRAFT FLIGHT PLAN ====");
            final String fpHeader = String.format("%-4s %-10s | %-10s | %-20s\n%s",
                    "OPT", "ID", "STATE", "DEPARTURE TIME", "-".repeat(52));
            System.out.println(fpHeader);

            for (int i = 0; i < draftPlans.size(); i++) {
                FlightPlanDTO p = draftPlans.get(i);
                System.out.printf("%-4d %-10s | %-10s | %-20s%n", (i + 1), p.id, p.state, p.departureTime);
            }
            int planChoice = Console.readInteger("Option: ");
            if (planChoice < 1 || planChoice > draftPlans.size()) return false;
            Long selectedFlightPlanId = Long.parseLong(draftPlans.get(planChoice - 1).id);

            Set<Long> selectedWeatherDataIds = new HashSet<>();
            boolean addMoreFromAnotherAca = true;

            while (addMoreFromAnotherAca) {
                List<AirControlAreaDTO> acas = consultController.getAirControlAreas();
                if (acas.isEmpty()) {
                    System.out.println("No ACAs found.");
                    break;
                }
                System.out.println("\n==== SELECT AN AIR CONTROL AREA ====");
                final String acaHeader = String.format("%-4s %-10s | %-30s\n%s",
                        "OPT", "CODE", "AREA NAME", "-".repeat(47));
                System.out.println(acaHeader);

                for (int i = 0; i < acas.size(); i++) {
                    System.out.printf("%-4d %-10d | %-30s%n", (i + 1), acas.get(i).areaCode, acas.get(i).name);
                }
                int acaChoice = Console.readInteger("Option: ");
                if (acaChoice >= 1 && acaChoice <= acas.size()) {
                    AirControlAreaDTO selectedAca = acas.get(acaChoice - 1);

                    List<WeatherDataDTO> weatherDataList = insertController.getWeatherDataForAcaAndFlightPlan(
                            selectedAca.areaCode, selectedFlightPlanId);

                    if (weatherDataList.isEmpty()) {
                        System.out.println("No new weather data available for this Air Control Area.");
                    } else {
                        boolean selectingWeather = true;
                        while (selectingWeather) {
                            System.out.println("\n==== SELECT WEATHER DATA TO ADD ====");
                            System.out.println("NOTE: Please type the 'OPT' number (1, 2, 3...) to select, NOT the Weather ID! Type 0 to stop selecting.");

                            final String wdHeader = String.format("%-4s %-10s | %-15s | %-15s | %-15s\n%s",
                                    "OPT", "ID", "DATE", "WIND SPEED", "WIND DIR.", "-".repeat(68));
                            System.out.println(wdHeader);

                            for (int i = 0; i < weatherDataList.size(); i++) {
                                WeatherDataDTO wd = weatherDataList.get(i);
                                System.out.printf("%-4d %-10s | %-15s | %-15.2f | %-15.2f%n",
                                        (i + 1), wd.weatherDataId, wd.day, wd.windSpeed, wd.windDirection);
                            }

                            int wdChoice = Console.readInteger("Option: ");
                            if (wdChoice < 1 || wdChoice > weatherDataList.size()) {
                                selectingWeather = false;
                            } else {
                                WeatherDataDTO selectedWeather = weatherDataList.get(wdChoice - 1);
                                selectedWeatherDataIds.add(selectedWeather.weatherDataId);
                                System.out.println("Weather Data ID " + selectedWeather.weatherDataId + " selected.");
                            }
                        }
                    }
                }

                String answer = Console.readLine("Do you want to add weather data from another Air Control Area? (y/n)");
                if (!answer.equalsIgnoreCase("y")) {
                    addMoreFromAnotherAca = false;
                }
            }

            if (!selectedWeatherDataIds.isEmpty()) {
                insertController.addWeatherInformationToFlightPlan(flightDesignator, selectedFlightPlanId, selectedWeatherDataIds);
                System.out.println("Weather data added successfully.");
            } else {
                System.out.println("No weather data was selected.");
            }

        } catch (final Exception e) {
            System.out.println("An error occurred remotely: " + e.getMessage());
        }

        return false;
    }

    @Override
    public String headline() {
        return "Insert Weather Data in Flight Plan";
    }
}
