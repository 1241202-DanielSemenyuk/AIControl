package eapli.aisafe.airportmanagement.domain;

import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.flightRoute.DTO.AirportDTO;
import eapli.aisafe.flightRoute.DTO.AirportDTOMapper;
import eapli.framework.domain.model.AggregateRoot;
import eapli.framework.representations.dto.DTOable;
import jakarta.persistence.*;

@Entity
public class Airport implements AggregateRoot<Long>, DTOable<AirportDTO> {

    // Surrogate Key as defined in the design decisions
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "name", column = @Column(name = "airport_name", nullable = false))
    })
    private AirportName name;

    // Overriding the column name to avoid conflicts and enforcing global uniqueness
    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "code", column = @Column(name = "iata_code", unique = true, nullable = false))
    })
    private IATAAirportCode iata;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "code", column = @Column(name = "icao_code", unique = true, nullable = false))
    })
    private ICAOAirportCode icao;

    @Embedded
    private Coordinates coordinates;

    @Embedded
    @AttributeOverrides({
            @AttributeOverride(name = "name", column = @Column(name = "town_name", nullable = false)),
            @AttributeOverride(name = "countryId", column = @Column(name = "country_id", nullable = false))
    })
    private Town town;

    // Mandatory association with AirControlArea
    @ManyToOne(optional = false)
    private AirControlArea airControlArea;

    // Empty constructor required by JPA ORM
    protected Airport() {
    }

    public Airport(final AirportName name, final IATAAirportCode iata, final ICAOAirportCode icao,
                   final Coordinates coordinates, final Town town, final AirControlArea airControlArea) {

        // Invariant Check 1: Mandatory components presence
        if (name == null || iata == null || icao == null || coordinates == null || town == null) {
            throw new IllegalArgumentException("Airport components (Name, IATA, ICAO, Coordinates, Town) cannot be null.");
        }

        if (airControlArea == null) {
            throw new IllegalArgumentException("An Airport must be mandatory associated with exactly one existing Air Control Area.");
        }

        // Invariant Check 2: Strict validation for geographic boundaries (US052 & US050 Client Request)
        if (!airControlArea.contains(coordinates)) {
            throw new IllegalArgumentException("Airport coordinates must be geographically within the boundaries of the associated Air Control Area.");
        }

        this.name = name;
        this.iata = iata;
        this.icao = icao;
        this.coordinates = coordinates;
        this.town = town;
        this.airControlArea = airControlArea;
    }

    @Override
    public boolean sameAs(Object other) {
        if (!(other instanceof Airport)) {
            return false;
        }
        final Airport that = (Airport) other;
        if (this == that) {
            return true;
        }
        return identity().equals(that.identity());
    }

    @Override
    public Long identity() {
        return this.id;
    }

    public IATAAirportCode iata() {
        return this.iata;
    }

    public ICAOAirportCode icao() {
        return this.icao;
    }

    public Town town() {
        return this.town;
    }

    @Override
    public AirportDTO toDTO() {
        return new AirportDTOMapper().toDTO(this);
    }
}
