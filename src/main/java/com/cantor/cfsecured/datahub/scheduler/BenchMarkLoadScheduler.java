package com.cantor.cfsecured.datahub.scheduler;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.constants.Constants;
import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.cantor.cfsecured.datahub.dao.DataEventTaskDefRepository;
import com.cantor.cfsecured.datahub.dao.DataEventTaskRepository;
import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.model.DataEventDependency;
import com.cantor.cfsecured.datahub.model.DataEventTaskDef;
import com.cantor.cfsecured.datahub.service.DataEventDependencyService;
import com.cantor.cfsecured.datahub.service.DataEventService;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class BenchMarkLoadScheduler {
	@Autowired
	private DataEventTaskRepository dataEventTaskRepository;

	@Autowired
	private DataEventService dataEventService;

	@Autowired
	private DataEventTaskDefRepository dataEventTaskDefRepository;

	@Autowired
	private DataEventDependencyService eventDependencyService;

	public static final int TASK_TEMPLATE = 50;

	@Scheduled(cron = "0 0/15 * * * *")
	public void LoadBenchmarkDetails() {

		log.info("Start Load  - benchmark Details");

		List<DataEvent> dataEvents = dataEventService
				.getCslDataEventsByStatus(DataPublisherConstants.DB_STATUS_PROCESSING);

		if (!dataEvents.isEmpty()) {

			dataEvents.stream().forEach(event -> updateProcessingEvent(event));
		}

		log.info("End Load  - benchmark Details");

	}

	private void updateProcessingEvent(DataEvent event) {

		List<DataEventTaskDef> events = dataEventTaskDefRepository.findEventsByCslTemplate(event.getTemplateId());
		List<DataEventTaskDef> eventTasks = events.stream()
				.filter(csl -> csl.getEventTemplateId().equals(TASK_TEMPLATE)).collect(Collectors.toList());

		try {
			if(!eventTasks.isEmpty())
			dataEventService.updateDataEvent(event, DataPublisherConstants.DB_STATUS_COMPLETED,
					Constants.EVENT_SUCCESSFULL);

		} catch (Exception e) {

			e.printStackTrace();
		}
	}

}
