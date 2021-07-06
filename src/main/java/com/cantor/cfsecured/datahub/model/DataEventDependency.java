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

@Entity(name="DataEventDependency")
@Table(name="DataEventDependency")
@Getter @Setter @ToString
public class DataEventDependency {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column(name="id")
	private Integer id;
	
	@Column(name="eventid")
	private Integer eventId;
	
	@Column(name="dependenteventid")
	private Integer dependentEventId;
	
	@Column(name="createtime")
	private Date createTime;
	
	@Column(name="lastmodified")
	private Date lastModified;
	
	@Column(name="lastmodifiedby")
	private String lastModifiedBy;
}
