package com.example.spark;

import env.Env;
import org.apache.spark.SparkConf;
import org.apache.spark.api.java.*;
import scala.Tuple3;

public class BatchRDD {
    /// Trim and unquote if entire string is quoted
    private static String unquoteTrim(String s) {
        if (s == null) return null;
        String t = s.trim();
        if (t.length() >= 2 && t.startsWith("\"") && t.endsWith("\"")) {
            t = t.substring(1, t.length() - 1);
        }
        return t.trim();
    }

    /// Normalize (trim -> collapse spaces -> lowercase)
    private static String norm(String s) {
        if (s == null) return null;
        return s.trim().replaceAll("\\s+", " ").toLowerCase();
    }

    public static void main(String[] args) {
        String input = args.length > 0 ? args[0] : "spark-batch/data/books.csv";

        SparkConf conf = new SparkConf()
                .setAppName("BooksCsvWithoutIsbn")
                .setMaster("local[*]")
                .set("spark.ui.enabled", "false");

        JavaSparkContext sc = new JavaSparkContext(conf);

        JavaRDD<String> lines = sc.textFile(input);
        String header = lines.first();
        JavaRDD<String> data = lines.filter(l -> !l.equals(header));

        int currentYear = java.time.Year.now().getValue();

        // Parse CSV, ignore ISBN, keep (title, author, year)
        JavaRDD<Tuple3<String, String, Integer>> rows = data.map(line -> {
            String[] parts = line.split(";");
            String title  = parts.length > 1 ? unquoteTrim(parts[1]) : null;
            String author = parts.length > 2 ? unquoteTrim(parts[2]) : null;
            String yearStr = parts.length > 3 ? unquoteTrim(parts[3]) : null;

            Integer year = null;
            if (yearStr != null && !yearStr.isEmpty()) {
                try { year = Integer.parseInt(yearStr); } catch (Exception ignored) {}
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
                .mapToPair(t -> new scala.Tuple2<>( // key = (titleNorm, authorNorm, year)
                        norm(t._1()) + "||" + norm(t._2()) + "||" + t._3(),
                        t
                ))
                .reduceByKey((a, b) -> a) // keep one
                .values();

        // Filter by Shakespeare (normalized author)
        JavaRDD<Tuple3<String, String, Integer>> shakespeare = dedup
                .filter(t -> "william shakespeare".equals(norm(t._2())));

        shakespeare.foreach(t ->
                System.out.println("title=" + t._1() + ", author=" + t._2() + ", year=" + t._3())
        );

        // Write to Mongo also including titleNorm/authorNorm
        String mongoUri = Env.getByKey("MONGODB_URI", "mongodb://localhost:27017");
        String mongoDb  = Env.getByKey("MONGODB_DB", "booksdb");
        String mongoCol = Env.getByKey("MONGODB_COLLECTION", "books");

        shakespeare.foreachPartition(it -> {
            if (!it.hasNext()) return;
            try (com.mongodb.client.MongoClient client =
                         com.mongodb.client.MongoClients.create(mongoUri)) {
                var col = client.getDatabase(mongoDb).getCollection(mongoCol);
                java.util.List<org.bson.Document> buf = new java.util.ArrayList<>(1000);
                while (it.hasNext()) {
                    var t = it.next();
                    var doc = new org.bson.Document()
                            .append("title", t._1().trim().replaceAll("\\s+", " "))
                            .append("author", t._2().trim().replaceAll("\\s+", " "))
                            .append("year", t._3())
                            .append("titleNorm", norm(t._1()))
                            .append("authorNorm", norm(t._2()));
                    buf.add(doc);
                    if (buf.size() >= 1000) { col.insertMany(buf); buf.clear(); }
                }
                if (!buf.isEmpty()) col.insertMany(buf);
            }
        });

        sc.stop();
    }
}
