package eapli.aisafe.serverApp.atcConsole.server;

import eapli.aisafe.aircraft.application.ListFleetController;
import eapli.aisafe.app.user.server.atcConsole.server.ListManufacturersRequest;
import eapli.aisafe.registeraircraftmodel.DTO.ManufacturerDTO;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ListManufacturersRequestTest {

    @Test
    public void ensureListManufacturersUsesControllerOutputFormat() {
        final ListFleetController controller = mock(ListFleetController.class);
        when(controller.getManufacturers()).thenReturn(Collections.emptyList());

        final ListManufacturersRequest request = new ListManufacturersRequest("LIST_MANUFACTURERS", new String[0]);
        request.setController(controller);

        final String response = request.execute();

        assertEquals("MANUFACTURER_LIST_START\nMANUFACTURER_LIST_END", response);
    }

    @Test
    public void ensureListManufacturersReturnsData() {
        final ListFleetController controller = mock(ListFleetController.class);
        final ManufacturerDTO dto = new ManufacturerDTO(1L, "Boeing", "USA");
        when(controller.getManufacturers()).thenReturn(Collections.singletonList(dto));

        final ListManufacturersRequest request = new ListManufacturersRequest("LIST_MANUFACTURERS", new String[0]);
        request.setController(controller);

        final String response = request.execute();

        assertEquals("MANUFACTURER_LIST_START\n1,Boeing,USA\nMANUFACTURER_LIST_END", response);
    }
}
