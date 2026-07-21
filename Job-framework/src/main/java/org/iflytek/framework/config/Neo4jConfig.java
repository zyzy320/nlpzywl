package org.iflytek.framework.config;

import org.neo4j.driver.AuthTokens;
import org.neo4j.driver.Config;
import org.neo4j.driver.Driver;
import org.neo4j.driver.GraphDatabase;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Neo4j 驱动配置（独立于 Spring Boot 自动配置，可开关）
 */
@Configuration
@ConditionalOnProperty(prefix = "spring.neo4j", name = "enabled", havingValue = "true", matchIfMissing = true)
public class Neo4jConfig {

    private static final Logger log = LoggerFactory.getLogger(Neo4jConfig.class);

    @Value("${spring.neo4j.uri:bolt://localhost:7687}")
    private String uri;

    @Value("${spring.neo4j.authentication.username:neo4j}")
    private String username;

    @Value("${spring.neo4j.authentication.password:12345678}")
    private String password;

    @Bean
    public Driver neo4jDriver() {
        Config config = Config.builder()
                .withMaxConnectionPoolSize(20)
                .withConnectionLivenessCheckTimeout(30, TimeUnit.SECONDS)
                .withMaxConnectionLifetime(60, TimeUnit.MINUTES)
                .build();

        Driver driver = GraphDatabase.driver(uri, AuthTokens.basic(username, password), config);
        log.info("Neo4j Driver 已创建 -> {}", uri);
        return driver;
    }
}
