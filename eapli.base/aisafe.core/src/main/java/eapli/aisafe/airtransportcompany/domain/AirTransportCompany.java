package eapli.aisafe.airtransportcompany.domain;

import eapli.framework.domain.model.AggregateRoot;
import jakarta.persistence.*;

import java.util.Objects;

@Entity
public class AirTransportCompany implements AggregateRoot<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Embedded
    private CompanyName name;
    @Embedded
    @AttributeOverride(name = "code", column = @Column(name = "iata_code", unique = true, nullable = false))
    private IATACompanyCode iataCode;

    @Embedded
    @AttributeOverride(name = "code", column = @Column(name = "icao_code", unique = true, nullable = false))
    private ICAOCompanyCode icaoCode;


    protected AirTransportCompany() {}

    public AirTransportCompany(CompanyName name, IATACompanyCode iata, ICAOCompanyCode icao){
        this.name = name;
        this.iataCode = iata;
        this.icaoCode = icao;
    }



    @Override
    public boolean sameAs(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof AirTransportCompany that)) {
            return false;
        }

        return identity() != null && Objects.equals(identity(), that.identity());
    }

    @Override
    public Long identity() {
        return id;
    }

    public CompanyName name(){return this.name;}
    public IATACompanyCode iataCode(){return this.iataCode;}
    public ICAOCompanyCode icaoCode(){return this.icaoCode;}
}