package eapli.aisafe.importbulkweatherdata.importer;

import eapli.aisafe.importbulkweatherdata.dto.WeatherDataRecordDTO;
import org.junit.Assert;
import org.junit.Test;

import java.io.File;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class XlsxWeatherDataImporterTest {

    @Test
    public void shouldImportWeatherDataFromXlsx() throws Exception {
        final File temp = File.createTempFile("weather-data", ".xlsx");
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
                    <row r="3">
                      <c r="A3"><v>121</v></c>
                      <c r="B3"><v>43.840454</v></c>
                      <c r="C3"><v>-9.795711</v></c>
                      <c r="D3"><v>37.052988</v></c>
                      <c r="E3"><v>4.936039</v></c>
                    </row>
                  </sheetData>
                </worksheet>
                """;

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
                    <row r="2">
                      <c r="A2"><v>121</v></c>
                      <c r="B2"><v>43.840454</v></c>
                      <c r="C2"><v>-9.795711</v></c>
                      <c r="D2"><v>40.225</v></c>
                      <c r="E2"><v>-7.9501</v></c>
                      <c r="F2"><v>0</v></c>
                      <c r="G2"><v>1000</v></c>
                      <c r="H2"><v>90</v></c>
                      <c r="I2"><v>28.75</v></c>
                      <c r="J2"><v>46195</v></c>
                    </row>
                  </sheetData>
                </worksheet>
                """;

        try (ZipOutputStream out = new ZipOutputStream(new FileOutputStream(temp), StandardCharsets.UTF_8)) {
            out.putNextEntry(new ZipEntry("xl/worksheets/sheet1.xml"));
            out.write(acaSheetXml.getBytes(StandardCharsets.UTF_8));
            out.closeEntry();

            out.putNextEntry(new ZipEntry("xl/worksheets/sheet2.xml"));
            out.write(weatherSheetXml.getBytes(StandardCharsets.UTF_8));
            out.closeEntry();
        }

        final XlsxWeatherDataImporter importer = new XlsxWeatherDataImporter();
        final List<WeatherDataRecordDTO> records = importer.importData(temp.getAbsolutePath());

        Assert.assertEquals(1, records.size());
        Assert.assertEquals(LocalDate.of(2026, 6, 22), records.getFirst().date);
        Assert.assertEquals(Long.valueOf(121L), records.getFirst().areaCode);
        Assert.assertEquals(28.75, records.getFirst().windSpeed, 0.0001);
    }
}





