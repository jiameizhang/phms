package com.phms.config;

import com.phms.utils.Passwords;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

@Configuration
public class DemoAccounts {
    @Bean
    public SmartInitializingSingleton initializeDemoAccounts(JdbcTemplate db, TransactionTemplate transaction) {
        return () -> transaction.execute(status -> {
            String password = System.getenv("DEMO_PASSWORD");
            if (password == null || password.trim().isEmpty()) return null;
            if (password.trim().length() < 12) throw new IllegalArgumentException("DEMO_PASSWORD must contain at least 12 characters");
            for (Long id : db.queryForList("SELECT id FROM user WHERE password IS NULL AND email LIKE '%@example.invalid' AND name LIKE 'demo-%'", Long.class)) {
                db.update("UPDATE user SET password=? WHERE id=? AND password IS NULL", Passwords.hash(password.trim()), id);
            }
            return null;
        });
    }
}
