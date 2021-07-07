package com.cantor.cfsecured.datahub.scheduler;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.constants.Constants;
import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.cantor.cfsecured.datahub.dao.DataEventTaskDependencyRepository;
import com.cantor.cfsecured.datahub.dao.DataEventTaskRepository;
import com.cantor.cfsecured.datahub.dao.DataTemplateRepository;
import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.model.DataEventTask;
import com.cantor.cfsecured.datahub.model.DataEventTaskDependency;
import com.cantor.cfsecured.datahub.model.DataTemplate;
import com.cantor.cfsecured.datahub.service.DataEventService;

@Component
public class CslTaskProcessor {

	@Autowired
	private DataEventTaskRepository dataEventTaskRepository;

	@Autowired
	private DataEventService dataEventService;

	@Autowired
	private DataTemplateRepository dataTemplateRepository;

	@Autowired
	private DataEventTaskDependencyRepository taskDependencyRepository;

	@Scheduled(fixedDelay = 1000)
	public void performDataEventTasksForEvent() {
		try {
			List<DataEventTask> dataEventTasks = dataEventTaskRepository
					.findByStatus(DataPublisherConstants.DB_STATUS_READY);

			if (dataEventTasks != null && !dataEventTasks.isEmpty()) {

				Map<Integer, List<DataEventTask>> tasksByEventMap = dataEventTasks.stream()
						.collect(Collectors.groupingBy(DataEventTask::getEventId));

				tasksByEventMap.keySet().stream().forEach(eventId -> {
					
					DataEvent dataEvent = dataEventService.findById(eventId);
					List<DataEventTask> tasksForEventId = tasksByEventMap.get(eventId);
				
					// get data template
					DataTemplate dataTemplate = this.dataTemplateRepository.findById(dataEvent.getTemplateId())
							.orElseThrow(() -> new RuntimeException(
									"DataTemplate not found with id " + dataEvent.getTemplateId()));
					
					updateTasksForEvent(tasksForEventId, dataTemplate);
				});

			}

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void updateTasksForEvent(List<DataEventTask> tasksForEventId, DataTemplate dataTemplate) {
		tasksForEventId.stream().forEach(task -> {
			
			// TODO :: Publishing logic based on the Protocol
			if (Constants.TEMPLATE_SUBTYPE_TASK.equals(dataTemplate.getTemplateSubType())) {

				DataEventTaskDependency dependency = taskDependencyRepository
						.findByTaskId(task.getTaskId());

				if (null == dependency) {
					updateEventTask(task);
				} else {
					Optional<DataEventTask> previousTask = dataEventTaskRepository
							.findById(dependency.getDependentTaskId());

					if (previousTask.isPresent()) {
						if (DataPublisherConstants.DB_STATUS_COMPLETED
								.equals(previousTask.get().getStatus())) {
							updateEventTask(task);
						}
					}
				}
			}
		});
	}

	public DataEventTask updateEventTask(DataEventTask dataEventTask) {

		dataEventTask.setLastModifiedTime(new Date(System.currentTimeMillis()));
		dataEventTask.setStatus(DataPublisherConstants.DB_STATUS_PUBLISHED);
		dataEventTask.setStatusDescription(DataPublisherConstants.DB_STATUS_PUBLISHED);
		dataEventTaskRepository.save(dataEventTask);

		return dataEventTask;
	}

}
