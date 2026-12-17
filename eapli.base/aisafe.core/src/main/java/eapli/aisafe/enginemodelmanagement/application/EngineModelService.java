package eapli.aisafe.enginemodelmanagement.application;

import eapli.aisafe.enginemodelmanagement.domain.AvailableFuels;
import eapli.aisafe.enginemodelmanagement.domain.EngineModel;
import eapli.aisafe.enginemodelmanagement.domain.EngineMotorizationType;
import eapli.aisafe.enginemodelmanagement.domain.FuelSpecification;
import eapli.aisafe.enginemodelmanagement.repositories.EngineModelRepository;
import eapli.aisafe.manufacturermanagement.domain.Manufacturer;
import eapli.aisafe.manufacturermanagement.domain.ManufacturerName;
import eapli.aisafe.manufacturermanagement.repositories.ManufacturerRepository;
import eapli.framework.domain.repositories.TransactionalContext;

/**
 * Domain service for managing engine models.
 */
public class EngineModelService {

    private final EngineModelRepository engineModelRepo;
    private final ManufacturerRepository manufacturerRepo;
    private final TransactionalContext tx;

    public EngineModelService(final EngineModelRepository engineModelRepo,
                              final ManufacturerRepository manufacturerRepo,
                              final TransactionalContext tx) {
        this.engineModelRepo = engineModelRepo;
        this.manufacturerRepo = manufacturerRepo;
        this.tx = tx;
    }

    /**
     * Creates a new engine model in the system.
     *
     * @param name         the name of the engine model.
     * @param manufacturer the name of the manufacturer.
     * @param type         the motorization type.
     * @param power        the power value.
     * @param fuel         the name of the fuel.
     * @param efficiency   the efficiency value.
     * @return the saved engine model.
     * @throws IllegalArgumentException if the manufacturer or fuel does not exist.
     * @throws IllegalStateException    if the engine model already exists for that manufacturer.
     */
    public EngineModel createEngineModel(final String name, final String manufacturer, final EngineMotorizationType type,
                                          final double power, final String fuel, final double efficiency) {
        tx.beginTransaction();
        try {

            ManufacturerName manufacturerName = new ManufacturerName(manufacturer);
            final Manufacturer maker = manufacturerRepo.findByName(manufacturerName)
                    .orElseThrow(() -> new IllegalArgumentException("Manufacturer does not exist: " + manufacturer));
            final FuelSpecification fuelSpecification = AvailableFuels.requireByName(fuel);

            final EngineModel model = EngineModel.create(name, maker, type, power, fuelSpecification, efficiency);


            if (engineModelRepo.findByNameAndManufacturer(model.name(), maker.name()).isPresent()) {
                tx.rollback();
                throw new IllegalStateException("Engine model already exists for that manufacturer.");
            }

            final EngineModel saved = engineModelRepo.save(model);
            tx.commit();
            return saved;
        } catch (Exception e) {
            tx.rollback();
            throw e;
        } finally {
            tx.close();
        }
    }
}
