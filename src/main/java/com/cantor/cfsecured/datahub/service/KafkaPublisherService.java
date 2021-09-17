package com.cantor.cfsecured.datahub.service;


import org.apache.kafka.clients.producer.Producer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cantor.cfsecured.datahub.producer.KafkaMsgProducer;

@Service
public class KafkaPublisherService {

	@Autowired
	private KafkaMsgProducer kafkaMsgProducer;
	
	public void sendMsgToKafka(Producer<String, String> producer,String topicName, String message) {
		//KafkaMsgProducer producer = new KafkaMsgProducer();
		kafkaMsgProducer.sendMessage(producer , topicName, message);
	}
	
	public void closeProducer(Producer<String, String> producer) {
		kafkaMsgProducer.close(producer);
	}
	
	public void flushData(Producer<String, String> producer) {
		kafkaMsgProducer.flushData(producer);
	}
	
	public  Producer<String, String> initialize() {
		return kafkaMsgProducer.getProducer();
	}
}
