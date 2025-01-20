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
public class FxJMSListener extends BaseJMSResponseHandler {

	public static final String FX_CCY = "FX_CCY";
	
	public FxJMSListener(DataEventService dataEventService, DataEventTaskServiceImpl dataTaskServiceImpl,
			DataTemplateService dataTemplateService, RestTemplateDetailsService restTemplateDetailsService) {

		super(dataEventService, dataTaskServiceImpl, dataTemplateService, restTemplateDetailsService);

	}

	@JmsListener(destination = "${fx.jms.consumerQueueJndiName}", containerFactory = "fxFactory")
	public void receiveMessage(Message message) throws Exception {
		log.info("Received new message {}", message.toString());

		try {
			super.processMessgae(message, FX_CCY);
			
		} catch (Exception e) {
			log.error(" Exception in reading the message from the queue {},", e);
		}

	}



}
