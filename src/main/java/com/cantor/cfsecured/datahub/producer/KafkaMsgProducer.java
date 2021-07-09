package com.cantor.cfsecured.datahub.producer;

import java.util.Properties;

import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.config.ProducerConfig;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class KafkaMsgProducer {

	private Properties props; 
	
	public KafkaMsgProducer() {
		/*props = new Properties();
		//props.put("bootstrap.servers","localhost:9092");
		//props.put("bootstrap.servers",bootStrapServers);
		props.put("bootstrap.servers","njcfsapp-vd8.ny.cantor.com:9092,njcfsapp-vd9.ny.cantor.com:9092,njcfsapp-vd4.ny.cantor.com:9092");
		props.put("acks", "all");
		props.put("retries", 0);
		props.put("batch.size", 16384);
		props.put("linger.ms", 1);
		props.put("buffer.memory", 33554432);
		props.put("key.serializer", 
		         StringSerializer.class.getName());
		props.put("value.serializer", 
				StringSerializer.class.getName());*/
	}
	
	@Autowired
	@Qualifier("kafkaProducerProperties")
	public void setProps(Properties properties) {
		this.props = properties;
	}
	
	public Properties getProps() {
		return this.props;
	}
	
	public void sendMessage(String topicName, String msg) {
		
		Producer<String, String> producer = new KafkaProducer
		         <String, String>(props);
		long startTime = System.currentTimeMillis();
		System.out.println("start time in Producer"+ startTime);
		producer.send(new ProducerRecord<String, String>(topicName, Integer.toString(msg.length()), 
	        		msg));
		long endTime = System.currentTimeMillis();
        System.out.println("end time in producer "+endTime);
        float sec = (endTime - startTime) / 1000F;
        System.out.println("seconds lap in Producer "+sec);
	    log.info("Message sent successfully");
	    producer.close();
	}

}
