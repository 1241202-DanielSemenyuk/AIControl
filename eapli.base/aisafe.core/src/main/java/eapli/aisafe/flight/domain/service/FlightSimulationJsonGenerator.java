package eapli.aisafe.flight.domain.service;

import eapli.aisafe.flight.imports.dto.*;
import eapli.aisafe.registeraircraftmodel.domain.AircraftModel;
import eapli.aisafe.enginemodelmanagement.domain.EngineModel;
import eapli.aisafe.registerweatherdata.domain.WeatherData;

public class FlightSimulationJsonGenerator {

    public static String generateCombinedJson(AircraftModel aircraftModel, EngineModel engineModel, WeatherData weatherData, FlightPlanDTO flightPlan) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"AircraftModel\": ").append(generateAircraftJson(aircraftModel, engineModel)).append(",\n");
        sb.append("  \"Wind\": ").append(generateWindJson(weatherData)).append(",\n");
        sb.append("  \"FlightPlan\": ").append(generateFlightPlanJson(flightPlan)).append("\n");
        sb.append("}");
        return sb.toString();
    }

    private static String generateAircraftJson(AircraftModel ac, EngineModel engine) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"name\": \"").append(ac.modelName().toString()).append("\", ");
        sb.append("\"numEngines\": ").append(ac.numEngines()).append(", ");
        sb.append("\"physics\": {");
        sb.append("\"emptyWeight\": ").append(ac.physics().getEmptyWeight()).append(", ");
        sb.append("\"maxTakeOffWeight\": ").append(ac.physics().getMaxTakeOffWeight()).append(", ");
        sb.append("\"maxZeroFuelWeight\": ").append(ac.physics().getMaxZeroFuelWeight()).append(", ");
        sb.append("\"maxFuelCapacity\": ").append(ac.physics().getMaxFuelCapacity()).append(", ");
        sb.append("\"maxPassengerCapacity\": ").append(ac.maxPassengerCapacity());
        sb.append("}, ");
        sb.append("\"weightCharacteristics\": {");
        sb.append("\"dragCoefficient\": ").append(ac.weightCharacteristics().getDragCoefficient()).append(", ");
        sb.append("\"liftCoefficient\": ").append(ac.weightCharacteristics().getLiftCoefficient()).append(", ");
        sb.append("\"wingArea\": ").append(ac.weightCharacteristics().getWingArea()).append(", ");
        sb.append("\"aspectRatio\": ").append(ac.weightCharacteristics().getAspectRatio()).append(", ");
        sb.append("\"serviceCeiling\": ").append(ac.weightCharacteristics().getServiceCeiling()).append(", ");
        sb.append("\"cruiseSpeed\": ").append(ac.weightCharacteristics().getCruiseSpeed()).append(", ");
        sb.append("\"motorizationType\": \"").append(ac.weightCharacteristics().getMotorizationType()).append("\"");
        sb.append("}, ");
        sb.append("\"engines\": [");
        sb.append("{\"name\": \"").append(engine.name().toString()).append("\", ");
        sb.append("\"motorization\": \"").append(engine.motorization().toString().toLowerCase()).append("\", ");
        double powerKN = Double.parseDouble(engine.power().toString()) / 1000.0;
        sb.append("\"power_kN\": ").append(powerKN).append(", ");
        sb.append("\"efficiency\": ").append(engine.efficiency().toString()).append(", ");
        sb.append("\"fuel\": {");
        sb.append("\"name\": \"").append(engine.fuelSpecification().name()).append("\", ");
        sb.append("\"density\": ").append(engine.fuelSpecification().density()).append(", ");
        sb.append("\"specificEnergy\": ").append(engine.fuelSpecification().specificEnergy());
        sb.append("}}");
        sb.append("]");
        sb.append("}");
        return sb.toString();
    }

    private static String generateWindJson(WeatherData windData) {
        if (windData == null) {
            return "{\"speed_knots\": 0.0, \"direction_degrees\": 0.0}";
        }
        return "{\"speed_knots\": " + windData.windSpeed().getWindSpeed() + ", \"direction_degrees\": " + windData.windDirection().getDirection() + "}";
    }

    private static String generateFlightPlanJson(FlightPlanDTO fp) {
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"ID\": \"").append(fp.flightDesignator).append("\", ");
        sb.append("\"Type\": \"").append(fp.type).append("\", ");
        if (fp.route != null && fp.route.routeCode != null) {
            sb.append("\"Route\": \"").append(fp.route.routeCode).append("\", ");
        }
        if (fp.legs != null && !fp.legs.isEmpty()) {
            sb.append("\"DepartureTime\": \"").append(fp.legs.get(0).departure.date).append("\", ");
            sb.append("\"Leg\": [");
            for (int i = 0; i < fp.legs.size(); i++) {
                LegDTO leg = fp.legs.get(i);
                sb.append("{");
                sb.append("\"Departure\": \"").append(leg.departure.airport).append("\", ");
                sb.append("\"Arrival\": \"").append(leg.arrival.airport).append("\", ");
                if (leg.fuel != null) {
                    sb.append("\"Fuel\": {\"Quantity\": ").append(leg.fuel.value).append(", \"Unit\": \"").append(leg.fuel.unit).append("\"}, ");
                }
                
                if (leg.flightProfile != null) {
                    sb.append("\"Flight Profile\": {");
                    if (leg.flightProfile.climb != null) {
                        sb.append("\"Climb\": [");
                        for (int j = 0; j < leg.flightProfile.climb.size(); j++) {
                            ProfilePointDTO pt = leg.flightProfile.climb.get(j);
                            sb.append("{\"Altitude\": {\"Value\": ").append(pt.altitude.value).append(", \"Unit\": \"").append(pt.altitude.unit).append("\"}");
                            if (pt.speed != null && pt.speed.value != null) {
                                sb.append(", \"Speed\": {\"Value\": ").append(pt.speed.value).append(", \"Unit\": \"").append(pt.speed.unit).append("\"}");
                            }
                            if (pt.rate != null && pt.rate.value != null) {
                                sb.append(", \"RateClimb\": {\"Value\": ").append(pt.rate.value).append(", \"Unit\": \"").append(pt.rate.unit).append("\"}");
                            }
                            sb.append("}");
                            if (j < leg.flightProfile.climb.size() - 1) sb.append(", ");
                        }
                        sb.append("], ");
                    }
                    if (leg.flightProfile.descend != null) {
                        sb.append("\"Descend\": [");
                        for (int j = 0; j < leg.flightProfile.descend.size(); j++) {
                            ProfilePointDTO pt = leg.flightProfile.descend.get(j);
                            sb.append("{\"Altitude\": {\"Value\": ").append(pt.altitude.value).append(", \"Unit\": \"").append(pt.altitude.unit).append("\"}");
                            if (pt.speed != null && pt.speed.value != null) {
                                sb.append(", \"Speed\": {\"Value\": ").append(pt.speed.value).append(", \"Unit\": \"").append(pt.speed.unit).append("\"}");
                            }
                            if (pt.rate != null && pt.rate.value != null) {
                                sb.append(", \"RateDescent\": {\"Value\": ").append(pt.rate.value).append(", \"Unit\": \"").append(pt.rate.unit).append("\"}");
                            }
                            sb.append("}");
                            if (j < leg.flightProfile.descend.size() - 1) sb.append(", ");
                        }
                        sb.append("], ");
                    }
                    if (leg.flightProfile.cruise != null) {
                        sb.append("\"Cruise\": {\"Speed\": {\"Value\": ").append(leg.flightProfile.cruise.speed.value).append(", \"Unit\": \"").append(leg.flightProfile.cruise.speed.unit).append("\"}}");
                    }
                    sb.append("}, ");
                }
                
                if (leg.segments != null) {
                    sb.append("\"Segments\": [");
                    for (int j = 0; j < leg.segments.size(); j++) {
                        SegmentDTO seg = leg.segments.get(j);
                        sb.append("{");
                        if (seg.mode != null) {
                            sb.append("\"Mode\": \"").append(seg.mode.toLowerCase()).append("\", ");
                        }
                        sb.append("\"Start\": {\"Latitude\": ").append(seg.start.latitude).append(", \"Longitude\": ").append(seg.start.longitude);
                        if (seg.start.altitude != null) {
                            sb.append(", \"Altitude\": {\"Quantity\": ").append(seg.start.altitude.value).append(", \"Unit\": \"").append(seg.start.altitude.unit).append("\"}");
                        }
                        sb.append("}, ");
                        sb.append("\"End\": {\"Latitude\": ").append(seg.end.latitude).append(", \"Longitude\": ").append(seg.end.longitude);
                        if (seg.end.altitude != null) {
                            sb.append(", \"Altitude\": {\"Quantity\": ").append(seg.end.altitude.value).append(", \"Unit\": \"").append(seg.end.altitude.unit).append("\"}");
                        }
                        sb.append("}");
                        sb.append("}");
                        if (j < leg.segments.size() - 1) sb.append(", ");
                    }
                    sb.append("]");
                }
                sb.append("}");
                if (i < fp.legs.size() - 1) sb.append(", ");
            }
            sb.append("]");
        }
        sb.append("}");
        return sb.toString();
    }
}
