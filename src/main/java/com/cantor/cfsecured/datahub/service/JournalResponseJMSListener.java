package com.cantor.cfsecured.datahub.service;

import java.time.LocalDate;
import java.util.Date;

import javax.jms.Message;
import javax.jms.TextMessage;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.constants.Constants;
import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.model.DataEventTask;

import lombok.extern.slf4j.Slf4j;
/*
 *  JMS Listener Implementation class
 * 
 * */
@Component
@Slf4j
public class JournalResponseJMSListener {
	
	private DataEventService dataEventService;
	
	private DataEventTaskServiceImpl dataTaskServiceImpl;
	
	public static final String BALANCES_UPDATE ="BALANCES_UPDATE";

	@Autowired
	public JournalResponseJMSListener( DataEventService dataEventService,
			DataEventTaskServiceImpl dataTaskServiceImpl) {
		
		this.dataEventService = dataEventService;
		this.dataTaskServiceImpl = dataTaskServiceImpl;
	
	}


	@JmsListener(destination = "${solace.jms.consumerQueueJndiName}", containerFactory = "cFactory")
	public void receiveMessage(Message message) throws Exception {
		log.info("Received new message {}", message.toString());

		try {
			if (message != null && message instanceof TextMessage) {

				String text = ((TextMessage) message).getText();
				log.info("TextMessage received: '%s'%n", text);
				DataEvent event = dataEventService.createDataEvent(BALANCES_UPDATE, LocalDate.now(), DataPublisherConstants.EVENT_TYPE_INTRA, null);
				createDataEventTask(text, event);
				dataEventService.updateDataEvent(event, DataPublisherConstants.DB_STATUS_PUBLISHED, DataPublisherConstants.DB_STATUS_PUBLISHED);

			}
		} catch (Exception e) {
			log.error(" Exception in reading the message from the queue {},", e);
		}

	}


	private DataEventTask createDataEventTask(String text, DataEvent event) {
		
		DataEventTask task = new DataEventTask();
		task.setEventId(event.getEventId());
		task.setJsonMsg(text);
		task.setStatus(Constants.PUBLISHED);
		task.setStatusDescription(Constants.PUBLISHED);
		task.setLastModifiedBy(Constants.SYSTEM);
		task.setLastModifiedTime(new Date());
		task.setCreationTime(new Date());
		
		task = dataTaskServiceImpl.save(task);
		
		return task;
	}
	
}
