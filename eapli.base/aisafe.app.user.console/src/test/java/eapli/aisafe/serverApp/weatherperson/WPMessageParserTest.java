package eapli.aisafe.serverApp.weatherperson;

import eapli.aisafe.app.user.server.server.ProtocolRequest;
import eapli.aisafe.app.user.server.weatherperson.ImportBulkWeatherDataRequest;
import eapli.aisafe.app.user.server.weatherperson.ListAirControlAreasRequest;
import eapli.aisafe.app.user.server.weatherperson.ListWeatherDataRequest;
import eapli.aisafe.app.user.server.weatherperson.RegisterWeatherDataRequest;
import eapli.aisafe.app.user.server.server.CommonAuthRequest;
import eapli.aisafe.app.user.server.weatherperson.WPMessageParser;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class WPMessageParserTest {

    private final WPMessageParser subject = new WPMessageParser();

    @Test
    public void ensureWeatherPersonCommandsAreParsedIntoSpecificRequests() {
        assertTrue(subject.parse("WEATHER_PERSON_AUTH,user,password", null) instanceof CommonAuthRequest);
        assertTrue(subject.parse("REGISTER_WEATHER_DATA,10,90,2026-01-01,1,0,0,1,1", null)
                instanceof RegisterWeatherDataRequest);
        assertTrue(subject.parse("LIST_WEATHER_DATA,2026-01-01,1", null) instanceof ListWeatherDataRequest);
        assertTrue(subject.parse("CONSULT_WEATHER_DATA,2026-01-01,1", null) instanceof ListWeatherDataRequest);
        assertTrue(subject.parse("LIST_AIR_CONTROL_AREAS", null) instanceof ListAirControlAreasRequest);
        assertTrue(subject.parse("IMPORT_BULK_WEATHER_DATA,.csv,YWNhLGRhdGU=", null)
                instanceof ImportBulkWeatherDataRequest);
    }

    @Test
    public void ensureCommandsAreCaseInsensitive() {
        final ProtocolRequest request = subject.parse("list_weather_data,2026-01-01,1", null);

        assertTrue(request instanceof ListWeatherDataRequest);
    }

    @Test
    public void ensureUnknownCommandReturnsBadRequest() {
        final String response = subject.parse("UNKNOWN_COMMAND", null).execute();

        assertEquals("BAD_REQUEST,\"UNKNOWN_COMMAND\",\"Unknown command: UNKNOWN_COMMAND\"\n", response);
    }

    @Test
    public void ensureEmptyInputReturnsBadRequest() {
        final String response = subject.parse("   ", null).execute();

        assertEquals("BAD_REQUEST,\"   \",\"Empty input\"\n", response);
    }
}
