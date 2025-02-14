package com.cantor.cfsecured.datahub.service;

import javax.jms.Message;

import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

/*
 *  JMS Listener Implementation class
 * 
 * */
@Component
@Slf4j
public class JournalResponseJMSListener extends BaseJMSResponseHandler {

	public static final String BALANCES_UPDATE = "BALANCES_UPDATE";

	public JournalResponseJMSListener(DataEventService dataEventService, DataEventTaskServiceImpl dataTaskServiceImpl,
			DataTemplateService dataTemplateService, RestTemplateDetailsService restTemplateDetailsService) {
		super(dataEventService, dataTaskServiceImpl, dataTemplateService, restTemplateDetailsService);
		// TODO Auto-generated constructor stub
	}

	@JmsListener(destination = "${solace.jms.consumerQueueJndiName}", containerFactory = "cFactory")
	public void receiveMessage(Message message) throws Exception {
		log.info("Received new message {}", message.toString());

		try {
			super.processMessgae(message, BALANCES_UPDATE);

		} catch (Exception e) {
			log.error(" Exception in reading the message from the queue {},", e);
		}

	}

}
