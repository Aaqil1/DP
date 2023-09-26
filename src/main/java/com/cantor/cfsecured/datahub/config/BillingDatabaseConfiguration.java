/*package com.cantor.cfsecured.datahub.config;

import javax.persistence.EntityManagerFactory;
import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(
		  entityManagerFactoryRef = "cpbBillingEntityManagerFactory",
		  basePackages = {"com.cantor.cfsecured.datahub.dao" }
		)
public class BillingDatabaseConfiguration {

	 	@Bean("CPBBillingDataSource")
	    @ConfigurationProperties(prefix="spring.billing" )
	    public DataSource portalDataSource() {
	        return DataSourceBuilder.create().build();
	    }

	    @Bean(name = "cpbBillingEntityManagerFactory")
	    public LocalContainerEntityManagerFactoryBean 
	    entityManagerFactory(
	      EntityManagerFactoryBuilder builder,
	      @Qualifier("CPBBillingDataSource") DataSource dataSource
	    ) {
	      return builder
	        .dataSource(dataSource)
	        .packages("com.cantor.cfsecured.datahub")
	        .persistenceUnit("abf")
	        .build();
	    }
	    
	    
	    @Bean(name = "cpbBillingTransactionManager")
	    public PlatformTransactionManager transactionManager(
	      @Qualifier("cpbBillingEntityManagerFactory") EntityManagerFactory 
	      entityManagerFactory
	    ) {
	      return new JpaTransactionManager(entityManagerFactory);
	    }
		
}
*/