package eapli.aisafe.reporting.export;

import eapli.aisafe.reporting.domain.ReportDocument;

public interface ReportFileWriter {

    String write(ReportDocument report, String fileNamePrefix);
}
