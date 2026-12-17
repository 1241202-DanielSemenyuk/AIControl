package eapli.aisafe.serverApp.weatherperson;

import eapli.aisafe.app.user.server.weatherperson.ListAirControlAreasRequest;
import eapli.aisafe.consultweatherdata.application.ConsultWeatherDataController;
import eapli.aisafe.consultweatherdata.dto.AirControlAreaDTO;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ListAirControlAreasRequestTest {

    @Test
    public void ensureArgumentsReturnBadRequest() {
        final String response = new ListAirControlAreasRequest(
                "LIST_AIR_CONTROL_AREAS,unexpected", new String[]{"unexpected"}).execute();

        assertTrue(response.startsWith("BAD_REQUEST:"));
    }

    @Test
    public void ensureAirControlAreasAreReturnedInsideEnvelope() {
        final ConsultWeatherDataController controller = mock(ConsultWeatherDataController.class);
        when(controller.getAirControlAreas()).thenReturn(List.of(
                new AirControlAreaDTO("Porto Control Area", 7L),
                new AirControlAreaDTO("Lisbon Control Area", 8L)));

        final ListAirControlAreasRequest request = new ListAirControlAreasRequest(
                "LIST_AIR_CONTROL_AREAS", new String[0]);
        request.setController(controller);

        final String response = request.execute();

        assertEquals("AIR_CONTROL_AREA_LIST_START\n"
                + "7,Porto Control Area\n"
                + "8,Lisbon Control Area\n"
                + "AIR_CONTROL_AREA_LIST_END", response);
    }
}
