package eapli.aisafe.aircraft.domain.service;

import eapli.aisafe.aircraft.domain.*;
import eapli.aisafe.aircraft.repositories.AircraftRepository;
import eapli.aisafe.airtransportcompany.domain.AirTransportCompany;
import eapli.aisafe.countrymanagement.domain.Country;
import eapli.aisafe.enginemodelmanagement.domain.EngineModel;
import eapli.aisafe.registeraircraftmodel.domain.AircraftModel;

import java.time.LocalDate;

/**
 * Domain Service responsible for orchestrating the Aircraft registration process.
 * Enforces global invariants like Registration Uniqueness (AC3).
 */
public class AircraftRegistrationService {

    private final AircraftRepository repo;
    private final AircraftFactory factory;

    // Construtor usado no teu teste e pelo Controller
    public AircraftRegistrationService(AircraftRepository repo) {
        this.repo = repo;
        this.factory = new AircraftFactory();
    }

    /**
     * Orchestrates the creation of an aircraft.
     */
    public Aircraft registerAircraft(String registrationStr, AirTransportCompany company,
                                     AircraftModel model, EngineModel engine,
                                     Country country, int firstClassSeats,
                                     int businessClassSeats, int economyClassSeats,
                                     LocalDate mfgDate) {

        // Instancia logo o Value Object para poder pesquisar a unicidade
        AircraftRegistration registrationVO = new AircraftRegistration(registrationStr);

        // 1. Garantir Invariante Global (AC3): Matrícula Única
        if (repo.containsOfIdentity(registrationVO)) {
            throw new IllegalArgumentException("Aircraft Registration already exists in the system.");
        }

        // 2. Delegar a criação para a Factory usando o padrão Fluent Builder
        factory.withData(registrationStr, firstClassSeats, businessClassSeats, economyClassSeats, mfgDate)
                .linkedTo(company, model, engine, country);

        // A Factory vai validar as regras locais (AC2 e AC6) dentro do build()
        Aircraft newAircraft = factory.build();

        // 3. Persistir o agregado
        return repo.save(newAircraft);
    }
}