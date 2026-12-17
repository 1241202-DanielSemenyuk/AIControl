package eapli.aisafe.serverApp.server;

import eapli.aisafe.app.user.server.atcConsole.server.ATCMessageParser;
import eapli.aisafe.app.user.server.server.MessageParser;
import eapli.aisafe.app.user.server.server.UserAppMessageParserFactory;
import eapli.aisafe.app.user.server.weatherperson.WPMessageParser;
import org.junit.Test;

import static org.junit.Assert.assertTrue;

public class UserAppMessageParserFactoryTest {

    private final UserAppMessageParserFactory factory = new UserAppMessageParserFactory();

    @Test
    public void ensureAtcAuthenticationUsesAtcHandler() {
        MessageParser parser = factory.getParser("ATC_AUTH,atc.collaborator,Password1");
        assertTrue(parser instanceof ATCMessageParser);
    }

    @Test
    public void ensureWeatherPersonAuthenticationUsesWeatherPersonHandler() {
        MessageParser parser = factory.getParser("WEATHER_PERSON_AUTH,weather.person,Password1");
        assertTrue(parser instanceof WPMessageParser);
    }

    @Test
    public void ensureUnknownOrEmptyInputReturnsFallbackParser() {
        MessageParser parserEmpty = factory.getParser("");
        assertTrue(parserEmpty.getClass().getSimpleName().equals("FallbackMessageParser"));
        
        MessageParser parserUnknown = factory.getParser("BLABLABLA,arg1");
        assertTrue(parserUnknown.getClass().getSimpleName().equals("FallbackMessageParser"));
    }
}
