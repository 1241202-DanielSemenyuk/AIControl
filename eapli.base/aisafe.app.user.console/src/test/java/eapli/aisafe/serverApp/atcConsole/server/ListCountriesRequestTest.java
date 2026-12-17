package eapli.aisafe.serverApp.atcConsole.server;

import eapli.aisafe.aircraft.application.AddAircraftController;
import eapli.aisafe.app.user.server.atcConsole.server.ListCountriesRequest;
import eapli.aisafe.countrymanagement.domain.Country;
import eapli.aisafe.countrymanagement.domain.CountryName;
import org.junit.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class ListCountriesRequestTest {

    // ── Good-request tests ───────────────────────────────────────────────────

    @Test
    public void ensureListCountriesWithNoCountriesReturnsEmptyEnvelope() {
        // Arrange
        final AddAircraftController mockController = mock(AddAircraftController.class);
        when(mockController.getAvailableCountries()).thenReturn(Collections.emptyList());

        final ListCountriesRequest request =
                new ListCountriesRequest("LIST_COUNTRIES", new String[0]);
        request.setController(mockController);

        // Act
        final String response = request.execute();

        // Assert
        assertEquals("COUNTRY_LIST_START\nCOUNTRY_LIST_END", response);
    }

    @Test
    public void ensureListCountriesReturnsFormattedCountryLines() {
        // Arrange
        final AddAircraftController mockController = mock(AddAircraftController.class);
        final Country mockCountry = mock(Country.class);
        final CountryName countryName = new CountryName("Portugal");
        when(mockCountry.identity()).thenReturn(1L);
        when(mockCountry.name()).thenReturn(countryName);
        when(mockController.getAvailableCountries()).thenReturn(List.of(mockCountry));

        final ListCountriesRequest request =
                new ListCountriesRequest("LIST_COUNTRIES", new String[0]);
        request.setController(mockController);

        // Act
        final String response = request.execute();

        // Assert
        assertTrue(response.startsWith("COUNTRY_LIST_START\n"));
        assertTrue(response.contains("1,Portugal"));
        assertTrue(response.endsWith("COUNTRY_LIST_END"));
    }
}
