package com.minh.admin.configuration;

import com.minh.admin.configuration.properties.VectorDbProperties;
import com.zaxxer.hikari.HikariDataSource;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import javax.sql.DataSource;

@Configuration
@RequiredArgsConstructor
public class VectorJdbcTemplateConfig {

    private final VectorDbProperties vectorDbProperties;

    @Bean(name = "vectorDataSource")
    public DataSource vectorDataSource() {
        HikariDataSource ds = new HikariDataSource();
        ds.setJdbcUrl(vectorDbProperties.getUrl());
        ds.setUsername(vectorDbProperties.getUsername());
        ds.setPassword(vectorDbProperties.getPassword());
        ds.setDriverClassName("org.postgresql.Driver");
        ds.setMinimumIdle(1);
        ds.setMaximumPoolSize(8);
        ds.setConnectionTimeout(20_000);
        ds.setIdleTimeout(30_000);
        ds.setMaxLifetime(180_000);
        ds.setAutoCommit(true);
        ds.setPoolName("vector-hikari-pool");
        return ds;
    }

    @Bean(name = "vectorJdbcTemplate")
    public JdbcTemplate vectorJdbcTemplate(@Qualifier("vectorDataSource") DataSource vectorDataSource) {
        return new JdbcTemplate(vectorDataSource);
    }
}
