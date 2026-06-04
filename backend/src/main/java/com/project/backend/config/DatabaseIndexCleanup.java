package com.project.backend.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
public class DatabaseIndexCleanup implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DatabaseIndexCleanup.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) throws Exception {
        try {
            log.info("Checking for unique constraints on plantes table...");
            List<Map<String, Object>> indexes = jdbcTemplate.queryForList("SHOW INDEX FROM plantes");
            for (Map<String, Object> index : indexes) {
                String keyName = (String) index.get("Key_name");
                String columnName = (String) index.get("Column_name");
                Object nonUnique = index.get("Non_unique");

                boolean isUnique = false;
                if (nonUnique instanceof Number) {
                    isUnique = ((Number) nonUnique).intValue() == 0;
                } else if (nonUnique instanceof Boolean) {
                    isUnique = !(Boolean) nonUnique;
                } else if (nonUnique != null) {
                    isUnique = "0".equals(String.valueOf(nonUnique));
                }

                // If it's a unique key on 'nom' and not the primary key, drop it
                if ("nom".equals(columnName) && isUnique && !"PRIMARY".equals(keyName)) {
                    log.info("Dropping unique index '{}' from 'plantes' table to allow duplicate plant names across users...", keyName);
                    jdbcTemplate.execute("ALTER TABLE plantes DROP INDEX " + keyName);
                    log.info("Successfully dropped unique index '{}'.", keyName);
                }
            }
        } catch (Exception e) {
            log.warn("Could not clean up unique index on plantes table (it might have already been dropped): {}", e.getMessage());
        }
    }
}
