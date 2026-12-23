package com.example.orderflow;

import java.sql.DriverManager;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class FoundationTest {
    @Test
    void emptyStoreCanBeMigratedTwice() throws Exception {
        try (var db = new TestDatabase()) {
            var flyway = Flyway.configure().dataSource(db.url, db.user, db.password).load();
            assertThat(flyway.migrate().migrationsExecuted).isOne();
            assertThat(flyway.migrate().migrationsExecuted).isZero();
            flyway.validate();
            try (var connection = DriverManager.getConnection(db.url, db.user, db.password);
                 var statement = connection.createStatement()) {
                for (String table : new String[]{"stock","purchase_order","order_line","outbox"}) {
                    try (var rows = statement.executeQuery("select count(*) from " + table)) {
                        assertThat(rows.next()).isTrue();
                        assertThat(rows.getInt(1)).as(table).isZero();
                    }
                }
            }
        }
    }
}
