package com.cantor.cfsecured.datahub.scheduler;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.cantor.cfsecured.datahub.dao.DataEventTaskDependencyRepository;
import com.cantor.cfsecured.datahub.dao.DataEventTaskRepository;
import com.cantor.cfsecured.datahub.model.DataEventTask;
import com.cantor.cfsecured.datahub.model.DataEventTaskDependency;

@Component
public class CslTaskProcessor {

	
	private DataEventTaskRepository dataEventTaskRepository;
	private DataEventTaskDependencyRepository taskDependencyRepository;
	
	@Autowired
	public CslTaskProcessor(DataEventTaskRepository dataEventTaskRepository,
			DataEventTaskDependencyRepository taskDependencyRepository) {
		
		this.dataEventTaskRepository = dataEventTaskRepository;
		this.taskDependencyRepository = taskDependencyRepository;
		
	}

	@Scheduled(fixedDelay = 5000)
	public void performDataEventTasksForEvent() {
		try {
			List<DataEventTask> dataEventTasks = dataEventTaskRepository
					.findCslTaskByStatus(DataPublisherConstants.DB_STATUS_READY);

			if (dataEventTasks != null && !dataEventTasks.isEmpty()) {

				Map<Integer, List<DataEventTask>> tasksByEventMap = dataEventTasks.stream()
						.collect(Collectors.groupingBy(DataEventTask::getEventId));

				tasksByEventMap.keySet().stream().forEach(eventId -> {
					List<DataEventTask> tasksForEventId = tasksByEventMap.get(eventId);
					updateTasksForEvent(tasksForEventId);
				});

			}

		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private void updateTasksForEvent(List<DataEventTask> tasksForEventId) {
		tasksForEventId.stream().forEach(task -> {
			DataEventTaskDependency dependency = taskDependencyRepository.findByTaskId(task.getTaskId());

			if (null == dependency) {
				updateEventTask(task);
			} else {
				Optional<DataEventTask> previousTask = dataEventTaskRepository
						.findById(dependency.getDependentTaskId());

				if (previousTask.isPresent()) {
					if (DataPublisherConstants.DB_STATUS_COMPLETED.equals(previousTask.get().getStatus())) {
						updateEventTask(task);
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
