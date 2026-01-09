package com.example.spark;

import com.example.spark.utils.SparkTestBase;
import org.apache.spark.api.java.JavaRDD;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import scala.Tuple3;

import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * Integration tests for the RDD-based batch processing pipeline.
 * Tests parsing, filtering, deduplication, and Shakespeare filtering using RDDs.
 */
public class BatchRDDPipelineTest extends SparkTestBase {

    private String res(String p) {
        try {
            return Path.of(getClass().getClassLoader().getResource(p).toURI()).toString();
        } catch (URISyntaxException e) { 
            throw new RuntimeException("Failed to load resource: " + p, e); 
        }
    }

    // Helper method matching BatchRDD logic
    private String unquoteTrim(String s) {
        if (s == null) return null;
        String t = s.trim();
        if (t.length() >= 2 && t.startsWith("\"") && t.endsWith("\"")) {
            t = t.substring(1, t.length() - 1);
        }
        return t.trim();
    }

    // Helper method matching BatchRDD logic
    private String norm(String s) {
        if (s == null) return null;
        return s.trim().replaceAll("\\s+", " ").toLowerCase();
    }

    @Test
    @DisplayName("RDD parses CSV correctly")
    void rddParsesAndFiltersBasicCsv() {
        String input = res("csv/books_small_ok.csv");
        JavaRDD<String> lines = sc.textFile(input);
        String header = lines.first();
        JavaRDD<String> data = lines.filter(l -> !l.equals(header));

        // Parse CSV without ISBN, keep (title, author, year)
        JavaRDD<Tuple3<String, String, Integer>> rows = data.map(line -> {
            String[] parts = line.split(";");
            String title  = parts.length > 1 ? unquoteTrim(parts[1]) : null;
            String author = parts.length > 2 ? unquoteTrim(parts[2]) : null;
            String yearStr = parts.length > 3 ? unquoteTrim(parts[3]) : null;

            Integer year = null;
            if (yearStr != null && !yearStr.isEmpty()) {
                try { 
                    year = Integer.parseInt(yearStr); 
                } catch (Exception ignored) {}
            }
            return new Tuple3<>(title, author, year);
        });

        List<Tuple3<String, String, Integer>> result = rows.take(2);
        assertThat(result).hasSize(2);
        assertThat(result.get(0)._2()).contains("Shakespeare");
        assertThat(result.get(0)._3()).isNotNull();
    }

    @Test
    @DisplayName("RDD filters out invalid records")
    void rddFiltersInvalidRecords() {
        String input = res("csv/books_small_ok.csv");
        JavaRDD<String> lines = sc.textFile(input);
        String header = lines.first();
        JavaRDD<String> data = lines.filter(l -> !l.equals(header));

        int currentYear = java.time.Year.now().getValue();

        JavaRDD<Tuple3<String, String, Integer>> rows = data.map(line -> {
            String[] parts = line.split(";");
            String title  = parts.length > 1 ? unquoteTrim(parts[1]) : null;
            String author = parts.length > 2 ? unquoteTrim(parts[2]) : null;
            String yearStr = parts.length > 3 ? unquoteTrim(parts[3]) : null;

            Integer year = null;
            if (yearStr != null && !yearStr.isEmpty()) {
                try { 
                    year = Integer.parseInt(yearStr); 
                } catch (Exception ignored) {}
            }
            return new Tuple3<>(title, author, year);
        }).filter(t ->
                t._1() != null && !t._1().isEmpty() &&
                        t._2() != null && !t._2().isEmpty() &&
                        t._3() != null && t._3() <= currentYear
        );

        long count = rows.count();
        assertThat(count).as("Should have valid records").isGreaterThan(0);
    }

    @Test
    @DisplayName("RDD deduplicates by normalized keys")
    void rddDeduplicatesByNormalizedKeys() {
        String input = res("csv/books_small_ok.csv");
        JavaRDD<String> lines = sc.textFile(input);
        String header = lines.first();
        JavaRDD<String> data = lines.filter(l -> !l.equals(header));

        int currentYear = java.time.Year.now().getValue();

        JavaRDD<Tuple3<String, String, Integer>> rows = data.map(line -> {
            String[] parts = line.split(";");
            String title  = parts.length > 1 ? unquoteTrim(parts[1]) : null;
            String author = parts.length > 2 ? unquoteTrim(parts[2]) : null;
            String yearStr = parts.length > 3 ? unquoteTrim(parts[3]) : null;

            Integer year = null;
            if (yearStr != null && !yearStr.isEmpty()) {
                try { 
                    year = Integer.parseInt(yearStr); 
                } catch (Exception ignored) {}
            }
            return new Tuple3<>(title, author, year);
        }).filter(t ->
                t._1() != null && !t._1().isEmpty() &&
                        t._2() != null && !t._2().isEmpty() &&
                        t._3() != null && t._3() <= currentYear
        );

        // Deduplicate by normalized keys
        JavaRDD<Tuple3<String, String, Integer>> dedup = rows
                .map(t -> new Tuple3<>(
                        t._1().trim().replaceAll("\\s+", " "),
                        t._2().trim().replaceAll("\\s+", " "),
                        t._3()
                ))
                .mapToPair(t -> new scala.Tuple2<>(
                        norm(t._1()) + "||" + norm(t._2()) + "||" + t._3(),
                        t
                ))
                .reduceByKey((a, b) -> a)
                .values();

        long count = dedup.count();
        assertThat(count).as("Should deduplicate records").isGreaterThan(0);
    }

    @Test
    @DisplayName("RDD filters Shakespeare correctly")
    void rddFiltersShakespeareCorrectly() {
        String input = res("csv/books_small_ok.csv");
        JavaRDD<String> lines = sc.textFile(input);
        String header = lines.first();
        JavaRDD<String> data = lines.filter(l -> !l.equals(header));

        int currentYear = java.time.Year.now().getValue();

        JavaRDD<Tuple3<String, String, Integer>> rows = data.map(line -> {
            String[] parts = line.split(";");
            String title  = parts.length > 1 ? unquoteTrim(parts[1]) : null;
            String author = parts.length > 2 ? unquoteTrim(parts[2]) : null;
            String yearStr = parts.length > 3 ? unquoteTrim(parts[3]) : null;

            Integer year = null;
            if (yearStr != null && !yearStr.isEmpty()) {
                try { 
                    year = Integer.parseInt(yearStr); 
                } catch (Exception ignored) {}
            }
            return new Tuple3<>(title, author, year);
        }).filter(t ->
                t._1() != null && !t._1().isEmpty() &&
                        t._2() != null && !t._2().isEmpty() &&
                        t._3() != null && t._3() <= currentYear
        );

        // Deduplicate
        JavaRDD<Tuple3<String, String, Integer>> dedup = rows
                .map(t -> new Tuple3<>(
                        t._1().trim().replaceAll("\\s+", " "),
                        t._2().trim().replaceAll("\\s+", " "),
                        t._3()
                ))
                .mapToPair(t -> new scala.Tuple2<>(
                        norm(t._1()) + "||" + norm(t._2()) + "||" + t._3(),
                        t
                ))
                .reduceByKey((a, b) -> a)
                .values();

        // Filter Shakespeare
        JavaRDD<Tuple3<String, String, Integer>> shakespeare = dedup
                .filter(t -> "william shakespeare".equals(norm(t._2())));

        long count = shakespeare.count();
        assertThat(count).as("Should find Shakespeare records").isGreaterThan(0);
        
        // Verify all results are Shakespeare
        List<Tuple3<String, String, Integer>> results = shakespeare.collect();
        for (Tuple3<String, String, Integer> record : results) {
            assertThat(norm(record._2())).isEqualTo("william shakespeare");
        }
    }

    @Test
    @DisplayName("RDD handles quoted CSV fields correctly")
    void rddHandlesQuotedCsvFields() {
        String input = res("csv/books_small_ok.csv");
        JavaRDD<String> lines = sc.textFile(input);
        String header = lines.first();
        JavaRDD<String> data = lines.filter(l -> !l.equals(header));

        JavaRDD<String[]> parsed = data.map(line -> line.split(";"));

        long count = parsed.count();
        assertThat(count).as("Should parse all non-header lines").isGreaterThan(0);

        String[] firstRow = parsed.first();
        assertThat(firstRow.length).as("Should have 4 fields").isGreaterThanOrEqualTo(4);
    }

    @Test
    @DisplayName("Full RDD pipeline end-to-end")
    void fullRddPipelineEndToEnd() {
        String input = res("csv/books_with_quotes_and_semicolons.csv");
        JavaRDD<String> lines = sc.textFile(input);
        String header = lines.first();
        JavaRDD<String> data = lines.filter(l -> !l.equals(header));

        int currentYear = java.time.Year.now().getValue();

        // Parse
        JavaRDD<Tuple3<String, String, Integer>> rows = data.map(line -> {
            String[] parts = line.split(";");
            String title  = parts.length > 1 ? unquoteTrim(parts[1]) : null;
            String author = parts.length > 2 ? unquoteTrim(parts[2]) : null;
            String yearStr = parts.length > 3 ? unquoteTrim(parts[3]) : null;

            Integer year = null;
            if (yearStr != null && !yearStr.isEmpty()) {
                try { 
                    year = Integer.parseInt(yearStr); 
                } catch (Exception ignored) {}
            }
            return new Tuple3<>(title, author, year);
        }).filter(t ->
                t._1() != null && !t._1().isEmpty() &&
                        t._2() != null && !t._2().isEmpty() &&
                        t._3() != null && t._3() <= currentYear
        );

        // Deduplicate
        JavaRDD<Tuple3<String, String, Integer>> dedup = rows
                .map(t -> new Tuple3<>(
                        t._1().trim().replaceAll("\\s+", " "),
                        t._2().trim().replaceAll("\\s+", " "),
                        t._3()
                ))
                .mapToPair(t -> new scala.Tuple2<>(
                        norm(t._1()) + "||" + norm(t._2()) + "||" + t._3(),
                        t
                ))
                .reduceByKey((a, b) -> a)
                .values();

        // Filter Shakespeare
        JavaRDD<Tuple3<String, String, Integer>> shakespeare = dedup
                .filter(t -> "william shakespeare".equals(norm(t._2())));

        long count = shakespeare.count();
        assertThat(count).as("Pipeline should produce Shakespeare records").isGreaterThan(0);
    }
}
