package br.edu.ifpb.repository;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

import com.datastax.oss.driver.api.core.CqlSession;

import java.net.InetSocketAddress;

public class ConexaoBanco implements AutoCloseable {

    private final MongoClient mongoClient;
    private final MongoDatabase mongoDatabase;
    private final CqlSession cassandraSession;

    public ConexaoBanco() {

        // Conexão com MongoDB
        mongoClient = MongoClients.create(
                "mongodb://localhost:27017"
        );

        mongoDatabase = mongoClient.getDatabase("lilas");

        // Conexão com Cassandra
        cassandraSession = CqlSession.builder()
                .addContactPoint(
                        new InetSocketAddress("127.0.0.1", 9042)
                )
                .withLocalDatacenter("datacenter1")
                .build();
    }

    public MongoDatabase getMongoDatabase() {
        return mongoDatabase;
    }

    public CqlSession getCassandraSession() {
        return cassandraSession;
    }

    // Fecha as conexões
    @Override
    public void close() {
        mongoClient.close();
        cassandraSession.close();
    }
}
