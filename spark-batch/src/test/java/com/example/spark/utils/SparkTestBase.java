package com.example.spark.utils;

import org.apache.spark.SparkConf;
import org.apache.spark.api.java.JavaSparkContext;
import org.apache.spark.sql.SparkSession;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;

public abstract class SparkTestBase {
    protected static SparkSession spark;
    protected static JavaSparkContext sc;

    @BeforeAll
    static void setupSpark() {
        SparkConf conf = new SparkConf()
                .setAppName("tests")
                .setMaster("local[2]")
                .set("spark.ui.enabled", "false")
                .set("spark.driver.bindAddress", "127.0.0.1")
                .set("spark.metrics.namespace", "")
                .set("spark.metrics.conf.*.sink.servlet.class", "");
        spark = SparkSession.builder().config(conf).getOrCreate();
        sc = new JavaSparkContext(spark.sparkContext());
    }

    @AfterAll
    static void tearDownSpark() {
        if (spark != null) spark.stop();
    }
}
