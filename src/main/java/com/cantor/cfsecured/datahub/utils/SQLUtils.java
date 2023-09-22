package com.cantor.cfsecured.datahub.utils;

public final class SQLUtils {
	
	public static final String DATA_EVENT_BY_STATUS = " Select * from CPS_ODS.dbo.DataEventTask t with (nolock) "
			+ " INNER JOIN CPS_ODS..DataEvent e with (nolock) "
			+ " ON t.eventId =e.eventId "
			+ " AND e.templateId IN (SELECT templateId FROM DataTemplates with (nolock) where sourceType = 'CSLJob') "
			+ " where t.status = ?1 ";

	public static final String PREV_TASK_BY_SEQ = "Select * from CPS_ODS.dbo.DataEventTask with (nolock) where msgRefId = ?1 and creationTime >= ?2 ";

	public static final String SPROC_COPY_EOD_DERIVED_POS = "{CALL CPS_DW..LoadDerivedPosTaxlotsToEod(:businessDate)}";
	
	public static final String GET_DEPENDENCY_TASK ="select * from CPS_ODS..DataEventTaskDependency with (nolock) WHERE taskId = ?1 ";
	
	public static final String GET_EVENT_DEF = "select * from DataEventTaskDef with (nolock) where eventtemplateId = ?1 ";
	
	public static final String GET_ALL_CSL_EVENTS = "select * from DataEventTaskDef with (nolock) where eventtemplateId  <> 0 Order by Seq  ";
	
	public static final String GET_EVENTS_BY_CSL_TEMPLATE = "select * from CPS_ODS..DataEventTaskDef with (nolock) where templateId = ?1 Order by Seq ";
	
	public static final String GET_EVENT_DEPENDENCY_BY_EVENT  ="select * from CPS_ODS..DataEventDependency with (nolock) where eventId = ?1 ";
	
	public static final String GET_EVENT_DEPENDENCY_BY_DEPENDENTS = " select * from CPS_ODS..DataEventDependency with (nolock) "
			+ " where dependentEventId =?1 order by eventId desc ";
	
	public static final String CREATE_DATA_EVENTS_FOR_RANGE = " INSERT INTO CPS_ODS..DataEvent "
			+ "	(templateId, fileName, businessDate, tmTotal, status, statusDescription, creationTime, "
			+ "	 lastModifiedTime, lastModifiedBy, eventType, params) "
			+ "	SELECT :templateId, :templateName, BusinessDate, 0, 'Ready', 'Reprocessing', GETDATE(), GETDATE(), "
			+ "	 'SYSTEM', 'EOD', :params "
			+ "	FROM (SELECT DISTINCT CAST(KnowDate AS DATE) AS BusinessDate "
			+ "	 FROM CPS_RDS..BusinessDayDim WHERE knowdate BETWEEN :fromDate and :toDate) "
			+ "	 AS t ORDER BY BusinessDate ";
	
	public static final String IS_HFT_ACCOUNT = " select isHft from CPS_RDS..Account with (nolock) where AcctNbr=?1 ";

	public static final String IS_STOCK_AVAILABLE_ACCOUNT = " select count(1) from CPS_DW..FCT_STK_ACTIVITY with (nolock) where AcctNbr=?1 "
			+ " and entrydate between ?2 and ?3 ";

	public static final String IS_STOCK_AVAILABLE_ACCOUNT_PRODUCT = " select count(1) from CPS_DW..FCT_STK_ACTIVITY with (nolock) where AcctNbr=?1 "
			+ "  and ProductDimID =?2 and entrydate between ?3 and ?4 ";
	
	public static final String IS_FCT_TRADE_ACCOUNT = " select COUNT(1) from CPS_DW..FCT_TRADE_ACTIVITY with (nolock) where AcctNbr=?1 "
			+ " and entrydate between ?2 and ?3 and TradeTypeCode in ('B','S','C','T')";
	
	public static final String IS_FCT_TRADE_ACCOUNT_PRODUCT = "select COUNT(1) from CPS_DW..FCT_TRADE_ACTIVITY with (nolock) where AcctNbr=?1 "
			+ " and ProductDimID =?2 "
			+ " and entrydate between ?3 and ?4 "
			+ " and TradeTypeCode in ('B','S','C','T') ";
	public static final String GET_FINANCIAL_RATES_CONFIG_EOD=" declare @input datetime = ?1\r\n" + 
			"                                                declare @int_date bigint \r\n" + 
			"                                                SET @int_date =  convert(bigint, format(@input,'yyyyMMdd'))\r\n" + 
			"                                                select AcctNbr,GradeId,EffectiveStartDt from CPS_RDS..FinancingRates where cast(lastModDate as date) = @input and EffectiveStartDt < @int_date \r\n" + 
			"												and EffectiveEndDt >=@int_date\r\n" + 
			"												and status = 'Approved' and ActiveFlag = 'Y'\r\n" + 
			"												group by AcctNbr,GradeId,EffectiveStartDt\r\n" + 
			"												order by AcctNbr,EffectiveStartDt";
	/*public static final String GET_BILLING_RATES_CONFIG_EOD = "declare @input datetime = ?1 \r\n"
	        + " select AcctNbr,StartDate from CPS_RDS..BillingRates where cast(lastModDate as date) = @input and StartDate < @input   \r\n"
			+ "															and EndDate >=@input  \r\n"
			+ "															and status = 'Approved' and ActiveFlag = 'Y'  \r\n"
			+ "															group by StartDate,AcctNbr  \r\n"
			+ "															order by StartDate,AcctNbr"; */
	public static final String GET_BILLING_RATES_CONFIG_EOD = "declare @input datetime = ?1 \r\n"
			+ "                                                declare @int_date bigint \r\n" 
			+ "                                                declare @startofMonth datetime \r\n"
			+ "                                                select @startofMonth = @input-DAY(@input)+1 \r\n"
			+ " select distinct AcctNbr,case when StartDate < @input then @startofMonth else StartDate end as StartDate from CPS_RDS..BillingRates \r\n"
			+ " where cast(lastModDate as date) = @input and StartDate < @input \r\n"  
			+ " and EndDate >=@input and status = 'Approved' and ActiveFlag = 'Y' and CreateDate >= @input \r\n"
			+ " group by StartDate,AcctNbr order by StartDate,AcctNbr";

	
	public static final String GET_CSL_EVENTS_BY_TEMPLATE_STATUS = "Select * from CPS_ODS.dbo.DataEvent dataEvent with (nolock) where dataEvent.status = ?1 and dataEvent.templateId in (?2) order by eventid desc ";
	
}
