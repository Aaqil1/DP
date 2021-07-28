package com.cantor.cfsecured.datahub.config;

import java.util.Properties;

import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ProducerConfig {

	@Value("${kafka.bootstrap.servers}")
	private String bootStrapServers;
	
	@Bean
	@Qualifier("kafkaProducerProperties")
	public Properties getProducerConfig() {
		Properties props = new Properties();
		props.put("bootstrap.servers",bootStrapServers);
		props.put("acks", "all");
		props.put("retries", 0);
		props.put("batch.size", 16384*4);
		props.put("linger.ms", 1);
		props.put("buffer.memory", 33554432);
		props.put("key.serializer", 
		         StringSerializer.class.getName());
		props.put("value.serializer", 
				StringSerializer.class.getName());

		props.put("max.block.ms",2500);

		return props;
	}
}
