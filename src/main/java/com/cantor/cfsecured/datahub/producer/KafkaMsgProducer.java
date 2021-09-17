package com.cantor.cfsecured.datahub.producer;

import java.util.Properties;
import java.util.concurrent.TimeUnit;

import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class KafkaMsgProducer {

	private Properties props; 
	
	public KafkaMsgProducer() {
		
	}
	
	@Autowired
	@Qualifier("kafkaProducerProperties")
	public void setProps(Properties properties) {
		this.props = properties;
	}
	
	public Properties getProps() {
		return this.props;
	}
	
	public Producer<String, String> getProducer() {
		return new KafkaProducer <String, String>(props);

	}
	public void sendMessage(Producer<String, String> producer, String topicName, String msg) {
	
	
	 producer.send(new ProducerRecord<String, String>(topicName, Integer.toString(msg.length()), 
	        		msg));
	 log.info("Message sent successfully");
	    
	}
	
	public void flushData(Producer<String, String> producer) {
		producer.flush();
	}
	
	public void close(Producer<String, String> producer) {
		producer.close(90000, TimeUnit.MILLISECONDS);
	}

}
