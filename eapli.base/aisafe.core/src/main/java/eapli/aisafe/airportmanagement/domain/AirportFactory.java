package eapli.aisafe.airportmanagement.domain;

import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.framework.domain.model.DomainFactory;

/**
 * Factory/Builder para a entidade Airport, encapsulando a complexidade da sua criação
 * e a instanciação dos respetivos Value Objects.
 */
public class AirportFactory implements DomainFactory<Airport> {

    private AirportName name;
    private IATAAirportCode iata;
    private ICAOAirportCode icao;
    private Coordinates coordinates;
    private Town town;
    private AirControlArea aca;

    /**
     * Recebe os tipos primitivos do Controlador e converte-os imediatamente nos Value Objects do Domínio.
     */
    public AirportFactory withData(final String name, final String iata, final String icao,
                                   final double latitude, final double longitude,
                                   final double elevation, final String townName, final Long countryId) {
        this.name = new AirportName(name);
        this.iata = new IATAAirportCode(iata);
        this.icao = new ICAOAirportCode(icao);

        this.coordinates = new Coordinates(latitude, longitude, elevation);
        this.town = new Town(townName, countryId);

        return this;
    }

    /**
     * Associa o Aeroporto à respetiva Air Control Area (Regra de Negócio obrigatória).
     */
    public AirportFactory linkedTo(final AirControlArea aca) {
        this.aca = aca;
        return this;
    }

    @Override
    public Airport build() {
        // 1. Check if all required data has been provided before building
        if (this.name == null || this.iata == null || this.icao == null ||
                this.coordinates == null || this.town == null || this.aca == null) {
            throw new IllegalStateException("Missing required data to build the Airport.");
        }

        // 2. Build the Aggregate
        return new Airport(this.name, this.iata, this.icao, this.coordinates, this.town, this.aca);
    }
}