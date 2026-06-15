package edu.touro.las.mcon364.test; // Matches your professor's test folder exactly

import edu.touro.las.mcon364.streams.ds.WeatherDataScienceExercise; // Explicitly imports your exercise file
import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class WeatherDataScienceExerciseTest {

    // =========================================================================
    // parseRow Tests
    // =========================================================================

    @Test
    void parseRow_wellFormedRow_returnsCorrectFieldValues() {
        String row = "STAT1,New York,2026-06-14,25.5,60,1.2";

        Optional<WeatherDataScienceExercise.WeatherRecord> result = WeatherDataScienceExercise.parseRow(row);

        assertTrue(result.isPresent(), "A well-formed row should return a non-empty Optional");
        WeatherDataScienceExercise.WeatherRecord record = result.get();
        assertEquals("STAT1", record.stationId());
        assertEquals("New York", record.city());
        assertEquals("2026-06-14", record.date());
        assertEquals(25.5, record.temperatureC(), 0.001);
        assertEquals(60, record.humidity());
        assertEquals(1.2, record.precipitationMm(), 0.001);
    }

    @Test
    void parseRow_tooFewColumns_returnsEmpty() {
        String row = "STAT1,New York,2026-06-14,25.5,60"; // Missing precipitation column

        Optional<WeatherDataScienceExercise.WeatherRecord> result = WeatherDataScienceExercise.parseRow(row);

        assertFalse(result.isPresent(), "A row with too few columns should return Optional.empty()");
    }

    @Test
    void parseRow_missingTemperature_returnsEmpty() {
        String row = "STAT1,New York,2026-06-14,,60,1.2"; // Empty temperature spot

        Optional<WeatherDataScienceExercise.WeatherRecord> result = WeatherDataScienceExercise.parseRow(row);

        assertFalse(result.isPresent(), "A row with a missing temperature value should return Optional.empty()");
    }

    @Test
    void parseRow_nonNumericTemperature_returnsEmpty() {
        String row = "STAT1,New York,2026-06-14,hot,60,1.2"; // "hot" instead of double

        Optional<WeatherDataScienceExercise.WeatherRecord> result = WeatherDataScienceExercise.parseRow(row);

        assertFalse(result.isPresent(), "A row with a non-numeric temperature should return Optional.empty()");
    }

    // =========================================================================
    // isValid Tests
    // =========================================================================

    @Test
    void isValid_temperature60_isValid() {
        WeatherDataScienceExercise.WeatherRecord record =
                new WeatherDataScienceExercise.WeatherRecord("S1", "City", "Date", 60.0, 50, 0.0);
        assertTrue(WeatherDataScienceExercise.isValid(record), "Temperature 60 should be valid (boundary).");
    }

    @Test
    void isValid_temperatureMinus60_isValid() {
        WeatherDataScienceExercise.WeatherRecord record =
                new WeatherDataScienceExercise.WeatherRecord("S1", "City", "Date", -60.0, 50, 0.0);
        assertTrue(WeatherDataScienceExercise.isValid(record), "Temperature -60 should be valid (boundary).");
    }

    @Test
    void isValid_temperature61_isInvalid() {
        WeatherDataScienceExercise.WeatherRecord record =
                new WeatherDataScienceExercise.WeatherRecord("S1", "City", "Date", 61.0, 50, 0.0);
        assertFalse(WeatherDataScienceExercise.isValid(record), "Temperature 61 should be invalid.");
    }

    @Test
    void isValid_temperatureMinus61_isInvalid() {
        WeatherDataScienceExercise.WeatherRecord record =
                new WeatherDataScienceExercise.WeatherRecord("S1", "City", "Date", -61.0, 50, 0.0);
        assertFalse(WeatherDataScienceExercise.isValid(record), "Temperature -61 should be invalid.");
    }

    @Test
    void isValid_humidity0_isValid() {
        WeatherDataScienceExercise.WeatherRecord record =
                new WeatherDataScienceExercise.WeatherRecord("S1", "City", "Date", 20.0, 0, 0.0);
        assertTrue(WeatherDataScienceExercise.isValid(record), "Humidity 0 should be valid (boundary).");
    }

    @Test
    void isValid_humidity100_isValid() {
        WeatherDataScienceExercise.WeatherRecord record =
                new WeatherDataScienceExercise.WeatherRecord("S1", "City", "Date", 20.0, 100, 0.0);
        assertTrue(WeatherDataScienceExercise.isValid(record), "Humidity 100 should be valid (boundary).");
    }

    @Test
    void isValid_humidityMinus1_isInvalid() {
        WeatherDataScienceExercise.WeatherRecord record =
                new WeatherDataScienceExercise.WeatherRecord("S1", "City", "Date", 20.0, -1, 0.0);
        assertFalse(WeatherDataScienceExercise.isValid(record), "Humidity -1 should be invalid.");
    }

    @Test
    void isValid_humidity101_isInvalid() {
        WeatherDataScienceExercise.WeatherRecord record =
                new WeatherDataScienceExercise.WeatherRecord("S1", "City", "Date", 20.0, 101, 0.0);
        assertFalse(WeatherDataScienceExercise.isValid(record), "Humidity 101 should be invalid.");
    }

    @Test
    void isValid_negativePrecipitation_isInvalid() {
        WeatherDataScienceExercise.WeatherRecord record =
                new WeatherDataScienceExercise.WeatherRecord("S1", "City", "Date", 20.0, 50, -0.1);
        assertFalse(WeatherDataScienceExercise.isValid(record), "Negative precipitation should be invalid.");
    }

    @Test
    void isValid_precipitation0_isValid() {
        WeatherDataScienceExercise.WeatherRecord record =
                new WeatherDataScienceExercise.WeatherRecord("S1", "City", "Date", 20.0, 50, 0.0);
        assertTrue(WeatherDataScienceExercise.isValid(record), "Precipitation 0 should be valid.");
    }

    // =========================================================================
    // Integration Tests (Using the real CSV via Reflection to access private method)
    // =========================================================================

    @SuppressWarnings("unchecked")
    private List<WeatherDataScienceExercise.WeatherRecord> getCleanedRecordsFromRealCsv() throws Exception {
        // Accessing the private readCsvRows using Reflection to parse the real file
        Method readCsvRowsMethod = WeatherDataScienceExercise.class.getDeclaredMethod("readCsvRows", String.class);
        readCsvRowsMethod.setAccessible(true);

        List<String> rows = (List<String>) readCsvRowsMethod.invoke(null, "noaa_weather_sample_200_rows.csv");

        return rows.stream()
                .skip(1) // Skip header
                .map(WeatherDataScienceExercise::parseRow)
                .flatMap(Optional::stream)
                .filter(WeatherDataScienceExercise::isValid)
                .toList();
    }

    @Test
    void integration_cleanedListIsNotEmpty() throws Exception {
        List<WeatherDataScienceExercise.WeatherRecord> cleaned = getCleanedRecordsFromRealCsv();
        assertNotNull(cleaned, "Cleaned list should not be null");
        assertFalse(cleaned.isEmpty(), "Cleaned list should not be empty when running against real data");
    }

    @Test
    void integration_allRecordsInCleanedListPassIsValid() throws Exception {
        List<WeatherDataScienceExercise.WeatherRecord> cleaned = getCleanedRecordsFromRealCsv();
        for (WeatherDataScienceExercise.WeatherRecord record : cleaned) {
            assertTrue(WeatherDataScienceExercise.isValid(record),
                    "Record found in cleaned dataset failed validation: " + record);
        }
    }

    @Test
    void integration_cityWithHighestAverageTemperature_isNonNullAndNotEmptyString() throws Exception {
        List<WeatherDataScienceExercise.WeatherRecord> cleaned = getCleanedRecordsFromRealCsv();

        Optional<String> hottestCityOpt = cleaned.stream()
                .collect(Collectors.groupingBy(WeatherDataScienceExercise.WeatherRecord::city,
                        Collectors.averagingDouble(WeatherDataScienceExercise.WeatherRecord::temperatureC)))
                .entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey);

        assertTrue(hottestCityOpt.isPresent(), "Should resolve a hottest city option from the data");
        String hottestCity = hottestCityOpt.get();
        assertNotNull(hottestCity, "Hottest city string should not be null");
        assertFalse(hottestCity.isBlank(), "Hottest city string should not be blank");
    }

    @Test
    void integration_wettestSingleDay_hasPrecipitationGreaterThanOrEqualToZero() throws Exception {
        List<WeatherDataScienceExercise.WeatherRecord> cleaned = getCleanedRecordsFromRealCsv();

        Optional<WeatherDataScienceExercise.WeatherRecord> wettestDayOpt = cleaned.stream()
                .max(Comparator.comparingDouble(WeatherDataScienceExercise.WeatherRecord::precipitationMm));
                        assertTrue(wettestDayOpt.isPresent(), "Should resolve a wettest day option from the data");
        double maxPrecipitation = wettestDayOpt.get().precipitationMm();
        assertTrue(maxPrecipitation >= 0, "The wettest single day must have precipitation >= 0");
    }
}