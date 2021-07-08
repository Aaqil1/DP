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
import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.model.DataEventTaskDef;
import com.cantor.cfsecured.datahub.service.DataEventDependencyService;
import com.cantor.cfsecured.datahub.service.DataEventService;

@Component
public class YTDScheduler {

	@Autowired
	private DataEventService dataEventService;

	@Autowired
	private DataEventTaskDefRepository dataEventTaskDefRepository;

	@Autowired
	private DataEventDependencyService eventDependencyService;

	@Autowired
	private CslJobScheduler jobScheduler;

	@Scheduled(fixedDelay = 1000)
	public void getCslReadyEvents() {

		System.out.println("***************************");

		List<DataEvent> dataEvents = dataEventService.getCslDataEventsByStatus(DataPublisherConstants.DB_STATUS_READY);

		if (!dataEvents.isEmpty()) {

			List<DataEventTaskDef> cslEvents = dataEventTaskDefRepository.findByCslEvents();
		
			List<DataEventTaskDef> cslNonGroupEvents = cslEvents.stream()
					.filter(event -> !event.getTaskType().equals(Constants.GROUP)).collect(Collectors.toList());
		
			List<Integer> cslGroupTemplateIds =  cslEvents.stream()
					.filter(event -> event.getTaskType().equals(Constants.GROUP))
					.map(DataEventTaskDef::getTemplateId)
					.collect(Collectors.toList());

			List<DataEvent> dataEventGroups = dataEvents.stream().filter(event -> cslGroupTemplateIds.contains(event.getTemplateId()))
					.collect(Collectors.toList());
			
			System.out.println("no of ytd jobs" + dataEventGroups.size());
			dataEventGroups.stream().forEach(event ->{
			
				List<DataEventTaskDef> finalList = cslNonGroupEvents.stream().
						filter(csl -> event.getTemplateId().equals(csl.getTemplateId()))
						.collect(Collectors.toList());
				
			processYTDJob(event, finalList);
			
			});
			

		}
	}

	private void processYTDJob(DataEvent event, List<DataEventTaskDef> cslEvents) {

		
		IntStream.range(0, cslEvents.size()).forEach(index -> {
			if (cslEvents.get(index).getTemplateId().equals(event.getTemplateId())) {
				DataEvent cslEventReady = dataEventService.createCslDataEvent(cslEvents.get(index).getJobId(),
						event.getBusinessDate().toLocalDate(), "EOD", DataPublisherConstants.DB_STATUS_READY);
				jobScheduler.processReadyStateEvent(cslEventReady, cslEvents);
				if (index == cslEvents.size() - 1) {
					eventDependencyService.createDataEventDependency(event.getEventId(), cslEventReady.getEventId());
				}
			}

		});
		dataEventService.updateDataEvent(event, DataPublisherConstants.DB_STATUS_PENDING, "Created Events !");
	}

}
