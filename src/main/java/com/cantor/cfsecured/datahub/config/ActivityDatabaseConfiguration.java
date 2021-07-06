package com.cantor.cfsecured.datahub.config;

import javax.persistence.EntityManagerFactory;
import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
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
		  entityManagerFactoryRef = "activityEntityManagerFactory",
		  basePackages = { "com.cantor.cfsecured.datahub.pbtrade.dao" }
		)
public class ActivityDatabaseConfiguration {

	 	@Bean("ActivityDataSource")
	    @ConfigurationProperties(prefix="spring.activitydb" )
	    public DataSource portalDataSource() {
	        return DataSourceBuilder.create().build();
	    }

	   /* @Bean("ActivityJdbcTemplate")
	    public JdbcTemplate portalJdbcTemplate(@Qualifier("ActivityDataSource") DataSource ds) {
	        return new JdbcTemplate(ds);
	    }*/
	 	
	    
	    @Bean(name = "activityEntityManagerFactory")
	    public LocalContainerEntityManagerFactoryBean 
	    entityManagerFactory(
	      EntityManagerFactoryBuilder builder,
	      @Qualifier("ActivityDataSource") DataSource dataSource
	    ) {
	      return builder
	        .dataSource(dataSource)
	        .packages("com.cantor.cfsecured.datahub.pbtrade")
	        .persistenceUnit("activity")
	        .build();
	    }
	    
	    
	    @Bean(name = "activityTransactionManager")
	    public PlatformTransactionManager transactionManager(
	      @Qualifier("activityEntityManagerFactory") EntityManagerFactory 
	      entityManagerFactory
	    ) {
	      return new JpaTransactionManager(entityManagerFactory);
	    }
		
}
