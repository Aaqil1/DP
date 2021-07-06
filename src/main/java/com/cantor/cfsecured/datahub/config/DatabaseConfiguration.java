package com.cantor.cfsecured.datahub.config;

import javax.persistence.EntityManagerFactory;
import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
//import org.springframework.boot.autoconfigure.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(
		  entityManagerFactoryRef = "entityManagerFactory",
		  basePackages = { "com.cantor.cfsecured.datahub.dao" }
		)
public class DatabaseConfiguration {

    @Primary
	@Bean("ExampleDataSource")
    @ConfigurationProperties(prefix="spring.exampledb" )
    public DataSource portalDataSource() {
        return DataSourceBuilder.create().build();
    }

   /* @Primary
    @Bean("ExampleJdbcTemplate")
    public JdbcTemplate portalJdbcTemplate(@Qualifier("ExampleDataSource") DataSource ds) {
        return new JdbcTemplate(ds);
    }*/
	
    @Primary
    @Bean(name = "entityManagerFactory")
    public LocalContainerEntityManagerFactoryBean 
    entityManagerFactory(
      EntityManagerFactoryBuilder builder,
      @Qualifier("ExampleDataSource") DataSource dataSource
    ) {
      return builder
        .dataSource(dataSource)
        .packages("com.cantor.cfsecured.datahub")
        .persistenceUnit("basic")
        .build();
    }
    
    @Primary
    @Bean(name = "transactionManager")
    public PlatformTransactionManager transactionManager(
      @Qualifier("entityManagerFactory") EntityManagerFactory 
      entityManagerFactory
    ) {
      return new JpaTransactionManager(entityManagerFactory);
    }
	
    
}