package eapli.aisafe.app.user.atcClientApp.application;

import eapli.aisafe.app.user.atcClientApp.DTO.AircraftProxyDTO;
import eapli.aisafe.app.user.atcClientApp.tcp.ATCClient;

import java.io.IOException;
import java.util.List;

public class ATCProxyAircraftController {
    private final ATCClient client;

    public ATCProxyAircraftController(ATCClient client) {
        this.client = client;
    }

    public String addAircraft(AircraftProxyDTO dto) {
        try {
            client.send(String.format("ADD_AIRCRAFT,%s,%d,%d,%d,%s,%s,%s,%s,%s,%s",
                    dto.registration, dto.firstClassSeats, dto.businessClassSeats, dto.economyClassSeats,
                    dto.manufacturingDate, dto.modelName, dto.manufacturerName, dto.engineName,
                    dto.engineManufacturerName, dto.countryName));
            return client.receive();
        } catch (IOException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    public String decommissionAircraft(String registration) {
        try {
            client.send("DECOMMISSION_AIRCRAFT," + registration);
            return client.receive();
        } catch (IOException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    public List<String> getAircraftModels() {
        try {
            client.send("LIST_AIRCRAFT_MODELS");
            return client.receiveList("MODEL_LIST_START", "MODEL_LIST_END");
        } catch (IOException e) {
            System.err.println("Error listing models: " + e.getMessage());
            return null;
        }
    }

    public List<String> getManufacturers() {
        try {
            client.send("LIST_MANUFACTURERS");
            return client.receiveList("MANUFACTURER_LIST_START", "MANUFACTURER_LIST_END");
        } catch (IOException e) {
            System.err.println("Error listing manufacturers: " + e.getMessage());
            return null;
        }
    }

    public List<String> getCountries() {
        try {
            client.send("LIST_COUNTRIES");
            return client.receiveList("COUNTRY_LIST_START", "COUNTRY_LIST_END");
        } catch (IOException e) {
            System.err.println("Error listing countries: " + e.getMessage());
            return null;
        }
    }

    public List<String> getEngineModels(Long aircraftModelId) {
        try {
            client.send("LIST_ENGINE_MODELS," + aircraftModelId);
            return client.receiveList("ENGINE_LIST_START", "ENGINE_LIST_END");
        } catch (IOException e) {
            System.err.println("Error listing engines: " + e.getMessage());
            return null;
        }
    }

    public List<String> listAircraftFleet() {
        return listAircraftFleet("ALL");
    }

    public List<String> listAircraftFleet(String filter, String... args) {
        try {
            StringBuilder sb = new StringBuilder("LIST_FLEET");
            sb.append(",").append(filter);
            for (String arg : args) {
                sb.append(",").append(arg);
            }
            client.send(sb.toString());
            return client.receiveList("FLEET_LIST_START", "FLEET_LIST_END");
        } catch (IOException e) {
            System.err.println("Error listing fleet: " + e.getMessage());
            return null;
        }
    }
}
