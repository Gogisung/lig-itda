package com.ligaccuver.itda.was.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DatabaseInitializer implements CommandLineRunner {

    private final JdbcTemplate jdbcTemplate;

    @Override
    public void run(String... args) {
        try {
            jdbcTemplate.execute("CREATE EXTENSION IF NOT EXISTS \"pgcrypto\"");
            jdbcTemplate.execute("ALTER TABLE members ADD COLUMN IF NOT EXISTS password VARCHAR(255) DEFAULT 'cheerup1INNO!'");
            jdbcTemplate.execute("ALTER TABLE members ADD COLUMN IF NOT EXISTS role VARCHAR(20) DEFAULT 'USER'");

            jdbcTemplate.execute("DO $$ " +
                    "BEGIN " +
                    "  IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='members' AND column_name='id' AND data_type LIKE '%int%') THEN " +
                    "    ALTER TABLE members ADD COLUMN IF NOT EXISTS uuid_id uuid DEFAULT gen_random_uuid(); " +
                    "    ALTER TABLE share_items ADD COLUMN IF NOT EXISTS new_owner_id uuid; " +
                    "    ALTER TABLE rental_requests ADD COLUMN IF NOT EXISTS new_requester_id uuid; " +
                    "    ALTER TABLE rental_requests ADD COLUMN IF NOT EXISTS new_owner_id uuid; " +
                    "    UPDATE share_items s SET new_owner_id = m.uuid_id FROM members m WHERE s.owner_id = m.id; " +
                    "    UPDATE rental_requests r SET new_requester_id = m.uuid_id FROM members m WHERE r.requester_id = m.id; " +
                    "    UPDATE rental_requests r SET new_owner_id = m.uuid_id FROM members m WHERE r.owner_id = m.id; " +
                    "    ALTER TABLE members DROP CONSTRAINT IF EXISTS members_pkey CASCADE; " +
                    "    ALTER TABLE members DROP COLUMN id; " +
                    "    ALTER TABLE members RENAME COLUMN uuid_id TO id; " +
                    "    ALTER TABLE members ADD PRIMARY KEY (id); " +
                    "    IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='share_items' AND column_name='new_owner_id') THEN " +
                    "      ALTER TABLE share_items DROP COLUMN IF EXISTS owner_id; " +
                    "      ALTER TABLE share_items RENAME COLUMN new_owner_id TO owner_id; " +
                    "    END IF; " +
                    "    IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='rental_requests' AND column_name='new_requester_id') THEN " +
                    "      ALTER TABLE rental_requests DROP COLUMN IF EXISTS requester_id; " +
                    "      ALTER TABLE rental_requests RENAME COLUMN new_requester_id TO requester_id; " +
                    "    END IF; " +
                    "    IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_name='rental_requests' AND column_name='new_owner_id') THEN " +
                    "      ALTER TABLE rental_requests DROP COLUMN IF EXISTS owner_id; " +
                    "      ALTER TABLE rental_requests RENAME COLUMN new_owner_id TO owner_id; " +
                    "    END IF; " +
                    "  END IF; " +
                    "END $$;");
            log.info("Database initialization and UUID migration check completed successfully.");
        } catch (Exception e) {
            log.warn("Database initialization notice: {}", e.getMessage());
        }
    }
}
