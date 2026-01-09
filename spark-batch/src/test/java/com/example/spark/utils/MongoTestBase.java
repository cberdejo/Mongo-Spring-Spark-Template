package com.example.spark.utils;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.testcontainers.containers.MongoDBContainer;

public abstract class MongoTestBase {
    protected static MongoDBContainer mongo;

    @BeforeAll
    static void startMongo() {
        mongo = new MongoDBContainer("mongo:7.0");
        mongo.start();
        System.setProperty("MONGODB_URI", mongo.getReplicaSetUrl()); // para jobs batch
        System.setProperty("SPRING_DATA_MONGODB_URI", mongo.getReplicaSetUrl()); // para API
    }

    @AfterAll
    static void stopMongo() {
        if (mongo != null) mongo.stop();
    }
}
