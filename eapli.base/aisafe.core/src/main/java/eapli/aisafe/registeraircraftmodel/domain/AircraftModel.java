package eapli.aisafe.registeraircraftmodel.domain;

import eapli.aisafe.enginemodelmanagement.domain.EngineModel;
import eapli.aisafe.manufacturermanagement.domain.Manufacturer;
import eapli.framework.domain.model.AggregateRoot;
import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "T_AircraftModel", uniqueConstraints = {
        @UniqueConstraint(name = "uk_aircraft_model_name_manufacturer", columnNames = {"modelName", "manufacturer_id"})
})
public class AircraftModel implements AggregateRoot<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long modelID;
    @Column(nullable = false)
    private ModelName modelName;
    @ManyToOne(optional = false, fetch = FetchType.EAGER)
    @JoinColumn(name = "manufacturer_id", nullable = false)
    private Manufacturer manufacturer;
    @Embedded
    private ModelType modelType;
    private int numEngines;
    @Embedded
    private ACMPhysics  physics;
    @Embedded
    private WeightCharacteristics  weightCharacteristics;
    @ManyToMany
    private List<EngineModel>  engineModelList;

    public AircraftModel() {
        // for ORM
    }

    public AircraftModel(final ModelName modelName, final Manufacturer manufacturer, final ModelType modelType, final int numEngines,
                         final ACMPhysics physics, final WeightCharacteristics weightCharacteristics,
                         final List<EngineModel> engineModelList) {
        if (modelName == null || manufacturer == null || modelType == null || physics == null || weightCharacteristics == null) {
            throw new IllegalArgumentException("Model name, manufacturer, type, physics and weight characteristics cannot be null.");
        }
        if (numEngines <= 0) {
            throw new IllegalArgumentException("Number of engines must be greater than zero.");
        }

        if (engineModelList == null || engineModelList.isEmpty()) {
            throw new IllegalArgumentException("At least one engine model is required.");
        }

        this.modelName = modelName;
        this.manufacturer = manufacturer;
        this.modelType = modelType;
        this.numEngines = numEngines;
        this.physics = physics;
        this.weightCharacteristics = weightCharacteristics;
        this.engineModelList = engineModelList;

    }

    @Override
    public boolean sameAs(final Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof AircraftModel that)) {
            return false;
        }
        return identity() != null && identity().equals(that.identity());
    }

    @Override
    public int compareTo(Long other) {
        return AggregateRoot.super.compareTo(other);
    }

    @Override
    public Long identity() {
        return modelID;
    }

    public ModelName modelName() {
        return modelName;
    }

    public Manufacturer manufacturer() {
        return manufacturer;
    }

    public ModelType modelType() {
        return modelType;
    }

    public int numEngines() {
        return numEngines;
    }

    public ACMPhysics physics() {
        return physics;
    }

    public WeightCharacteristics weightCharacteristics() {
        return weightCharacteristics;
    }

    public List<EngineModel> engineModelList() {
        return List.copyOf(engineModelList);
    }

    public List<EngineModel> compatibleEngines() {
        return engineModelList();
    }

    public int maxPassengerCapacity() {
        // ATENÇÃO: Verifica qual é o nome exato do método de capacidade
        // dentro da tua classe ACMPhysics (pode ser maxCapacity(), capacity(), etc.)
        // Se for diferente, altera aqui:
        return physics().maxPassengerCapacity();
    }

    @Override
    public String toString() {
        return this.modelName.toString();
    }

    @Override
    public boolean hasIdentity(Long id) {
        return AggregateRoot.super.hasIdentity(id);
    }
}
