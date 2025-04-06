package com.cantor.cfsecured.datahub.constants;


public final class Constants {
	
	public static final String TASK_CREATION_DONE = "Task Creation is Successful";
	public static final String TASK_CREATION_ERROR = "Task Creation not complete";
	public static final String TASK_PUBLISHER_ERROR = "Publishing failed";
	
	public static final String JMS_PROTOCOL  = "JMS" ;
	public static final String DB_PROTOCOL = "DB";
	public static final String KAFKA_PROTOCOL = "Kafka_Processing";
	public static final String TEMPLATE_SUBTYPE_TASK = "Task";
	public static final String TEMPLATE_SUBTYPE_EVENT = "Event";
	
	public static final String EVENT_SUCCESSFULL = " Event Processed successfully ";
	public static final String EVENT_FAILED = "Event Processing failed";
	public static final String EVENT_PROCESSING = "Event Processing started!";
	
	public static final String EVENT_PENDING_MSG = "waiting for dependendent events to complete !";
	public static final String EVENT_READY_MSG = "Ready" ;
	

	public static final String GROUP = "Group";
	
	public static final String YTD_REPROCESS = "YTD_JOB_ReProcess";
	public static final String YTD_REPROCESS_NO_HFT_STK = "YTD_JOB_ReProcess_NO_HFT_STK";
	public static final String YTD_JOB_REPROCESS_NO_FCT_HFT = "YTD_JOB_ReProcess_NO_FCT_HFT";
	public static final String YTD_JOB_REPROCESS_NO_FCT_STK = "YTD_JOB_ReProcess_NO_FCT_STK";
	public static final String YTD_JOB_REPROCESS_NO_HFT = "YTD_JOB_ReProcess_NO_HFT";
	public static final String YTD_JOB_REPROCESS_NO_FCT = "YTD_JOB_ReProcess_NO_FCT";
	
	public static final String YTD_REPROCESS_BY_PRIORITY = "YTD_JOB_ReProc_Tran_Prio";
	
	public static final String YTD_REPROCESS_HFT_BY_PRIORITY = "YTD_JOB_ReProc_Hft_Tran_Prio";

	public static final String YTD_REPROCESS_PP = "YTD_JOB_ReProcess_PP";
	public static final String YTD_REPROCESS_BY_PRIORITY_PP = "YTD_JOB_ReProc_Tran_Prio_PP";

	public static final String YTD_REPROCESS_HFT_BY_PRIORITY_PP = "YTD_JOB_ReProc_Hft_Tran_Prio_PP";
	
	public static final String EOD = "EOD";
	
	public static final String FAILED = "Failed";
	public static final String PUBLISHED = "Published";
	public static final String COMPLETED = "Completed";
	public static final String TRIGGERED = "Triggered";

	public static final String ALL = "ALL";
	
	public static final String ACTIVE_FLAG = "Y";
	public static final int GRADE_ID = 16;
	
	public static final String ABF_DEBIT = "ABF_billing_calculator";
	public static final String ABF_CREDIT = "ABF_credit_calculator";
	public static final String ABF_COPY = "ABF_COPY";
	
	public static final char  CLIENT_VISIBLE_Y = 'Y';
	
	public static final String DONE_EXT = ".done";
	
	public static final String SYSTEM = "System";
	public static final double ZERO = 0.0;
	
	public static final String  PATH_VARIABLES = "PathVariable";
	public static final String HTTP_METHOD = "HttpMethod";
	public static final String POST = "POST";
	
	public static final String QUEUE = "Queue";
	public static final String REST = "REST";
	
	public static final String TICKET_FEE_CALCULATOR = "TICKET_FEE_CALCULATOR";
	public static final String TICKET_FEE_EOD = "TICKET_FEE_EOD";
	
	public static final String IS_QUERY_PARAM = "true";
	public static final String REPORT_DATE_PARAM = "businessDate";
	public static final String API_TOKEN_PARAM = "API_TOKEN";
	public static final String SOURCE_SYSTEM_PARAM = "SOURCE_SYSTEM";
	public static final String SOURCE_SYSTEM_PARAM_VALUE_FX_RATES = "CSLPrime";
	public static final String FX_RATES = "FxRates";
	public static final String GZIP_ACCEPT_ENCODING="gzip";

	public static final String INITIAL_FILE = "00";

	public static String SWAP_ALLOCATION = "SwapAllocation";

	public static final String FX_UPDATE_DT = "updateDt";
	public static final String FX_RATE = "fxRate";
	public static final String FX_ISACTIVE = "isActive";
	public static final String FX_VENDOR_TICKER = "vendorTicker";
	public static final String FX_BASE_CCY = "baseCcy";
	public static final String FX_QUOTE_CCY = "quoteCcy";
	public static final String FX_VENDOR = "vendor";
	public static final String FX_PERIOD_TYPE = "periodType";
	public static final String FX_TRADE_ZONE_TYPE = "tradeZoneType";
	public static final String RATE = "rate";
	public static final String FX_RATE_DATE = "rateDate";
	public static final String FX_IS_INVERSE_QUOTED = "isInverseQuoted";
	public static final String SHORT_SALE_PROCEED = "Short_Sale_calculator";
	public static final String CFE = "CFE";
	public static final int SHORT_SALE_PROCEED_GRADE_ID = 19;
	public static final String ENTITY_CFE = "\"entity\":\"CFE\"";
}
