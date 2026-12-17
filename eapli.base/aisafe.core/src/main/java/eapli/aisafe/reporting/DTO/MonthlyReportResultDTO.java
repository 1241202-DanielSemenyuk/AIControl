package eapli.aisafe.reporting.DTO;

import java.time.YearMonth;

public record MonthlyReportResultDTO(YearMonth period, String filePath) {
}
