package com.saqib.eventmanagement.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Component
public class SchemaCompatibilityInitializer implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    public SchemaCompatibilityInitializer(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void run(String... args) {
        alterColumn("events", "status", "VARCHAR(32) NOT NULL");
        alterColumn("bookings", "status", "VARCHAR(32) NOT NULL");
        alterColumn("bookings", "refund_status", "VARCHAR(32)");
    }

    private void alterColumn(String table, String column, String definition) {
        try {
            jdbcTemplate.execute("ALTER TABLE " + table + " MODIFY " + column + " " + definition);
        } catch (Exception ignored) {
            // The application can still run if a fresh database has not created the column yet.
        }
    }
}
