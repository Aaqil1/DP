package com.cantor.cfsecured.datahub.scheduler;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.constants.Constants;
import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.cantor.cfsecured.datahub.dao.DataEventTaskDefRepository;
import com.cantor.cfsecured.datahub.dao.DataTemplateRepository;
import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.model.DataEventTaskDef;
import com.cantor.cfsecured.datahub.model.DataTemplate;
import com.cantor.cfsecured.datahub.service.CslHandler;
import com.cantor.cfsecured.datahub.service.DataEventDependencyService;
import com.cantor.cfsecured.datahub.service.DataEventService;
import com.cantor.cfsecured.datahub.service.DataReaderRuleFactory;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class CslGroupScheduler {

	@Autowired
	private DataEventService dataEventService;

	@Autowired
	private DataEventTaskDefRepository dataEventTaskDefRepository;

	@Autowired
	private DataReaderRuleFactory readerRuleFactory;

	@Autowired
	private DataTemplateRepository dataTemplateRepository;

	@Autowired
	private DataEventDependencyService eventDependencyService;

	public static final int TASK_TEMPLATE = 0;

	@Scheduled(fixedDelay = 1000)
	public void getCslReadyEvents() {

		System.out.println("***************************");

		List<DataEvent> dataEvents = dataEventService.getCslDataEventsByStatus(DataPublisherConstants.DB_STATUS_READY);

		if (!dataEvents.isEmpty()) {

			dataEvents.stream().forEach(event -> {
				List<DataEventTaskDef> cslEvents = dataEventTaskDefRepository
						.findEventsByCslTemplate(event.getTemplateId());
				
				List<DataEventTaskDef> cslTasksByEvent = cslEvents.stream()
						.filter(csl -> csl.getEventTemplateId().equals( TASK_TEMPLATE)).collect(Collectors.toList());

				if(cslTasksByEvent.isEmpty()) {
					processGroupJob(event, cslEvents);
				}else {
					dataEventService.updateDataEvent(event, DataPublisherConstants.DB_STATUS_PENDING ,"Pending");
				}

			});
		}
	}

	private void processGroupJob(DataEvent event, List<DataEventTaskDef> cslEvents) {

		IntStream.range(0, cslEvents.size()).forEach(index -> {

			DataEventTaskDef definition = cslEvents.get(index);
			
			

			DataTemplate dataTemplate = dataTemplateRepository.findById(definition.getEventTemplateId())
					.orElseThrow(() -> new RuntimeException("DataTemplate not found with id " + event.getTemplateId()));

			List<DataEvent> dataEventList = dataEventService
					.getCslDataPendingEventsByStatus(DataPublisherConstants.DB_STATUS_PENDING);

			CslHandler cslJobHandler = readerRuleFactory.getCslJobHandler(definition.getTaskHandler());
			DataEvent cslEventReady = cslJobHandler.createSubType(dataEventList, dataTemplate, event);

			if (index == cslEvents.size() - 1) {
				eventDependencyService.createDataEventDependency(event.getEventId(), cslEventReady.getEventId());
			}

		});

		dataEventService.updateDataEvent(event, DataPublisherConstants.DB_STATUS_PROCESSING, "Created Events !");
	}

	public void processReadyStateEvent(DataEvent event, List<DataEventTaskDef> cslEvents) {
		try {
			log.info(" Processing the ready event {} ", event.getEventId());

			DataTemplate dataTemplate = dataTemplateRepository.findById(event.getTemplateId())
					.orElseThrow(() -> new RuntimeException("DataTemplate not found with id " + event.getTemplateId()));

			DataEventTaskDef dataEventTaskDef = cslEvents.stream()
					.filter(csl -> csl.getEventTemplateId().equals(dataTemplate.getTemplateId())).findFirst()
					.orElseThrow(() -> new RuntimeException("Could not find " + event.getTemplateId()));

			List<DataEvent> dataEventList = dataEventService
					.getCslDataPendingEventsByStatus(DataPublisherConstants.DB_STATUS_PENDING);

			CslHandler cslJobHandler = readerRuleFactory.getCslJobHandler(dataEventTaskDef.getTaskHandler());
			cslJobHandler.createSubType(dataEventList, dataTemplate, event);

		} catch (Exception e) {
			dataEventService.updateDataEvent(event, DataPublisherConstants.DB_STATUS_FAILED,
					Constants.TASK_CREATION_ERROR);
		}

	}

}
