package org.arcsoft.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "db")
public record DataSourceProperties(String url, String driver, String username, String password,
                                   @Value("${db.max-pool-size:15}") Integer maxPoolSize) {
}
