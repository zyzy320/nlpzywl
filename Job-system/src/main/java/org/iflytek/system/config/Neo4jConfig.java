package org.iflytek.system.config;

import org.neo4j.driver.Driver;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.neo4j.core.DatabaseSelectionProvider;
import org.springframework.data.neo4j.core.transaction.Neo4jTransactionManager;

/**
 * Neo4j 事务管理器配置
 *
 * <p>Spring Data Neo4j 的 Repository 固定按 bean 名 {@code transactionManager}
 * 查找事务管理器。Spring Boot 自动配置本会注册同名 bean，但其
 * {@code @ConditionalOnMissingBean(TransactionManager.class)} 在项目里显式定义了
 * JDBC 的 {@code jdbcTransactionManager} 后会退避，导致图数据库读写抛
 * "No bean named 'transactionManager'"。
 *
 * <p>这里显式注册同名的 Neo4jTransactionManager 恢复知识图谱读写；
 * 同时 JDBC 事务管理器在 {@code DruidConfig} 中被标记为 {@code @Primary}，
 * 保证普通 MyBatis 的 {@code @Transactional} 仍走 JDBC。
 */
@Configuration
@ConditionalOnProperty(prefix = "spring.neo4j", name = "enabled", havingValue = "true", matchIfMissing = true)
public class Neo4jConfig {

    @Bean(name = "transactionManager")
    public Neo4jTransactionManager neo4jTransactionManager(Driver driver,
            DatabaseSelectionProvider databaseSelectionProvider) {
        return new Neo4jTransactionManager(driver, databaseSelectionProvider);
    }
}
