package com.example.spark;

import env.Env;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SparkSession;

import static org.apache.spark.sql.functions.*;

public class BatchDataframes {
    /// Reads CSV, normalizes, de-duplicates by normalized keys, filters future years,
    /// keeps only Shakespeare, and writes to Mongo including titleNorm/authorNorm.
    public static void main(String[] args) {
        String input = args.length > 0 ? args[0] : "spark-batch/data/books.csv";

        SparkSession spark = SparkSession.builder()
                .appName("BooksCsvWithDataFrames")
                .master("local[*]")
                .config("spark.ui.enabled", "false")
                .getOrCreate();

        Dataset<Row> df = spark.read()
                .option("header", true)
                .option("delimiter", ";")
                .option("quote", "\"")
                .option("escape", "\"")
                .csv(input);

        // Select needed columns
        Dataset<Row> selected = df.select(
                col("Book-Title"),
                col("Book-Author"),
                col("Year-Of-Publication")
        );

        // Normalize: trim + collapse spaces; cast year to int (null if empty)
        Dataset<Row> normalized = selected
                .withColumn("Book-Title", trim(regexp_replace(col("Book-Title"), "\\s+", " ")))
                .withColumn("Book-Author", trim(regexp_replace(col("Book-Author"), "\\s+", " ")))
                .withColumn("Year-Of-Publication",
                        when(length(trim(col("Year-Of-Publication"))).gt(0),
                                col("Year-Of-Publication").cast("int"))
                                .otherwise(lit(null)));

        // Filter non-empty title/author AND non-null year AND year not in the future
        int currentYear = java.time.Year.now().getValue();
        Dataset<Row> valid = normalized.filter(
                col("Book-Title").isNotNull().and(length(col("Book-Title")).gt(0))
                        .and(col("Book-Author").isNotNull().and(length(col("Book-Author")).gt(0)))
                        .and(col("Year-Of-Publication").isNotNull())
                        .and(col("Year-Of-Publication").leq(lit(currentYear)))
        );

        // Rename to title, author, year
        Dataset<Row> renamed = valid
                .withColumnRenamed("Book-Title", "title")
                .withColumnRenamed("Book-Author", "author")
                .withColumnRenamed("Year-Of-Publication", "year");

        // Add normalized keys for dedup and for Mongo unique index
        Dataset<Row> withNorm = renamed
                .withColumn("titleNorm", lower(regexp_replace(trim(col("title")), "\\s+", " ")))
                .withColumn("authorNorm", lower(regexp_replace(trim(col("author")), "\\s+", " ")));

        // Deduplicate by normalized keys + year
        Dataset<Row> dedup = withNorm.dropDuplicates("titleNorm", "authorNorm", "year");

        // Filter by author (normalized)
        Dataset<Row> shakespeare = dedup.filter(col("authorNorm").equalTo("william shakespeare"));

        shakespeare.show(false);

        String mongoUri = Env.getByKey("MONGODB_URI", "mongodb://localhost:27017");
        String mongoDb  = Env.getByKey("MONGODB_DB", "booksdb");
        String mongoCol = Env.getByKey("MONGODB_COLLECTION", "books");

        // Write including titleNorm/authorNorm so your unique index works
        shakespeare.write()
                .format("mongodb")
                .mode("append")
                .option("spark.mongodb.write.connection.uri", mongoUri)
                .option("spark.mongodb.write.database", mongoDb)
                .option("spark.mongodb.write.collection", mongoCol)
                .save();

        spark.stop();
    }
}
