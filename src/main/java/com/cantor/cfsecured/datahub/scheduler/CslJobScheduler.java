package com.cantor.cfsecured.datahub.scheduler;

import java.util.ArrayList;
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
import com.cantor.cfsecured.datahub.dao.DataTemplateRepository;
import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.model.DataEventDependency;
import com.cantor.cfsecured.datahub.model.DataEventTask;
import com.cantor.cfsecured.datahub.model.DataEventTaskDef;
import com.cantor.cfsecured.datahub.model.DataTemplate;
import com.cantor.cfsecured.datahub.service.CslJobHandler;
import com.cantor.cfsecured.datahub.service.DataEventDependencyService;
import com.cantor.cfsecured.datahub.service.DataEventService;
import com.cantor.cfsecured.datahub.service.DataReaderRuleFactory;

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
	private DataTemplateRepository dataTemplateRepository;

	@Autowired
	private DataEventDependencyService eventDependencyService;
	
	@Autowired
	private DataReaderRuleFactory readerRuleFactory;

	@Scheduled(cron = "0/15 * * * * *")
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

		DataEventDependency dependency = eventDependencyService.getDataEventDependency(event.getEventId());

		try {
			if (dependency != null) {
				DataEvent prevEvent = dataEventService.findById(dependency.getDependentEventId());

				udpdatEventCompletionStatus(prevEvent, event);

			} else {

				udpdatEventCompletionStatus(null, event);
			}

		} catch (Exception e) {

			e.printStackTrace();
		}
	}

	private void udpdatEventCompletionStatus(DataEvent preEvent, DataEvent event) {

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

				DataTemplate dataTemplate = this.dataTemplateRepository.findById(event.getTemplateId()).orElseThrow(
						() -> new RuntimeException("DataTemplate not found with id " + event.getTemplateId()));

				if (Constants.TEMPLATE_SUBTYPE_EVENT.equals(dataTemplate.getTemplateSubType())) {
					dataEventService.updateDataEvent(event, DataPublisherConstants.DB_STATUS_COMPLETED,
							Constants.EVENT_SUCCESSFULL);
				} else if (Constants.TEMPLATE_SUBTYPE_TASK.equals(dataTemplate.getTemplateSubType())) {

					updateEventStatusBasedOnTasks(event, dataEventTaskList);
				}
			} else {
				dataEventService.updateDataEvent(event, DataPublisherConstants.DB_STATUS_FAILED,
						Constants.EVENT_FAILED);
			}

			log.info(" Updated the event status based on dependent");
		}else {
			log.info(" Could not update the event status based on dependent");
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

	@Scheduled(fixedDelay = 1000)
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

		List<DataEventTaskDef> cslEvents = dataEventTaskDefRepository.findByCslEvents();
	
		List<Integer> cslGroupTemplateIds =  cslEvents.stream()
				.filter(csl -> csl.getTaskType().equals(Constants.GROUP))
				.map(DataEventTaskDef::getTemplateId)
				.collect(Collectors.toList());

		DataEventDependency dependency = eventDependencyService.getDataEventDependency(event.getEventId());

		DataTemplate dataTemplate = this.dataTemplateRepository.findById(event.getTemplateId())
				.orElseThrow(() -> new RuntimeException("DataTemplate not found with id " + event.getTemplateId()));

		if (dependency == null) {
			if (Constants.TEMPLATE_SUBTYPE_TASK.equals(dataTemplate.getTemplateSubType())) {
				dataEventService.createDataEventTasks(event.getEventId());
				dataEventService.updateDataEvent(event, DataPublisherConstants.DB_STATUS_PROCESSING,
						Constants.EVENT_PROCESSING);
			} else {
				dataEventService.updateDataEvent(event, DataPublisherConstants.DB_STATUS_READY,
						Constants.EVENT_READY_MSG);
			}
		} else {
			DataEvent dataEvent = dataEventService.findById(dependency.getDependentEventId());

			if (dataEvent != null) {
				if (DataPublisherConstants.DB_STATUS_COMPLETED.equals(dataEvent.getStatus())) {
					
					
					if (cslGroupTemplateIds.contains(event.getTemplateId())) {
						dataEventService.updateDataEvent(event, DataPublisherConstants.DB_STATUS_COMPLETED,
								Constants.EVENT_SUCCESSFULL);
					}
					else if (Constants.TEMPLATE_SUBTYPE_TASK.equals(dataTemplate.getTemplateSubType())) {
						dataEventService.createDataEventTasks(event.getEventId());
						dataEventService.updateDataEvent(event, DataPublisherConstants.DB_STATUS_PROCESSING,
								Constants.EVENT_PROCESSING);
					}  
					else {
						dataEventService.updateDataEvent(event, DataPublisherConstants.DB_STATUS_READY,
								Constants.EVENT_READY_MSG);
					}
				}
			}
		}
	}

	@Scheduled(fixedDelay = 5000)
	public void getCslReadyEvents() {

		log.info("Start processing csljobs  - Ready");

		List<DataEvent> dataEvents = dataEventService.getCslDataEventsByStatus(DataPublisherConstants.DB_STATUS_READY);

		if (!dataEvents.isEmpty()) {

			List<DataEventTaskDef> cslEvents = dataEventTaskDefRepository.findByCslEvents();
			
			List<DataEventTaskDef> cslNonGroupEvents = cslEvents.stream()
					.filter(event -> !event.getTaskType().equals(Constants.GROUP)).collect(Collectors.toList());
			
			List<Integer> cslGroupTemplateIds =  cslEvents.stream()
					.filter(event -> event.getTaskType().equals(Constants.GROUP))
					.map(DataEventTaskDef::getTemplateId)
					.collect(Collectors.toList());
			
			dataEvents.stream().forEach( event -> {
				if(!cslGroupTemplateIds.contains(event.getTemplateId())){
					processReadyStateEvent(event, cslNonGroupEvents);
				}
			});
			

		}
		log.info("End processing csljobs  - Ready");

	}


	public void processReadyStateEvent(DataEvent event,List<DataEventTaskDef> cslEvents) {
		try {
			log.info(" Processing the ready event {} ", event.getEventId());

			DataTemplate dataTemplate = dataTemplateRepository.findById(event.getTemplateId())
					.orElseThrow(() -> new RuntimeException("DataTemplate not found with id " + event.getTemplateId()));

			
			DataEventTaskDef dataEventTaskDef = cslEvents.stream()
					.filter(csl-> csl.getEventTemplateId().equals(dataTemplate.getTemplateId())).findFirst()
					.orElseThrow(() -> new RuntimeException("Could not find " + event.getTemplateId()));
			List<DataEvent> dataEventList = new ArrayList<DataEvent>();
			if (dataEventTaskDef != null ) {

				dataEventList = dataEventService
						.getCslDataPendingEventsByStatus(DataPublisherConstants.DB_STATUS_PENDING);
			}
			if (Constants.TEMPLATE_SUBTYPE_EVENT.equals(dataTemplate.getTemplateSubType())) {

				if (Constants.KAFKA_PROTOCOL.equals(dataTemplate.getDistributionInfo())) {
					CslJobHandler cslJobHandler = readerRuleFactory.getCslJobHandler(dataEventTaskDef.getTaskHandler());
					DataEvent newEvent = cslJobHandler.addSubEvent(dataTemplate, event);
					createEventDependencyBasedOnPendingEvents(newEvent, dataEventList);
					eventDependencyService.createDataEventDependency(event.getEventId(), newEvent.getEventId());
				}
				dataEventService.updateDataEvent(event, DataPublisherConstants.DB_STATUS_PROCESSING,
						Constants.TASK_CREATION_DONE);

			} else if (Constants.TEMPLATE_SUBTYPE_TASK.equals(dataTemplate.getTemplateSubType())) {
				dataEventService.updateDataEvent(event, DataPublisherConstants.DB_STATUS_PENDING,
						Constants.EVENT_PENDING_MSG);
				createEventDependencyBasedOnPendingEvents(event, dataEventList);
			}

		} catch (Exception e) {
			dataEventService.updateDataEvent(event, DataPublisherConstants.DB_STATUS_FAILED,
					Constants.TASK_CREATION_ERROR);
		}

	}

	private void createEventDependencyBasedOnPendingEvents(DataEvent event, List<DataEvent> dataEventList) {
		if (!dataEventList.isEmpty()) {
			List<DataEventDependency> dataEvents = eventDependencyService
					.getDataEventsByDependent(dataEventList.get(0).getEventId());
			if (dataEvents.isEmpty()) {
				eventDependencyService.createDataEventDependency(event.getEventId(), dataEventList.get(0).getEventId());
			} else {
				eventDependencyService.createDataEventDependency(event.getEventId(), dataEvents.get(0).getEventId());
			}
		}
	}

}
