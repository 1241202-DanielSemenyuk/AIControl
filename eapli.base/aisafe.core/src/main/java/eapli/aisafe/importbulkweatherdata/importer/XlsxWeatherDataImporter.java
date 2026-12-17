package eapli.aisafe.importbulkweatherdata.importer;

import eapli.aisafe.importbulkweatherdata.dto.WeatherDataRecordDTO;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public class XlsxWeatherDataImporter implements WeatherDataImporter {

    private record AcaMetadata(Long areaCode, double topLeftLat, double topLeftLon,
                               double bottomRightLat, double bottomRightLon) {
    }

    @Override
    public String formatName() {
        return "XLSX";
    }

    @Override
    public Set<String> supportedExtensions() {
        return Set.of(".xlsx");
    }

    @Override
    public List<WeatherDataRecordDTO> importData(final String filePath) {
        final List<WeatherDataRecordDTO> out = new ArrayList<>();

        try (ZipFile zipFile = new ZipFile(filePath)) {
            final List<String> sharedStrings = readSharedStrings(zipFile);
            final Document acaSheet = readXml(zipFile, "xl/worksheets/sheet1.xml");
            final AcaMetadata aca = parseAcaMetadata(acaSheet, sharedStrings);
            final Document weatherSheet = readXml(zipFile, "xl/worksheets/sheet2.xml");
            final NodeList weatherRows = weatherSheet.getElementsByTagNameNS("http://schemas.openxmlformats.org/spreadsheetml/2006/main", "row");

            for (int i = 0; i < weatherRows.getLength(); i++) {
                final Element row = (Element) weatherRows.item(i);
                final WeatherDataRecordDTO dto = parseWeatherRow(row, sharedStrings, aca);
                if (dto != null) {
                    out.add(dto);
                }
            }
        } catch (final IOException e) {
            throw new RuntimeException("Failed to read XLSX file: " + filePath, e);
        }

        return out;
    }

    private AcaMetadata parseAcaMetadata(final Document acaSheet, final List<String> sharedStrings) {
        final NodeList rows = acaSheet.getElementsByTagNameNS("http://schemas.openxmlformats.org/spreadsheetml/2006/main", "row");

        for (int i = 0; i < rows.getLength(); i++) {
            final Map<Integer, String> cells = readRowCells((Element) rows.item(i), sharedStrings);
            final String acaRaw = cells.get(0);
            if (acaRaw == null || acaRaw.isBlank()) {
                continue;
            }

            final String normalized = acaRaw.trim();
            if (!normalized.matches("\\d+")) {
                continue; // headers and labels
            }

            return new AcaMetadata(
                    Long.parseLong(normalized),
                    Double.parseDouble(cells.get(1)),
                    Double.parseDouble(cells.get(2)),
                    Double.parseDouble(cells.get(3)),
                    Double.parseDouble(cells.get(4))
            );
        }

        throw new IllegalArgumentException("No ACA metadata row found in sheet1.");
    }

    private List<String> readSharedStrings(final ZipFile zipFile) throws IOException {
        final ZipEntry entry = zipFile.getEntry("xl/sharedStrings.xml");
        if (entry == null) {
            return List.of();
        }

        final Document shared = readXml(zipFile, "xl/sharedStrings.xml");
        final NodeList items = shared.getElementsByTagNameNS("http://schemas.openxmlformats.org/spreadsheetml/2006/main", "si");
        final List<String> strings = new ArrayList<>();
        for (int i = 0; i < items.getLength(); i++) {
            strings.add(extractText((Element) items.item(i)).trim());
        }
        return strings;
    }

    private Document readXml(final ZipFile zipFile, final String entryName) throws IOException {
        final ZipEntry entry = zipFile.getEntry(entryName);
        if (entry == null) {
            throw new IOException("Missing XLSX entry: " + entryName);
        }

        try (InputStream is = zipFile.getInputStream(entry)) {
            final DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setNamespaceAware(true);
            return factory.newDocumentBuilder().parse(is);
        } catch (final Exception e) {
            throw new IOException("Failed to parse XLSX entry: " + entryName, e);
        }
    }

    private WeatherDataRecordDTO parseWeatherRow(final Element row, final List<String> sharedStrings, final AcaMetadata aca) {
        final Map<Integer, String> cells = readRowCells(row, sharedStrings);
        if (cells.size() < 10) {
            return null;
        }

        final String first = cells.getOrDefault(0, "").trim().toLowerCase();
        if (first.equals("aca") || first.equals("id") || first.isBlank()) {
            return null;
        }

        final Long areaCode = Long.parseLong(cells.get(0).trim());
        if (!aca.areaCode().equals(areaCode)) {
            throw new IllegalArgumentException("Referenced ACA " + areaCode + " does not match sheet1 ACA " + aca.areaCode() + ".");
        }

        final double lat1 = Double.parseDouble(cells.get(1));
        final double lon1 = Double.parseDouble(cells.get(2));
        final double lat2 = Double.parseDouble(cells.get(3));
        final double lon2 = Double.parseDouble(cells.get(4));
        final double windDir = Double.parseDouble(cells.get(7));
        final double windSpeed = Double.parseDouble(cells.get(8));
        final LocalDate date = parseDate(cells.get(9));

        return new WeatherDataRecordDTO(date, windSpeed, windDir, areaCode,
                aca.topLeftLat(), aca.topLeftLon(), aca.bottomRightLat(), aca.bottomRightLon(),
                lat1, lon1, lat2, lon2);
    }

    private Map<Integer, String> readRowCells(final Element row, final List<String> sharedStrings) {
        final Map<Integer, String> cells = new HashMap<>();
        final NodeList children = row.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            final Node node = children.item(i);
            if (!(node instanceof Element cell) || !"c".equals(cell.getLocalName())) {
                continue;
            }

            final Integer idx = cellIndex(cell.getAttribute("r"));
            if (idx == null) {
                continue;
            }

            cells.put(idx, readCellValue(cell, sharedStrings));
        }
        return cells;
    }

    private String readCellValue(final Element cell, final List<String> sharedStrings) {
        final String type = cell.getAttribute("t");
        final String raw = textOfFirstVChild(cell);
        if ("s".equals(type)) {
            return sharedStrings.get(Integer.parseInt(Objects.requireNonNull(raw, "Malformed XLSX shared-string cell.")));
        }

        if ("inlineStr".equals(type)) {
            return extractText(firstChildElement(cell, "is"));
        }

        if (raw != null) {
            return raw.trim();
        }

        return extractText(cell).trim();
    }

    private LocalDate parseDate(final String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Weather data date is missing.");
        }

        final String trimmed = value.trim();
        if (trimmed.matches("-?\\d+(\\.\\d+)?")) {
            final double serial = Double.parseDouble(trimmed);
            final LocalDateTime base = LocalDateTime.of(1899, 12, 30, 0, 0);
            return base.plusDays((long) serial).toLocalDate();
        }

        return LocalDate.parse(trimmed);
    }

    private Integer cellIndex(final String cellRef) {
        if (cellRef == null || cellRef.isBlank()) {
            return null;
        }

        int result = 0;
        for (int i = 0; i < cellRef.length(); i++) {
            final char c = cellRef.charAt(i);
            if (Character.isLetter(c)) {
                result = result * 26 + (Character.toUpperCase(c) - 'A' + 1);
            } else {
                break;
            }
        }
        return result - 1;
    }

    private Element firstChildElement(final Element parent, final String localName) {
        final NodeList children = parent.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            final Node node = children.item(i);
            if (node instanceof Element element && localName.equals(element.getLocalName())) {
                return element;
            }
        }
        return null;
    }

    private String textOfFirstVChild(final Element parent) {
        final Element child = firstChildElement(parent, "v");
        return child == null ? null : child.getTextContent();
    }

    private String extractText(final Element element) {
        if (element == null) {
            return "";
        }

        final StringBuilder sb = new StringBuilder();
        final NodeList children = element.getChildNodes();
        for (int i = 0; i < children.getLength(); i++) {
            final Node node = children.item(i);
            if (node instanceof Element child && "t".equals(child.getLocalName())) {
                sb.append(child.getTextContent());
            }
        }
        return sb.isEmpty() ? element.getTextContent() : sb.toString();
    }
}





