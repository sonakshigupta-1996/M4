package lv.bootcamp.shelter.service;

import lombok.extern.slf4j.Slf4j;
import lv.bootcamp.shelter.model.Animal;
import lv.bootcamp.shelter.service.data.ImportResult;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import java.io.IOException;
import java.nio.file.Files;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

@Slf4j
public class CsvImportService {

    public ImportResult importAnimals(Path inputPath) {
        log.info("Starting import from {}", inputPath);

        List<Animal> allAnimals = new ArrayList<>();

        // TODO Step 1:
        // 1) Read intake.csv with UTF-8.
        // 2) Skip header row.
        // 3) Skip malformed rows and log warnings.
        // 4) Allow blank age as unknown (null), but reject non-numeric age values.
        // 5) Parse intakeDate using DateTimeFormatter.
        // 6) Map each row to Animal object.


        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        int skippedRows = 0;
        try {
            List<String> lines = Files.readAllLines(inputPath);
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i);
                if (line.isBlank()) {
                    continue;
                }
                String[] data = line.split(",");

                if (data.length != 5) {
                    log.warn("Malformed row {}", i + 1);
                    skippedRows++;
                    continue;
                }

                try {
                    String name = data[0].trim();
                    String species = data[1].trim();
                    if (name.isEmpty() || species.isEmpty()) {
                        log.warn("Missing mandatory field at row {}", i + 1);
                        skippedRows++;
                        continue;
                    }

                    Integer age = null;

                    if (!data[2].trim().isEmpty()) {
                        age = Integer.parseInt(data[2].trim());
                    }

                    String vaccinatedValue = data[3].trim();

                    if (!vaccinatedValue.equalsIgnoreCase("true")
                            && !vaccinatedValue.equalsIgnoreCase("false")) {

                        log.warn("Invalid vaccinated value at row {}", i + 1);
                        skippedRows++;
                        continue;
                    }

                    boolean vaccinated = Boolean.parseBoolean(vaccinatedValue);

                    LocalDate intakeDate = LocalDate.parse(data[4].trim(), formatter);

                    Animal animal = new Animal(name, species, age, vaccinated, intakeDate);

                    allAnimals.add(animal);

                } catch (NumberFormatException e) {

                    log.warn("Invalid age at row {}", i + 1);
                    skippedRows++;

                } catch (DateTimeParseException e) {

                    log.warn("Invalid date at row {}", i + 1);
                    skippedRows++;

                }

            }

        } catch (IOException e) {

            throw new RuntimeException("Unable to read CSV", e);

        }
        return new ImportResult(allAnimals, skippedRows);
    }
}
