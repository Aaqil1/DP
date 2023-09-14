package com.cantor.cfsecured.datahub.dao;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.query.Procedure;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.utils.SQLUtils;

public interface DataEventRepository extends CrudRepository<DataEvent, Integer> {

	@Query(nativeQuery=true, value="Select * from CPS_ODS.dbo.DataEvent dataEvent with (nolock) where dataEvent.templateId = ?1 and dataEvent.FileName=?2 and dataEvent.status != 'Failed'")
	List<DataEvent> getFileProcessingStatus(Integer templateId, String fileName);
	
	@Query(nativeQuery=true, value="Select * from CPS_ODS.dbo.DataEvent dataEvent with (nolock) where dataEvent.status = 'Ready' and dataEvent.templateId in (select templateId from CPS_ODS.dbo.DataTemplates with (nolock) where templateType='SQL' and sourceType='DB')")
	List<DataEvent> getDBDataEventsInReady();
	
	@Procedure(procedureName = "CPS_ODS.dbo.CreateDataEventTasks")
	void createDataEventTasks(@Param("eventId")int eventId);
	
	@Query(nativeQuery=true, value="Select * from CPS_ODS.dbo.DataEvent dataEvent with (nolock) where dataEvent.status = ?1 and "
			+ " dataEvent.templateId in (select templateId from CPS_ODS.dbo.DataTemplates with (nolock) where templateType='CSLJob') "
			+ " order by businessDate asc ")
	List<DataEvent> getCslDataEventsByStatus(String status);
	
	@Query(nativeQuery=true, value="Select * from CPS_ODS.dbo.DataEvent dataEvent with (nolock) where dataEvent.status = ?1 order by eventid desc ")
	List<DataEvent> getCslDataPendingEventsByStatus(String status);
	
	@Transactional("transactionManager")
	@Modifying
	@Query(nativeQuery=true, value= SQLUtils.CREATE_DATA_EVENTS_FOR_RANGE)
	void createDataEventForDateRange(@Param("templateId")Integer templateId,@Param("templateName")String templateName, 
			@Param("params")String params,@Param("fromDate")LocalDate fromDate,@Param("toDate") LocalDate toDate);
	
	
	@Query(nativeQuery=true, value="Select * from CPS_ODS.dbo.DataEvent dataEvent with (nolock) where dataEvent.status = 'Ready' "
			+ "and dataEvent.templateId in (select templateId from CPS_ODS.dbo.DataTemplates with (nolock) where templateType='REST' "
			+ "and sourceType='DB')")
	List<DataEvent> getReadyRestTemplateEvents();
	
	@Query(nativeQuery = true, value = SQLUtils.GET_CSL_EVENTS_BY_TEMPLATE_STATUS)
	List<DataEvent> getCslDataGroupPendingEventsByTemplateStatus(String status, List<Integer> templateIds);

}
