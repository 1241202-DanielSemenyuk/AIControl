package eapli.aisafe.importbulkweatherdata.application;

import eapli.aisafe.aircontrolareamanagement.domain.AirControlArea;
import eapli.aisafe.aircontrolareamanagement.domain.Boundaries;
import eapli.aisafe.aircontrolareamanagement.repositories.AirControlAreaRepository;
import eapli.aisafe.airportmanagement.domain.Coordinates;
import eapli.aisafe.infrastructure.persistence.RepositoryFactory;
import eapli.aisafe.registerweatherdata.repositories.WeatherDataRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Optional;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

public class ImportBulkWeatherDataControllerTest {

    private static final long ACA_ID = 121L;

    @Test
    public void ensureBulkImportSavesAllWeatherDataWhenACAExists() throws Exception {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final AirControlAreaRepository acaRepo = mock(AirControlAreaRepository.class);
        final WeatherDataRepository wdRepo = mock(WeatherDataRepository.class);
        final TransactionalContext tx = mock(TransactionalContext.class);
        final RepositoryFactory repoFactory = mock(RepositoryFactory.class);
        final AirControlArea aca = buildACA();

        when(repoFactory.newTransactionalContext()).thenReturn(tx);
        when(repoFactory.airControlAreas(tx)).thenReturn(acaRepo);
        when(repoFactory.weatherData(tx)).thenReturn(wdRepo);
        when(acaRepo.ofIdentity(ACA_ID)).thenReturn(Optional.of(aca));

        final ImportBulkWeatherDataController subject = new ImportBulkWeatherDataController(authz, repoFactory);
        final File temp = createXlsxFixture(new long[]{ACA_ID, ACA_ID}, new String[]{"2026-05-25", "2026-05-26"});

        final int imported = subject.importWeatherData(temp.getAbsolutePath());

        assertEquals(2, imported);
        verify(authz).ensureAuthenticatedUserHasAnyOf(any(), any());
        verify(acaRepo, times(1)).ofIdentity(ACA_ID);
        verify(tx).beginTransaction();
        verify(tx).commit();
        verify(tx).close();
        verify(wdRepo).saveAll(any());
    }

    @Test
    public void ensureBulkImportStopsImmediatelyIfACADoesNotExist() throws Exception {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final AirControlAreaRepository acaRepo = mock(AirControlAreaRepository.class);
        final WeatherDataRepository wdRepo = mock(WeatherDataRepository.class);
        final TransactionalContext tx = mock(TransactionalContext.class);
        final RepositoryFactory repoFactory = mock(RepositoryFactory.class);

        when(repoFactory.newTransactionalContext()).thenReturn(tx);
        when(repoFactory.airControlAreas(tx)).thenReturn(acaRepo);
        when(repoFactory.weatherData(tx)).thenReturn(wdRepo);
        when(acaRepo.ofIdentity(ACA_ID)).thenReturn(Optional.empty());

        final ImportBulkWeatherDataController subject = new ImportBulkWeatherDataController(authz, repoFactory);
        final File temp = createXlsxFixture(new long[]{ACA_ID}, new String[]{"2026-05-25"});

        try {
            subject.importWeatherData(temp.getAbsolutePath());
            fail("Should throw IllegalArgumentException when ACA does not exist");
        } catch (final IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("does not exist"));
            verify(tx, never()).beginTransaction();
            verify(tx, never()).commit();
            verify(tx, never()).rollback();
            verify(tx, never()).close();
            verify(wdRepo, never()).saveAll(any());
        }
    }

    @Test
    public void ensureBulkImportStopsIfACACoordinatesDoNotMatchTheImportedFile() throws Exception {
        final AuthorizationService authz = mock(AuthorizationService.class);
        final AirControlAreaRepository acaRepo = mock(AirControlAreaRepository.class);
        final WeatherDataRepository wdRepo = mock(WeatherDataRepository.class);
        final TransactionalContext tx = mock(TransactionalContext.class);
        final RepositoryFactory repoFactory = mock(RepositoryFactory.class);

        when(repoFactory.newTransactionalContext()).thenReturn(tx);
        when(repoFactory.airControlAreas(tx)).thenReturn(acaRepo);
        when(repoFactory.weatherData(tx)).thenReturn(wdRepo);
        when(acaRepo.ofIdentity(ACA_ID)).thenReturn(Optional.of(buildDifferentACA()));

        final ImportBulkWeatherDataController subject = new ImportBulkWeatherDataController(authz, repoFactory);
        final File temp = createXlsxFixture(new long[]{ACA_ID}, new String[]{"2026-05-25"});

        try {
            subject.importWeatherData(temp.getAbsolutePath());
            fail("Should throw IllegalArgumentException when ACA coordinates do not match");
        } catch (final IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("coordinates do not match"));
            verify(tx, never()).beginTransaction();
            verify(tx, never()).commit();
            verify(tx, never()).rollback();
            verify(tx, never()).close();
            verify(wdRepo, never()).saveAll(any());
        }
    }


    private AirControlArea buildACA() {
        final Boundaries b = new Boundaries(Arrays.asList(
                new Coordinates(43.840454, -9.795711, 1.0),
                new Coordinates(43.840454, 4.936039, 1.0),
                new Coordinates(37.052988, 4.936039, 1.0),
                new Coordinates(37.052988, -9.795711, 1.0)
        ));
        return new AirControlArea(b);
    }

    private AirControlArea buildDifferentACA() {
        final Boundaries b = new Boundaries(Arrays.asList(
                new Coordinates(0.0, 0.0, 1.0),
                new Coordinates(0.0, 1.0, 1.0),
                new Coordinates(1.0, 1.0, 1.0),
                new Coordinates(1.0, 0.0, 1.0)
        ));
        return new AirControlArea(b);
    }

    private File createXlsxFixture(final long[] acaIds, final String[] dates) throws Exception {
        if (acaIds.length != dates.length) {
            throw new IllegalArgumentException("acaIds and dates must have the same length");
        }

        final File temp = File.createTempFile("weather-data-controller", ".xlsx");
        temp.deleteOnExit();

        final String acaSheetXml = """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
                  <sheetData>
                    <row r="1">
                      <c r="A1" t="inlineStr"><is><t>Air Control Area</t></is></c>
                    </row>
                    <row r="2">
                      <c r="A2" t="inlineStr"><is><t>ID</t></is></c>
                      <c r="B2" t="inlineStr"><is><t>Lat.</t></is></c>
                      <c r="C2" t="inlineStr"><is><t>Long.</t></is></c>
                      <c r="D2" t="inlineStr"><is><t>Lat.</t></is></c>
                      <c r="E2" t="inlineStr"><is><t>Long.</t></is></c>
                    </row>
                    %s
                  </sheetData>
                </worksheet>
                """;

        final StringBuilder acaRows = new StringBuilder();
        for (int i = 0; i < acaIds.length; i++) {
            final long acaId = acaIds[i];
            acaRows.append("<row r=\"").append(i + 3).append("\">")
                    .append("<c r=\"A").append(i + 3).append("\"><v>").append(acaId).append("</v></c>")
                    .append("<c r=\"B").append(i + 3).append("\"><v>43.840454</v></c>")
                    .append("<c r=\"C").append(i + 3).append("\"><v>-9.795711</v></c>")
                    .append("<c r=\"D").append(i + 3).append("\"><v>37.052988</v></c>")
                    .append("<c r=\"E").append(i + 3).append("\"><v>4.936039</v></c>")
                    .append("</row>");
        }

        final String weatherSheetXml = """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
                  <sheetData>
                    <row r="1">
                      <c r="A1" t="inlineStr"><is><t>ACA</t></is></c>
                      <c r="B1" t="inlineStr"><is><t>Lat.</t></is></c>
                      <c r="C1" t="inlineStr"><is><t>Long.</t></is></c>
                      <c r="D1" t="inlineStr"><is><t>Lat.</t></is></c>
                      <c r="E1" t="inlineStr"><is><t>Long.</t></is></c>
                      <c r="F1" t="inlineStr"><is><t>Alt_inf (ft)</t></is></c>
                      <c r="G1" t="inlineStr"><is><t>Alt_Sup (ft)</t></is></c>
                      <c r="H1" t="inlineStr"><is><t>Direction (degree)</t></is></c>
                      <c r="I1" t="inlineStr"><is><t>Value (knot)</t></is></c>
                      <c r="J1" t="inlineStr"><is><t>Day</t></is></c>
                    </row>
                    %s
                  </sheetData>
                </worksheet>
                """;

        final StringBuilder weatherRows = new StringBuilder();
        for (int i = 0; i < acaIds.length; i++) {
            final int rowNumber = i + 2;
            weatherRows.append("<row r=\"").append(rowNumber).append("\">")
                    .append("<c r=\"A").append(rowNumber).append("\"><v>").append(acaIds[i]).append("</v></c>")
                    .append("<c r=\"B").append(rowNumber).append("\"><v>43.840454</v></c>")
                    .append("<c r=\"C").append(rowNumber).append("\"><v>-9.795711</v></c>")
                    .append("<c r=\"D").append(rowNumber).append("\"><v>40.225</v></c>")
                    .append("<c r=\"E").append(rowNumber).append("\"><v>-7.9501</v></c>")
                    .append("<c r=\"F").append(rowNumber).append("\"><v>0</v></c>")
                    .append("<c r=\"G").append(rowNumber).append("\"><v>1000</v></c>")
                    .append("<c r=\"H").append(rowNumber).append("\"><v>90</v></c>")
                    .append("<c r=\"I").append(rowNumber).append("\"><v>28.75</v></c>")
                    .append("<c r=\"J").append(rowNumber).append("\" t=\"inlineStr\"><is><t>")
                    .append(dates[i])
                    .append("</t></is></c>")
                    .append("</row>");
        }

        try (ZipOutputStream out = new ZipOutputStream(new FileOutputStream(temp), StandardCharsets.UTF_8)) {
            out.putNextEntry(new ZipEntry("xl/worksheets/sheet1.xml"));
            out.write(String.format(acaSheetXml, acaRows).getBytes(StandardCharsets.UTF_8));
            out.closeEntry();

            out.putNextEntry(new ZipEntry("xl/worksheets/sheet2.xml"));
            out.write(String.format(weatherSheetXml, weatherRows).getBytes(StandardCharsets.UTF_8));
            out.closeEntry();
        }

        return temp;
    }

}




