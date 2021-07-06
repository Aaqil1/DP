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

@Entity(name="DataEventTaskDef")
@Table(name="DataEventTaskDef")
@Getter @Setter @ToString
public class DataEventTaskDef {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column(name="id")
	private Integer id;
	
	@Column(name="templateid")
	private Integer templateId;
	
	@Column(name="jobid")
	private String jobId;
	
	@Column(name = "taskType")
	private String taskType;
	
	@Column(name="eventtemplateid")
	private Integer eventTemplateId;
	
	@Column(name="lastupdatedby")
	private String lastUpdatedBy;
	
	@Column(name="lastupdatedTime")
	private Date lastUpdatedTime;
	
	@Column(name="createdTime")
	private Date createdTime;
	
	@Column(name="taskhandler")
	private String taskHandler;
	
	@Column(name="seq")
	private Integer seq;
}
