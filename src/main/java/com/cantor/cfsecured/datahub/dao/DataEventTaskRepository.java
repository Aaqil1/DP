package com.cantor.cfsecured.datahub.dao;

import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import com.cantor.cfsecured.datahub.model.DataEventTask;

public interface DataEventTaskRepository extends CrudRepository<DataEventTask, Integer> {

	@Query(nativeQuery=true, value=" Select * from CPS_ODS.dbo.DataEventTask task inner join  CPS_ODS..DataEvent evt "
			+ " on evt.eventId = task.eventId  and evt.templateId "
			+ " in (select templateId from CPS_ODS.dbo.DataTemplates where templateType ='CSLJob') "
			+ " and task.status = ?1 ")
	List<DataEventTask> findCslTaskByStatus(String status);
	
	
	@Query(nativeQuery=true, value="Select * from CPS_ODS.dbo.DataEventTask where status = ?1")
	List<DataEventTask> findByStatus(String status);

	
	@Query(nativeQuery=true, value="Select * from CPS_ODS.dbo.DataEventTask where eventid = ?1")
	List<DataEventTask> findByEventId(Integer eventId);
	
	
	@Query(nativeQuery=true, value =" UPDATE DataEventTask SET status= ?1 , statusDescription = ?2 "
			+ " WHERE status= ?3 and taskId > ?4 ")
	void  updateDataEventTask (String newStatus, String statusMessage, Integer taskId, String currentStatuss);
}
