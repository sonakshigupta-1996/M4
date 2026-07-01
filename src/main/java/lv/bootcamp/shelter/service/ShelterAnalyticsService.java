package lv.bootcamp.shelter.service;

import lv.bootcamp.shelter.model.Animal;
import lv.bootcamp.shelter.service.data.ImportResult;
import lv.bootcamp.shelter.service.data.ShelterReportData;
import java.util.stream.Collectors;

import java.util.*;

public class ShelterAnalyticsService {

    public ShelterReportData buildReportData(ImportResult importResult) {
        List<Animal> allAnimals = importResult.allAnimals();

        Set<String> uniqueSpecies = new TreeSet<>();
        Map<String, List<Animal>> animalsBySpecies = new HashMap<>();
        List<String> animalsNeedingVetInput = new ArrayList<>();

        // TODO Step 2:
        // Fill all collections:
        // - allAnimals (already available from import)
        // - uniqueSpecies
        // - animalsBySpecies
        // - animalsNeedingVetInput with format name(species)

        for (Animal animal : allAnimals) {

            // unique species
            uniqueSpecies.add(animal.getSpecies());

            // group animals by species
            animalsBySpecies.computeIfAbsent(animal.getSpecies(), k -> new ArrayList<>()).add(animal);

            // animals needing vet input (unknown age)
            if (animal.getAge() == null) {
                animalsNeedingVetInput.add(animal.getName() + "(" + animal.getSpecies() + ")");
            }
        }

        // TODO Step 3:
        // Add necessary fields to ShelterReportData
        // Use stream pipelines for:
        // - vaccinated vs unvaccinated counts per species
        // - oldest animal per species (excluding unknown ages)

        Map<String, Long> vaccinatedCount = allAnimals.stream().filter(Animal::isVaccinated).collect(Collectors.groupingBy(Animal::getSpecies, Collectors.counting()));

        Map<String, Long> unvaccinatedCount = allAnimals.stream()
                        .filter(animal -> !animal.isVaccinated()).collect(Collectors.groupingBy(Animal::getSpecies, Collectors.counting()));

        Map<String, Animal> oldestAnimalPerSpecies = allAnimals.stream()
                        .filter(animal -> animal.getAge() != null)
                        .collect(Collectors.groupingBy(Animal::getSpecies, Collectors.collectingAndThen(Collectors.maxBy(Comparator.comparing(Animal::getAge)),
                                Optional::get)));

        return new ShelterReportData(importResult, uniqueSpecies,
                animalsBySpecies,
                animalsNeedingVetInput,
                vaccinatedCount,
                unvaccinatedCount,
                oldestAnimalPerSpecies);
    }
}
