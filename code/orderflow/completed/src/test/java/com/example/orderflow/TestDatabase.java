package com.example.orderflow;

import io.zonky.test.db.postgres.embedded.EmbeddedPostgres;
import org.testcontainers.containers.PostgreSQLContainer;
import java.io.IOException;

final class TestDatabase implements AutoCloseable {
    private final AutoCloseable server;
    final String url;
    final String user;
    final String password;

    TestDatabase() {
        if (Boolean.getBoolean("useContainers")) {
            var pg = new PostgreSQLContainer<>("postgres:16.12");
            pg.start();
            server = pg;
            url = pg.getJdbcUrl();
            user = pg.getUsername();
            password = pg.getPassword();
        } else {
            try {
                var pg = EmbeddedPostgres.builder().setServerConfig("unix_socket_directories", "").start();
                server = pg;
                url = pg.getJdbcUrl("postgres", "postgres");
                user = "postgres";
                password = "";
            } catch (IOException failure) {
                throw new IllegalStateException("Cannot start local PostgreSQL", failure);
            }
        }
    }

    public void close() throws Exception { server.close(); }
}
