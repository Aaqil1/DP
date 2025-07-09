package com.cantor.cfsecured.datahub.constants;

public interface DataPublisherConstants {

	String DB_STATUS_READY = "Ready";
	String DB_STATUS_PROCESSING = "Processing";
	String DB_STATUS_COMPLETED = "Completed";
	String DB_STATUS_PUBLISHED = "Published";
	String DB_STATUS_FAILED = "Failed";
	String DB_STATUS_PENDING = "Pending";
	String JSON_TEMPLATE_ID = "templateId";
	String JSON_EVENT_ID = "eventId";
	String JSON_TASK_ID = "taskId";
	String EMPTY_STRING = "";
	String EVENT_TYPE_EOD="EOD";
	String EVENT_TYPE_INTRA="INTRA";
	int RISK_PRICE_TIME_PART_LENGTH = 12;
	String EXCLUDE_HEADER_FILE_C01_ETF = "C01_ETF_components2";
	String JSON_BUSINESS_DATE = "businessDate";
	String JSON_FILE_SEQ = "seqNbr";
	String DB_STATUS_DESCRIPTION = "Valid record found as required fields are Present";
	String CFE = "CFE";
	String CFSECURED = "CFSecured";
	String CFCO = "CF&CO";
	String ENTITY = "entity";
	String ACCOUNT_NUMBER = "accountNumber";
	String PRIME_OCC_PRICE_SOURCE = "PRIME_OCC";
	String FILE_ARCHIVE_FOLDER_NAME = "ArchiveDir";
	String ERROR_FILE_FOLDER_NAME = "ErrorFileDir";
	String DATAEVENTTASK_STATUS_PUBLISHED_DESC = "Valid record found as required fields are Present";
	String DATAEVENTTASK_STATUS_FAILED_DESC = "Invalid record found as required fields are missing";
	String OCC_FILE_PREFIX = "OCC_Export";
	String CACHE_PRODUCTS = "products";


}
