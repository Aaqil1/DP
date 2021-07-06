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

@Entity(name="DataEventTaskDependency")
@Table(name="DataEventTaskDependency")
@Getter @Setter @ToString
public class DataEventTaskDependency {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column(name="dependencyId")
	private Integer dependencyId;
	
	@Column(name="taskid")
	private Integer taskId;
	
	@Column(name="dependenttaskid")
	private Integer dependentTaskId;
	
	@Column(name="createtime")
	private Date createTime;
	
	@Column(name="lastmodified")
	private Date lastModified;
	
	@Column(name="lastmodifiedby")
	private String lastModifiedBy;
}
