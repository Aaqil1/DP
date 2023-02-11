package com.cantor.cfsecured.datahub.config;

import java.util.Properties;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;

import javax.jms.ConnectionFactory;
import javax.naming.Context;
import javax.naming.InitialContext;
import javax.naming.NamingException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jms.annotation.EnableJms;
import org.springframework.jms.config.DefaultJmsListenerContainerFactory;
import org.springframework.jms.support.destination.JndiDestinationResolver;
import org.springframework.jndi.JndiObjectFactoryBean;
import org.springframework.jndi.JndiTemplate;

@EnableJms
@Configuration
public class SolaceJmsJndiConsumerConfiguration {
	
    	private static final Logger logger = LoggerFactory.getLogger(SolaceJmsJndiConsumerConfiguration.class);
	
		@Value("${solace.jms.connectionFactoryJndiName}")
	    private String connectionFactoryJndiName;
		
		@Value("${solace.jms.host}")
	    private String host;
		
		@Value("${solace.jms.clientUsername}")
	    private String username;
		
		
		@Value("${solace.jms.msgVpn}")
	    private String vpn;
		
		@Value("${solace.jms.clientPassword}")
	    private String password;

	    @Autowired
	    private JndiTemplate jndiTemplate;
	    	    
	    @Bean
	    public JndiTemplate jndiTemplate() {
	      JndiTemplate jndiTemplate = new JndiTemplate();	      
	      Properties environment = new Properties();	 
	      
	      environment.put(InitialContext.INITIAL_CONTEXT_FACTORY, "com.solacesystems.jndi.SolJNDIInitialContextFactory");
	      environment.put(InitialContext.PROVIDER_URL, host);
	      environment.put(Context.SECURITY_PRINCIPAL, username + '@' + vpn);
	      environment.put(Context.SECURITY_CREDENTIALS, password);			

	      jndiTemplate.setEnvironment(environment);
	 
	      return jndiTemplate;
	    }    
	    
	    private JndiObjectFactoryBean consumerConnectionFactory() {
	        JndiObjectFactoryBean factoryBean = new JndiObjectFactoryBean();
	        factoryBean.setJndiTemplate(jndiTemplate);
	        factoryBean.setJndiName(connectionFactoryJndiName);
	        // following ensures all the properties are injected before returning
	        try {
				factoryBean.afterPropertiesSet();
			} catch (IllegalArgumentException e) {
				e.printStackTrace();
			} catch (NamingException e) {
				e.printStackTrace();
			}
	        return factoryBean;
	    }
	    
	    // Configure the destination resolver for the consumer:
	    // using JndiDestinationResolver for JNDI destinations
	    // Other options include using DynamicDestinationResolver for non-JNDI destinations
	    private JndiDestinationResolver consumerJndiDestinationResolver() {
	    	JndiDestinationResolver jdr = new JndiDestinationResolver();
	        jdr.setCache(true);
	        jdr.setJndiTemplate(jndiTemplate);
	        return jdr;
	    }
	    
		//  configuration of the JmsListenerContainerFactory
	    @Bean
	    //public DefaultJmsListenerContainerFactory cFactory(DemoErrorHandler errorHandler) {
	    public DefaultJmsListenerContainerFactory cFactory() {
	        DefaultJmsListenerContainerFactory factory = new DefaultJmsListenerContainerFactory();
	        factory.setConnectionFactory((ConnectionFactory) consumerConnectionFactory().getObject());
	        factory.setDestinationResolver(consumerJndiDestinationResolver());
	        //factory.setErrorHandler(errorHandler);
	        factory.setConcurrency("3-10");
	       return factory;
	    }
}

