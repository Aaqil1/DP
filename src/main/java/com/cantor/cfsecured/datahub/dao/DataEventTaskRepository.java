package com.cantor.cfsecured.datahub.dao;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.cantor.cfsecured.datahub.model.DataEventTask;

public interface DataEventTaskRepository extends CrudRepository<DataEventTask, Integer> {

	@Query(nativeQuery=true, value=" Select * from CPS_ODS.dbo.DataEventTask task with (nolock) inner join  CPS_ODS..DataEvent evt with (nolock) "
			+ " on evt.eventId = task.eventId  and evt.templateId "
			+ " in (select templateId from CPS_ODS.dbo.DataTemplates with (nolock) where templateType ='CSLJob') "
			+ " and task.status = ?1 ")
	List<DataEventTask> findCslTaskByStatus(String status);
	
	
	@Query(nativeQuery=true, value="Select * from CPS_ODS.dbo.DataEventTask with (nolock) where status = ?1")
	List<DataEventTask> findByStatus(String status);

	
	@Query(nativeQuery=true, value="Select * from CPS_ODS.dbo.DataEventTask with (nolock) where eventid = ?1")
	List<DataEventTask> findByEventId(Integer eventId);
	
	
	@Query(nativeQuery=true, value =" UPDATE DataEventTask SET status= ?1 , statusDescription = ?2 "
			+ " WHERE status= ?4 and taskId = ?3 ")
	DataEventTask  updateDataEventTask (String newStatus, String statusMessage, Integer taskId, String currentStatus);
}
