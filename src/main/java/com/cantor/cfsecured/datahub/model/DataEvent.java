package com.cantor.cfsecured.datahub.model;

import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity(name="Dataevent")
@Table(name="Dataevent")
@Getter @Setter @ToString
public class DataEvent {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column(name="eventid")
	private Integer eventId;
	
	@Column(name="templateid")
	private Integer templateId;
	
	@Column(name="filename")
	private String fileName;
	
	@Column(name="businessdate")
	private java.sql.Date businessDate;
	
	@Column(name="tmtotal")
	private long timeTotal;
	
	@Column(name="status")
	private String status;
	
	@Column(name="statusdescription")
	private String statusDescription;
	
	@Column(name="creationtime")
	private Date creationTime;
	
	@Column(name="lastmodifiedtime")
	private Date lastModifiedTime;
	
	@Column(name="lastmodifiedby")
	private String lastModifiedBy;
	
	@Column(name = "eventtype")
	private String eventType;
	
	@Column(name = "params")
	private String params;
}
