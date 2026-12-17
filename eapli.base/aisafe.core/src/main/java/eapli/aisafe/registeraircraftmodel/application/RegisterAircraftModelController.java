package eapli.aisafe.registeraircraftmodel.application;

import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.enginemodelmanagement.domain.EngineModel;
import eapli.aisafe.enginemodelmanagement.repositories.EngineModelRepository;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.manufacturermanagement.domain.Manufacturer;
import eapli.aisafe.manufacturermanagement.repositories.ManufacturerRepository;
import eapli.aisafe.registeraircraftmodel.DTO.*;
import eapli.aisafe.registeraircraftmodel.domain.ACMFactory;
import eapli.aisafe.registeraircraftmodel.domain.AircraftModel;
import eapli.aisafe.registeraircraftmodel.repositories.AirCraftModelRepository;
import eapli.aisafe.registerweatherdata.domain.WeatherDataFactory;
import eapli.aisafe.usermanagement.domain.AiSafeRoles;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import jakarta.transaction.Transaction;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RegisterAircraftModelController {

    private final AuthorizationService authz;
    private final EngineModelRepository emRepo;
    private final ManufacturerRepository mRepo;
    private final AirCraftModelRepository amRepo;
    private final TransactionalContext transaction;

    public RegisterAircraftModelController(final AuthorizationService authz, final RepositoryFactory repoFactory) {
        this.authz = authz;
        this.transaction = repoFactory.newTransactionalContext();
        this.emRepo = repoFactory.engineModels(transaction);
        this.mRepo = repoFactory.manufacturers(transaction);
        this.amRepo = repoFactory.aircraftModels(transaction);
    }

    public List<EngineModelDTO> getAllEngineModelsOfManufacturer(final long manufacturerId) {

        Optional<Manufacturer> manufacturer = mRepo.ofIdentity(manufacturerId);
        if (manufacturer.isEmpty()) {
            return new ArrayList<>();
        }
        Optional<List<EngineModel>> list = emRepo.findByManufacturerId(manufacturer.get().name());
        EngineModelMapper mapper = new EngineModelMapper();

        return mapper.toDTO(list.orElseGet(ArrayList::new));

    }

    public List<ManufacturerDTO>  getAllManufacturers() {

        List<Manufacturer>  list = (List<Manufacturer>) mRepo.findAll();
        ManufacturerMapper mapper = new ManufacturerMapper();

        return mapper.toDTO(list);

    }

    public boolean createAircraftModel(List<EngineModelDTO> engineModelDTOS,
                               ManufacturerDTO manufacturerDTO,
                               PhysicsDTO physicsDTO,
                               WeightCharacteristicsDTO weightCharacteristicsDTO,
                               String name,
                               String type){

        authz.ensureAuthenticatedUserHasAnyOf(AiSafeRoles.WEATHER_PERSON, AiSafeRoles.ADMIN);

        if (!amRepo.isUniqueCombination(name, manufacturerDTO.name)) {
            throw new IllegalArgumentException("There is already an aircraft model with the same name and manufacturer.");
        }

        Optional<Manufacturer> manufacturer = mRepo.ofIdentity(manufacturerDTO.id);
        List<EngineModel> engineModels = getEngineModelInstances(engineModelDTOS);

        transaction.beginTransaction();

        try {

            ACMFactory factory = new ACMFactory(name, manufacturer.get(),type,
                    engineModels.size(),physicsDTO,weightCharacteristicsDTO,engineModels );

            amRepo.save(factory.build());

            transaction.commit();

        } catch (Exception e) {
            transaction.rollback();
            throw e;
        } finally {
            transaction.close();
        }

        return true;

    }

    private List<EngineModel> getEngineModelInstances(List<EngineModelDTO> engineModelDTOS) {
        List<EngineModel> engineModels = new ArrayList<>();

        for (EngineModelDTO dto : engineModelDTOS) {
            Optional<EngineModel> engineModelOpt = emRepo.ofIdentity(dto.id);
            if (engineModelOpt.isEmpty()) {
                throw new IllegalArgumentException("Engine model with ID " + dto.id + " not found.");
            }
            engineModels.add(engineModelOpt.get());
        }

        return engineModels;

    }

}
