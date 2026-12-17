package eapli.aisafe.app.user.server.atcConsole.server;

import eapli.aisafe.aircraft.application.AddAircraftController;
import eapli.aisafe.app.user.server.server.ProtocolRequest;
import eapli.aisafe.registeraircraftmodel.domain.AircraftModel;

public class ListAircraftModelsRequest implements ProtocolRequest {

    private final String originalRequest;

    public ListAircraftModelsRequest(final String originalRequest, final String[] arguments) {
        this.originalRequest = originalRequest;
    }

    @Override
    public String execute() {
        final AddAircraftController controller = new AddAircraftController();

        try {
            final Iterable<AircraftModel> models = controller.getAvailableModels();
            final StringBuilder sb = new StringBuilder();
            sb.append("MODEL_LIST_START\n");
            for (final AircraftModel model : models) {
                sb.append(String.format("%d,%s,%s,%s\n",
                        model.identity(),
                        model.modelName().toString(),
                        model.manufacturer().identity().toString(),
                        model.manufacturer().name().toString()));
            }
            sb.append("MODEL_LIST_END");
            return sb.toString();
        } catch (final Exception e) {
            return ProtocolRequest.ProtocolRequestUtils.buildServerError(originalRequest, e.getMessage());
        }
    }
}
