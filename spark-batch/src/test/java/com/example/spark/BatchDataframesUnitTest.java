package com.example.spark;

import com.example.spark.utils.SparkTestBase;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.RowFactory;
import org.apache.spark.sql.types.DataTypes;
import org.apache.spark.sql.types.Metadata;
import org.apache.spark.sql.types.StructField;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import static org.apache.spark.sql.functions.*;
import static org.assertj.core.api.Assertions.*;

/**
 * Unit tests for DataFrame transformations used in BatchDataframes.
 * Tests normalization, filtering, and data transformation logic.
 */
public class BatchDataframesUnitTest extends SparkTestBase {

    @Test
    @DisplayName("Filters out future years")
    void filtersFutureYears() {
        int nextYear = java.time.Year.now().getValue() + 1;
        Dataset<Row> df = spark.createDataFrame(java.util.List.of(
                RowFactory.create("Some Book","Someone", String.valueOf(nextYear))
        ), DataTypes.createStructType(new StructField[]{
                new StructField("Book-Title", DataTypes.StringType, true, Metadata.empty()),
                new StructField("Book-Author", DataTypes.StringType, true, Metadata.empty()),
                new StructField("Year-Of-Publication", DataTypes.StringType, true, Metadata.empty())
        }));

        Dataset<Row> filtered = df.filter(col("Year-Of-Publication").leq(lit(java.time.Year.now().getValue())));
        assertThat(filtered.count()).isZero();
    }

    @Test
    @DisplayName("Accepts valid past years")
    void acceptsValidPastYears() {
        int currentYear = java.time.Year.now().getValue();
        int pastYear = currentYear - 10;
        Dataset<Row> df = spark.createDataFrame(java.util.List.of(
                RowFactory.create("Some Book","Someone", String.valueOf(pastYear))
        ), DataTypes.createStructType(new StructField[]{
                new StructField("Book-Title", DataTypes.StringType, true, Metadata.empty()),
                new StructField("Book-Author", DataTypes.StringType, true, Metadata.empty()),
                new StructField("Year-Of-Publication", DataTypes.StringType, true, Metadata.empty())
        }));

        Dataset<Row> filtered = df.filter(col("Year-Of-Publication").leq(lit(currentYear)));
        assertThat(filtered.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("Normalizes and casts year from string to integer")
    void normalizeAndCastYear() {
        // GIVEN
        Dataset<Row> df = spark.createDataFrame(
                java.util.List.of(
                        RowFactory.create("id1","Title","Author","1999"),
                        RowFactory.create("id2","  T  ","  A  ","")
                ),
                DataTypes.createStructType(new StructField[]{
                        new StructField("ISBN", DataTypes.StringType, true, Metadata.empty()),
                        new StructField("Book-Title", DataTypes.StringType, true, Metadata.empty()),
                        new StructField("Book-Author", DataTypes.StringType, true, Metadata.empty()),
                        new StructField("Year-Of-Publication", DataTypes.StringType, true, Metadata.empty())
                })
        );

        // WHEN
        Dataset<Row> normalized = df
                .withColumn("ISBN", trim(col("ISBN")))
                .withColumn("Book-Title", trim(col("Book-Title")))
                .withColumn("Book-Author", trim(col("Book-Author")))
                .withColumn("Year-Of-Publication",
                        when(length(trim(col("Year-Of-Publication"))).gt(0), col("Year-Of-Publication").cast("int"))
                                .otherwise(lit(null)));

        // THEN
        assertThat(normalized.filter(col("ISBN").equalTo("id1")).select(col("Year-Of-Publication")).first().get(0))
                .isEqualTo(1999);
        assertThat(normalized.filter(col("ISBN").equalTo("id2")).select(col("Year-Of-Publication")).first().get(0))
                .isNull();
    }

    @Test
    @DisplayName("Trims whitespace from strings")
    void trimsWhitespace() {
        Dataset<Row> df = spark.createDataFrame(
                java.util.List.of(
                        RowFactory.create("  Title  ", "  Author  ")
                ),
                DataTypes.createStructType(new StructField[]{
                        new StructField("title", DataTypes.StringType, true, Metadata.empty()),
                        new StructField("author", DataTypes.StringType, true, Metadata.empty())
                })
        );

        Dataset<Row> trimmed = df
                .withColumn("title", trim(col("title")))
                .withColumn("author", trim(col("author")));

        Row result = trimmed.first();
        assertThat(result.getString(0)).isEqualTo("Title");
        assertThat(result.getString(1)).isEqualTo("Author");
    }

    @Test
    @DisplayName("Collapses multiple spaces into single spaces")
    void collapsesMultipleSpaces() {
        Dataset<Row> df = spark.createDataFrame(
                java.util.List.of(
                        RowFactory.create("  The   Complete   Works  ")
                ),
                DataTypes.createStructType(new StructField[]{
                        new StructField("title", DataTypes.StringType, true, Metadata.empty())
                })
        );

        Dataset<Row> normalized = df
                .withColumn("title", trim(regexp_replace(col("title"), "\\s+", " ")));

        String result = normalized.first().getString(0);
        assertThat(result).isEqualTo("The Complete Works");
    }

    @Test
    @DisplayName("Converts to lowercase for normalization")
    void convertsToLowercase() {
        Dataset<Row> df = spark.createDataFrame(
                java.util.List.of(
                        RowFactory.create("WILLIAM SHAKESPEARE")
                ),
                DataTypes.createStructType(new StructField[]{
                        new StructField("author", DataTypes.StringType, true, Metadata.empty())
                })
        );

        Dataset<Row> normalized = df
                .withColumn("authorNorm", lower(col("author")));

        String result = normalized.first().getString(1);
        assertThat(result).isEqualTo("william shakespeare");
    }

    @Test
    @DisplayName("Filters by exact author match (normalized)")
    void filtersByAuthor() {
        Dataset<Row> df = spark.createDataFrame(
                java.util.List.of(
                        RowFactory.create("Romeo and Juliet", "william shakespeare"),
                        RowFactory.create("One Hundred Years of Solitude", "gabriel garcía márquez")
                ),
                DataTypes.createStructType(new StructField[]{
                        new StructField("title", DataTypes.StringType, true, Metadata.empty()),
                        new StructField("authorNorm", DataTypes.StringType, true, Metadata.empty())
                })
        );

        Dataset<Row> shakespeare = df.filter(col("authorNorm").equalTo("william shakespeare"));

        assertThat(shakespeare.count()).isEqualTo(1);
        assertThat(shakespeare.first().getString(0)).isEqualTo("Romeo and Juliet");
    }

    @Test
    @DisplayName("Deduplicates by normalized keys")
    void deduplicatesByNormalizedKeys() {
        Dataset<Row> df = spark.createDataFrame(
                java.util.List.of(
                        RowFactory.create("Romeo", "Shakespeare", 1595),
                        RowFactory.create("Romeo", "Shakespeare", 1595),
                        RowFactory.create("Hamlet", "Shakespeare", 1603)
                ),
                DataTypes.createStructType(new StructField[]{
                        new StructField("titleNorm", DataTypes.StringType, true, Metadata.empty()),
                        new StructField("authorNorm", DataTypes.StringType, true, Metadata.empty()),
                        new StructField("year", DataTypes.IntegerType, true, Metadata.empty())
                })
        );

        Dataset<Row> dedup = df.dropDuplicates("titleNorm", "authorNorm", "year");

        assertThat(dedup.count()).isEqualTo(2);
    }

    @Test
    @DisplayName("Handles null and empty values correctly")
    void handlesNullAndEmptyValues() {
        Dataset<Row> df = spark.createDataFrame(
                java.util.List.of(
                        RowFactory.create("Title", "", 1999),
                        RowFactory.create(null, "Author", 2000),
                        RowFactory.create("Title", "Author", 2001)
                ),
                DataTypes.createStructType(new StructField[]{
                        new StructField("title", DataTypes.StringType, true, Metadata.empty()),
                        new StructField("author", DataTypes.StringType, true, Metadata.empty()),
                        new StructField("year", DataTypes.IntegerType, true, Metadata.empty())
                })
        );

        Dataset<Row> filtered = df.filter(
                col("title").isNotNull().and(length(col("title")).gt(0))
                        .and(col("author").isNotNull().and(length(col("author")).gt(0)))
        );

        assertThat(filtered.count()).isEqualTo(1);
    }
}
