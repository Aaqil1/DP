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

@Entity(name="Dataeventtask")
@Table(name="Dataeventtask")
@Getter @Setter @ToString
public class DataEventTask {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column(name="taskid")
	private Integer taskId;
	
	@Column(name="eventid")
	private Integer eventId;
	
	@Column(name="jsonmsg")
	private String jsonMsg;
	
	@Column(name="status")
	private String status;
	
	@Column(name="statusdescription")
	private String statusDescription;
	
	@Column(name="msgrefid")
	private long msgRefId;
	
	@Column(name="creationtime")
	private Date creationTime;
	
	@Column(name="lastmodifiedtime")
	private Date lastModifiedTime;
	
	@Column(name="lastmodifiedby")
	private String lastModifiedBy;
}
