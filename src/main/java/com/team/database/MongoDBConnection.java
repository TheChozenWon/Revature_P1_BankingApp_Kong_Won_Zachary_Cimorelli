package com.team.database;
import com.team.config.AppConfig;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;

public class MongoDBConnection {
    //MongoDB client using configuration settings
    private static final MongoClient mongoClient =
            MongoClients.create(
                    AppConfig.getProperty("mongodb.uri")
            );

    //database name comes from configuration
    private static final MongoDatabase database =
            mongoClient.getDatabase(
                    AppConfig.getProperty("mongodb.database")
            );

    //retrieve database
    public static MongoDatabase getDatabase() {
        return database;
    }

    //retrieve account notes collection
    public static MongoCollection<Document> getAccountNotes() {
        return database.getCollection("account_notes");
    }

    //retrieve activity logs collection
    public static MongoCollection<Document> getActivityLogs() {
        return database.getCollection("activity_logs");
    }

    //test MongoDB connection
    public static void testConnection() {
        database.runCommand(new Document("ping", 1));

        System.out.println(
                "Successfully connected to MongoDB Atlas!"
        );
    }

    //close the connection
    public static void closeConnection() {
        mongoClient.close();
    }
}
