package com.cantor.cfsecured.datahub.scheduler;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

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

import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class CslGroupScheduler {

	private DataEventService dataEventService;
	private DataEventTaskDefRepository dataEventTaskDefRepository;
	private DataReaderRuleFactory readerRuleFactory;
	private DataTemplateRepository dataTemplateRepository;
	private DataEventDependencyService eventDependencyService;

	public static final int TASK_TEMPLATE = 0;
	
	@Getter 
	@Setter
	private DataEvent latestEvent ;
	
	@Autowired
	public CslGroupScheduler(DataEventService dataEventService, DataEventTaskDefRepository dataEventTaskDefRepository,
			DataReaderRuleFactory readerRuleFactory, DataTemplateRepository dataTemplateRepository,
			DataEventDependencyService eventDependencyService) {
		
		this.dataEventService = dataEventService;
		this.dataEventTaskDefRepository = dataEventTaskDefRepository;
		this.readerRuleFactory = readerRuleFactory;
		this.dataTemplateRepository = dataTemplateRepository;
		this.eventDependencyService = eventDependencyService;
		
	}

	@Scheduled(fixedDelay = 5000)
	public void getCslReadyEvents() {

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
		
		try {

			IntStream.range(0, cslEvents.size()).forEach(index -> {
	
				DataEventTaskDef definition = cslEvents.get(index);

				DataTemplate dataTemplate = dataTemplateRepository.findById(definition.getEventTemplateId())
						.orElseThrow(() -> new RuntimeException("DataTemplate not found with id " + event.getTemplateId()));

				List<Integer> templateIds = getGroupTemplateIds(event, cslEvents);

				List<DataEvent> dataEventList = dataEventService
						.getCslDataGroupPendingEventsByTemplateStatus(DataPublisherConstants.DB_STATUS_PENDING, templateIds);
				
				CslHandler cslJobHandler = readerRuleFactory.getCslJobHandler(definition.getTaskHandler());
				DataEvent cslEventReady = cslJobHandler.createSubType(dataEventList, dataTemplate, event);
				
				if(cslEventReady != null) {
					setLatestEvent(cslEventReady);
				}
				
				if (index == cslEvents.size() - 1 && getLatestEvent() != null) {
					eventDependencyService.createDataEventDependency(event.getEventId(), getLatestEvent().getEventId());
				}
				
			});

			dataEventService.updateDataEvent(event, DataPublisherConstants.DB_STATUS_PROCESSING, "Created Events !");
		}catch (Exception e) {
			e.printStackTrace();
			log.error(" Error in csl process group job {} ", e);
		}
	}

	private List<Integer> getGroupTemplateIds(DataEvent event, List<DataEventTaskDef> cslEvents) {
		List<Integer> templateIds = cslEvents.stream().map(csl -> csl.getEventTemplateId())
				.collect(Collectors.toList());
		templateIds.add(event.getTemplateId());
		return templateIds;
	}

}
