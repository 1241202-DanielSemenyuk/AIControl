package eapli.aisafe.app.user.server.atcConsole.server;

import eapli.aisafe.aircraft.application.AddAircraftController;
import eapli.aisafe.app.user.server.server.ProtocolRequest;
import eapli.aisafe.enginemodelmanagement.domain.EngineModel;
import eapli.aisafe.infrastructure.persistence.PersistenceContext;
import eapli.aisafe.registeraircraftmodel.domain.AircraftModel;

import java.util.Optional;

public class ListEngineModelsRequest implements ProtocolRequest {

    private final String originalRequest;
    private final String[] arguments;
    private AddAircraftController controller;

    public ListEngineModelsRequest(final String originalRequest, final String[] arguments) {
        this.originalRequest = originalRequest;
        this.arguments = arguments;
    }

    private AddAircraftController getController() {
        if (controller == null) {
            controller = new AddAircraftController();
        }
        return controller;
    }

    /**
     * For testing purposes.
     */
    public void setController(final AddAircraftController controller) {
        this.controller = controller;
    }

    @Override
    public String execute() {
        try {
            if (arguments.length < 1) {
                return ProtocolRequest.ProtocolRequestUtils.buildBadRequest(originalRequest, "Aircraft Model ID is required");
            }

            Long modelId = Long.parseLong(arguments[0]);
            Optional<AircraftModel> modelOpt = PersistenceContext.repositories().aircraftModels().ofIdentity(modelId);

            if (modelOpt.isEmpty()) {
                return ProtocolRequest.ProtocolRequestUtils.buildBadRequest(originalRequest, "Aircraft Model not found");
            }

            final Iterable<EngineModel> engines = getController().getCompatibleEnginesForModel(modelOpt.get());
            final StringBuilder sb = new StringBuilder();
            sb.append("ENGINE_LIST_START\n");
            for (final EngineModel engine : engines) {
                sb.append(String.format("%d,%s,%s\n",
                        engine.identity(),
                        engine.name().toString(),
                        engine.manufacturer().name().toString()));
            }
            sb.append("ENGINE_LIST_END");
            return sb.toString();
        } catch (final Exception e) {
            return ProtocolRequest.ProtocolRequestUtils.buildServerError(originalRequest, e.getMessage());
        }
    }
}
