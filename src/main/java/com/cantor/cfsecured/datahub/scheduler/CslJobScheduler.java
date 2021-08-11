package com.cantor.cfsecured.datahub.scheduler;

import java.util.Comparator;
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
import com.cantor.cfsecured.datahub.model.DataEventTask;
import com.cantor.cfsecured.datahub.model.DataEventTaskDef;
import com.cantor.cfsecured.datahub.service.DataEventDependencyService;
import com.cantor.cfsecured.datahub.service.DataEventService;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class CslJobScheduler {

	@Autowired
	private DataEventTaskRepository dataEventTaskRepository;

	@Autowired
	private DataEventService dataEventService;

	@Autowired
	private DataEventTaskDefRepository dataEventTaskDefRepository;


	@Autowired
	private DataEventDependencyService eventDependencyService;

	public static final int TASK_TEMPLATE = 0;

	public static final String CSL_JOB = "CSLJob";

	 @Scheduled(cron = "0/5 * * * * *")
	public void updateProcessedCslJobs() {

		log.info("Start updating csljobs  - Processing");

		List<DataEvent> dataEvents = dataEventService
				.getCslDataEventsByStatus(DataPublisherConstants.DB_STATUS_PROCESSING);

		if (!dataEvents.isEmpty()) {

			dataEvents.stream().forEach(event -> updateProcessingEvent(event));
		}

		log.info("End updating csljobs  - Processing");

	}

	private void updateProcessingEvent(DataEvent event) {

		log.info("Start updating csljobs  - Processing {} ", event.getEventId());

		List<DataEventTaskDef> cslEvents = dataEventTaskDefRepository.findEventsByCslTemplate(event.getTemplateId());
		List<DataEventTaskDef> cslTasksByEvent = cslEvents.stream()
				.filter(csl -> csl.getEventTemplateId().equals(TASK_TEMPLATE)).collect(Collectors.toList());
		DataEventDependency dependency = eventDependencyService.getDataEventDependency(event.getEventId());

		try {
			if (dependency != null) {
				DataEvent prevEvent = dataEventService.findById(dependency.getDependentEventId());

				udpdatEventCompletionStatus(prevEvent, event, cslTasksByEvent);

			} else {

				udpdatEventCompletionStatus(null, event, cslTasksByEvent);
			}

		} catch (Exception e) {

			e.printStackTrace();
		}
	}

	private void udpdatEventCompletionStatus(DataEvent preEvent, DataEvent event, List<DataEventTaskDef> cslEvents) {

		boolean isDependentCompleted = (preEvent != null)
				? (DataPublisherConstants.DB_STATUS_FAILED.equals(preEvent.getStatus())
						|| DataPublisherConstants.DB_STATUS_COMPLETED.equals(preEvent.getStatus()))
				: Boolean.TRUE;

		boolean isDependentSuccess = (preEvent != null)
				? DataPublisherConstants.DB_STATUS_COMPLETED.equals(preEvent.getStatus())
				: Boolean.TRUE;

		if (isDependentCompleted) {
			if (isDependentSuccess) {
				List<DataEventTask> dataEventTaskList = dataEventTaskRepository.findByEventId(event.getEventId());

				updateCslEventUnderProcessing(event, cslEvents, dataEventTaskList);
			} else {
				dataEventService.updateDataEvent(event, DataPublisherConstants.DB_STATUS_FAILED,
						Constants.EVENT_FAILED);
			}

			log.info(" Updated the event status based on dependent");
		} else {
			log.info(" Could not update the event status based on dependent");
		}
	}

	private void updateCslEventUnderProcessing(DataEvent event, List<DataEventTaskDef> cslEvents,
			List<DataEventTask> dataEventTaskList) {
		
			if (cslEvents.isEmpty()) {
				dataEventService.updateDataEvent(event, DataPublisherConstants.DB_STATUS_COMPLETED,
						Constants.EVENT_SUCCESSFULL);
			} else {

				updateEventStatusBasedOnTasks(event, dataEventTaskList);
			}
		
	}

	private void updateEventStatusBasedOnTasks(DataEvent event, List<DataEventTask> dataEventTaskList) {
		boolean isTaskPending = dataEventTaskList.stream()
				.anyMatch(task -> (DataPublisherConstants.DB_STATUS_PUBLISHED.equals(task.getStatus())
						|| DataPublisherConstants.DB_STATUS_READY.equals(task.getStatus())));

		if (!isTaskPending) {

			boolean isAllSuccess = dataEventTaskList.stream()
					.allMatch(task -> DataPublisherConstants.DB_STATUS_COMPLETED.equals(task.getStatus()));

			if (isAllSuccess) {
				dataEventService.updateDataEvent(event, DataPublisherConstants.DB_STATUS_COMPLETED,
						Constants.EVENT_SUCCESSFULL);
			} else {
				dataEventService.updateDataEvent(event, DataPublisherConstants.DB_STATUS_FAILED,
						Constants.EVENT_FAILED);
			}
		}
	}

	@Scheduled(fixedDelay = 10000)
	public void getCslPendingEvents() {

		log.info("Start processing csljobs  - Pending");

		List<DataEvent> dataEvents = dataEventService
				.getCslDataPendingEventsByStatus(DataPublisherConstants.DB_STATUS_PENDING);

		if (!dataEvents.isEmpty()) {

			Comparator<DataEvent> eventAsc = (e1, e2) -> Integer.compare(e1.getEventId(), e2.getEventId());
			dataEvents = dataEvents.stream().sorted(eventAsc).collect(Collectors.toList());

			dataEvents.stream().forEach(event -> processPendingStateEvent(event));
		}

		log.info("End processing csljobs  - Pending");

	}

	private void processPendingStateEvent(DataEvent event) {

		log.info("process Pending Event - {}", event.getEventId());

		List<DataEventTaskDef> cslEvents = dataEventTaskDefRepository.findEventsByCslTemplate(event.getTemplateId());

		List<DataEventTaskDef> cslTasksByEvent = cslEvents.stream()
				.filter(csl -> csl.getEventTemplateId().equals(TASK_TEMPLATE)).collect(Collectors.toList());

		DataEventDependency dependency = eventDependencyService.getDataEventDependency(event.getEventId());

		if (dependency == null) {

			updatePendingEvent(event, cslTasksByEvent);
		} else {
			DataEvent dependentEvent = dataEventService.findById(dependency.getDependentEventId());

			if (dependentEvent != null) {
				if (DataPublisherConstants.DB_STATUS_COMPLETED.equals(dependentEvent.getStatus())) {
					updatePendingEvent(event, cslTasksByEvent);

				}
			}
		}
	}

	private void updatePendingEvent(DataEvent event, List<DataEventTaskDef> cslTasksByEvent) {
		if (cslTasksByEvent.isEmpty()) {
			dataEventService.updateDataEvent(event, DataPublisherConstants.DB_STATUS_READY, Constants.EVENT_READY_MSG);
		} else {
			dataEventService.createDataEventTasks(event.getEventId());
			dataEventService.updateDataEvent(event, DataPublisherConstants.DB_STATUS_PROCESSING,
					Constants.EVENT_PROCESSING);
		}
	}

}
