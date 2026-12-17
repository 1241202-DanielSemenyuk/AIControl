package eapli.aisafe.flight.domain.service;

import eapli.aisafe.flight.dto.FlightSimulationResultDTO;
import eapli.framework.domain.services.DomainService;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;

@DomainService
public class TestFlightPlanDSLSimulatorService {

    public FlightSimulationResultDTO simulateFlight(String combinedJson) throws Exception {
        File tempIn = File.createTempFile("sim_in", ".json");
        File tempOut = File.createTempFile("sim_out", ".json");
        try {
            try (FileWriter fw = new FileWriter(tempIn)) {
                fw.write(combinedJson);
            }

            String simulatorPath = eapli.aisafe.Application.settings().getSimulatorPath();
            ProcessBuilder pb = new ProcessBuilder(simulatorPath, tempIn.getAbsolutePath(), "--output",
                    tempOut.getAbsolutePath());
            pb.redirectErrorStream(true);
            Process process = pb.start();

            // Read stdout/stderr (we just consume it so the process doesn't block)
            StringBuilder processOutput = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new java.io.InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    processOutput.append(line).append("\n");
                }
            }

            int exitCode = process.waitFor();

            if (exitCode != 0 && exitCode != 1) {
                // Save debug files
                java.nio.file.Files.copy(tempIn.toPath(), new java.io.File("debug_sim_in.json").toPath(),
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                throw new RuntimeException("Simulator crashed or returned non-zero exit code: " + exitCode
                        + ".\nOutput:\n" + processOutput);
            }

            return parseSimulatorOutput(tempOut);
        } finally {
            tempIn.delete();
            tempOut.delete();
        }
    }

    private FlightSimulationResultDTO parseSimulatorOutput(File outputFile) throws Exception {
        if (!outputFile.exists()) {
            throw new RuntimeException("Simulation output file not found. Simulator may have crashed.");
        }

        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(outputFile))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line).append("\n");
            }
        }
        String json = sb.toString();

        return SimulatorResultParser.parse(json);
    }
}
