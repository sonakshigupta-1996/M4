package lv.bootcamp.shelter.service;

import lv.bootcamp.shelter.service.data.ShelterReportData;

import java.nio.file.Path;

import lv.bootcamp.shelter.model.Animal;
import lv.bootcamp.shelter.service.data.ShelterReportData;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Map;

public class ReportExportService {

    public void writeReport(Path outputPath, ShelterReportData reportData) {
        // TODO Step 4:
        // 1) Write upload-report.txt in required format.
        // 2) Include generated date, imported/skipped totals.
        // 3) Include unique species and per-species breakdown.
        // 4) Include oldest animal per species.
        // 5) Include animalsNeedingVetInput as name(species), name2(species2).
        // 6) Use UTF-8 and try-with-resources.

        //throw new UnsupportedOperationException("TODO: implement report export");
        try {

            Files.createDirectories(outputPath.getParent());

            try (BufferedWriter writer = Files.newBufferedWriter(outputPath)) {

                writer.write("Shelter Upload Report");
                writer.newLine();
                writer.write("=====================");
                writer.newLine();
                writer.write("Generated: " + LocalDate.now());
                writer.newLine();
                writer.newLine();

                writer.write("Imported Animals : "
                        + reportData.importResult().allAnimals().size());
                writer.newLine();

                writer.write("Skipped Rows: "
                        + reportData.importResult().skippedRows());
                writer.newLine();
                writer.newLine();

                writer.write("Unique Species");
                writer.newLine();
                writer.write("----------------");
                writer.newLine();

                for (String species : reportData.uniqueSpecies()) {
                    writer.write(species);
                    writer.newLine();
                }

                writer.newLine();

                writer.write("Species Breakdown");
                writer.newLine();
                writer.write("------------------");
                writer.newLine();

                for (Map.Entry<String, java.util.List<Animal>> entry
                        : reportData.animalsBySpecies().entrySet()) {

                    String species = entry.getKey();

                    writer.write(species);
                    writer.newLine();

                    writer.write("  Total: "
                            + entry.getValue().size());
                    writer.newLine();

                    writer.write("  Vaccinated: "
                            + reportData.vaccinatedCount()
                            .getOrDefault(species, 0L));
                    writer.newLine();

                    writer.write("  Unvaccinated: "
                            + reportData.unvaccinatedCount()
                            .getOrDefault(species, 0L));
                    writer.newLine();

                    Animal oldest =
                            reportData.oldestAnimalPerSpecies().get(species);

                    if (oldest != null) {

                        writer.write("  Oldest: "
                                + oldest.getName()
                                + " (" + oldest.getAge() + ")");
                        writer.newLine();
                    }

                    writer.newLine();
                }

                writer.write("Animals Needing Vet Input");
                writer.newLine();
                writer.write("--------------------------");
                writer.newLine();

                for (String animal : reportData.animalsNeedingVetInput()) {

                    writer.write(animal);
                    writer.newLine();

                }

            }

        } catch (IOException e) {

            throw new RuntimeException("Unable to write report", e);

        }
    }
}
