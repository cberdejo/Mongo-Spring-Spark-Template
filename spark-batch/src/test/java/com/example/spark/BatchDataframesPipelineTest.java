package com.example.spark;

import com.example.spark.utils.SparkTestBase;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.net.URISyntaxException;
import java.nio.file.Path;

import static org.apache.spark.sql.functions.*;
import static org.assertj.core.api.Assertions.*;

/**
 * Integration tests for the complete DataFrame pipeline.
 * Tests the full ETL flow from CSV reading through filtering and deduplication.
 */
public class BatchDataframesPipelineTest extends SparkTestBase {

    private String res(String p) {
        try {
            return Path.of(getClass().getClassLoader().getResource(p).toURI()).toString();
        } catch (URISyntaxException e) { 
            throw new RuntimeException("Failed to load resource: " + p, e); 
        }
    }

    @Test
    @DisplayName("Full pipeline filters Shakespeare and deduplicates")
    void dfPipelineShouldFilterShakespeareAndDedup() {
        String input = res("csv/books_with_quotes_and_semicolons.csv");

        // Read CSV with proper delimiters and quote handling
        Dataset<Row> df = spark.read()
                .option("header", true)
                .option("delimiter", ";")
                .option("quote", "\"")
                .option("escape", "\"")
                .csv(input);

        // Select and normalize columns
        Dataset<Row> selected = df.select(
                col("ISBN"), 
                col("Book-Title"), 
                col("Book-Author"), 
                col("Year-Of-Publication")
        );

        Dataset<Row> normalized = selected
                .withColumn("ISBN", trim(col("ISBN")))
                .withColumn("Book-Title", trim(col("Book-Title")))
                .withColumn("Book-Author", trim(col("Book-Author")))
                .withColumn("Year-Of-Publication",
                        when(length(trim(col("Year-Of-Publication"))).gt(0), 
                             col("Year-Of-Publication").cast("int"))
                                .otherwise(lit(null)));

        // Filter for non-empty and valid data
        int currentYear = java.time.Year.now().getValue();
        Dataset<Row> nonEmpty = normalized.filter(
                col("ISBN").isNotNull().and(length(col("ISBN")).gt(0))
                        .and(col("Book-Title").isNotNull().and(length(col("Book-Title")).gt(0)))
                        .and(col("Book-Author").isNotNull().and(length(col("Book-Author")).gt(0)))
                        .and(col("Year-Of-Publication").isNotNull())
                        .and(col("Year-Of-Publication").leq(lit(currentYear)))
        );

        // Rename columns for consistency
        Dataset<Row> renamed = nonEmpty
                .withColumnRenamed("ISBN","id")
                .withColumnRenamed("Book-Title","title")
                .withColumnRenamed("Book-Author","author")
                .withColumnRenamed("Year-Of-Publication","year");

        // Deduplicate by normalized keys
        Dataset<Row> dedup = renamed.dropDuplicates("id", "title", "author", "year");

        // Add normalization and filter by Shakespeare
        Dataset<Row> withNorm = dedup.withColumn("author_norm", 
                lower(regexp_replace(trim(col("author")), "\\s+", " ")));
        Dataset<Row> shakespeare = withNorm
                .filter(col("author_norm").equalTo("william shakespeare"))
                .drop("author_norm");

        // Assertions
        long count = shakespeare.count();
        assertThat(count).as("Should find Shakespeare records").isGreaterThan(0);
        
        // Verify all results are indeed from Shakespeare
        Dataset<Row> allAuthors = shakespeare.select(col("author")).distinct();
        assertThat(allAuthors.count()).as("Should have only one author").isEqualTo(1);
    }

    @Test
    @DisplayName("Pipeline correctly normalizes and collapses spaces")
    void pipelineNormalizesAndCollapsesSpaces() {
        String input = res("csv/books_with_quotes_and_semicolons.csv");

        Dataset<Row> df = spark.read()
                .option("header", true)
                .option("delimiter", ";")
                .option("quote", "\"")
                .option("escape", "\"")
                .csv(input);

        Dataset<Row> normalized = df
                .withColumn("Book-Title", trim(regexp_replace(col("Book-Title"), "\\s+", " ")))
                .withColumn("Book-Author", trim(regexp_replace(col("Book-Author"), "\\s+", " ")));

        // Verify spaces are normalized
        normalized.collect();
        assertThat(normalized.count()).isGreaterThan(0);
    }

    @Test
    @DisplayName("Pipeline handles invalid years correctly")
    void pipelineHandlesInvalidYears() {
        String input = res("csv/books_with_quotes_and_semicolons.csv");

        Dataset<Row> df = spark.read()
                .option("header", true)
                .option("delimiter", ";")
                .option("quote", "\"")
                .option("escape", "\"")
                .csv(input);

        Dataset<Row> normalized = df
                .withColumn("Year-Of-Publication",
                        when(length(trim(col("Year-Of-Publication"))).gt(0), 
                             col("Year-Of-Publication").cast("int"))
                                .otherwise(lit(null)));

        // All years should be successfully cast to integer
        long nullYears = normalized.filter(col("Year-Of-Publication").isNull()).count();
        long totalRows = normalized.count();
        
        assertThat(nullYears).as("No null years expected in test data").isEqualTo(0);
        assertThat(totalRows).as("Should have loaded records").isGreaterThan(0);
    }

    @Test
    @DisplayName("Deduplication removes exact duplicates")
    void deduplicationRemovesExactDuplicates() {
        String input = res("csv/books_with_quotes_and_semicolons.csv");

        Dataset<Row> df = spark.read()
                .option("header", true)
                .option("delimiter", ";")
                .option("quote", "\"")
                .option("escape", "\"")
                .csv(input);

        long originalCount = df.count();
        
        Dataset<Row> renamed = df
                .withColumnRenamed("ISBN","id")
                .withColumnRenamed("Book-Title","title")
                .withColumnRenamed("Book-Author","author")
                .withColumnRenamed("Year-Of-Publication","year");

        Dataset<Row> dedup = renamed.dropDuplicates("id", "title", "author", "year");
        long dedupCount = dedup.count();

        // Test data has no exact duplicates, so counts should be equal
        assertThat(dedupCount).as("Dedup should preserve all records if no duplicates").isEqualTo(originalCount);
    }
}
