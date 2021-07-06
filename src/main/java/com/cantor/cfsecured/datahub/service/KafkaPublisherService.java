package com.cantor.cfsecured.datahub.service;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.cantor.cfsecured.datahub.producer.KafkaMsgProducer;

@Service
public class KafkaPublisherService {

	@Autowired
	private KafkaMsgProducer producer;
	
	public void sendMsgToKafka(String topicName, String message) {
		//KafkaMsgProducer producer = new KafkaMsgProducer();
		producer.sendMessage(topicName, message);
	}
}
