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
import com.cantor.cfsecured.datahub.dao.DataEventTaskRepository;
import com.cantor.cfsecured.datahub.dao.DataTemplateRepository;
import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.model.DataEventDependency;
import com.cantor.cfsecured.datahub.model.DataEventTaskDef;
import com.cantor.cfsecured.datahub.model.DataTemplate;
import com.cantor.cfsecured.datahub.service.DataEventDependencyService;
import com.cantor.cfsecured.datahub.service.DataEventService;
import com.cantor.cfsecured.datahub.service.DataReaderRuleFactory;
import com.cantor.cfsecured.datahub.service.RestHandler;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class BenchMarkLoadScheduler {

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

	public static final int TASK_TEMPLATE = 60;

	@Scheduled(fixedDelay = 5000)
	public void getCslReadyEvents() {

		List<DataEvent> dataEvents = dataEventService
				.getBenchmarkDataEventsByStatus(DataPublisherConstants.DB_STATUS_READY);

		if (!dataEvents.isEmpty()) {

			dataEvents.stream().forEach(event -> {
				List<DataEventTaskDef> restEvents = dataEventTaskDefRepository
						.findEventsByRestTemplate(event.getTemplateId());

				List<DataEventTaskDef> restTasksByEvent = restEvents.stream()
						.filter(csl -> csl.getEventTemplateId().equals(TASK_TEMPLATE)).collect(Collectors.toList());

				if (restTasksByEvent.isEmpty()) {
					processRestTemplateJob(event, restEvents);
				} else {
					dataEventService.updateDataEvent(event, DataPublisherConstants.DB_STATUS_PENDING, "Pending");
				}

			});
		}
	}

	private void processRestTemplateJob(DataEvent event, List<DataEventTaskDef> restEvents) {

		try {

			IntStream.range(0, restEvents.size()).forEach(index -> {

				DataEventTaskDef definition = restEvents.get(index);

				DataTemplate dataTemplate = dataTemplateRepository.findById(definition.getEventTemplateId())
						.orElseThrow(
								() -> new RuntimeException("DataTemplate not found with id " + event.getTemplateId()));

				List<DataEvent> dataEventList = dataEventService
						.getBenchmarkDataEventsByStatus(DataPublisherConstants.DB_STATUS_PENDING);

				RestHandler restHandler = readerRuleFactory.getRestHandler(definition.getTaskHandler());
				DataEvent restEventReady = restHandler.createSubType(dataEventList, dataTemplate, event);

				if (index == restEvents.size() - 1) {
					eventDependencyService.createDataEventDependency(event.getEventId(), restEventReady.getEventId());
				}
			});

			dataEventService.updateDataEvent(event, DataPublisherConstants.DB_STATUS_PROCESSING, "Created Events !");
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void processReadyStateEvent(DataEvent event, List<DataEventTaskDef> cslEvents) {
		try {

			DataTemplate dataTemplate = dataTemplateRepository.findById(event.getTemplateId())
					.orElseThrow(() -> new RuntimeException("DataTemplate not found with id " + event.getTemplateId()));

			DataEventTaskDef dataEventTaskDef = cslEvents.stream()
					.filter(csl -> csl.getEventTemplateId().equals(dataTemplate.getTemplateId())).findFirst()
					.orElseThrow(() -> new RuntimeException("Could not find " + event.getTemplateId()));

			List<DataEvent> dataEventList = dataEventService
					.getBenchmarkDataEventsByStatus(DataPublisherConstants.DB_STATUS_PENDING);

			RestHandler restHandler = readerRuleFactory.getRestHandler(dataEventTaskDef.getTaskHandler());
			restHandler.createSubType(dataEventList, dataTemplate, event);

		} catch (Exception e) {
			dataEventService.updateDataEvent(event, DataPublisherConstants.DB_STATUS_FAILED,
					Constants.TASK_CREATION_ERROR);

			e.printStackTrace();
		}

	}

}
