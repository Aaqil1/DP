package com.cantor.cfsecured.datahub.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity(name="Datatemplates")
@Table(name="Datatemplates")
@Getter @Setter @ToString
public class DataTemplate {

	@Id
	//@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column(name="templateid")
	private Integer templateId;
	
	@Column(name="templatename")
	private String templateName;
	
	@Column(name="templatetype")
	private String templateType;
	
	@Column(name="templatesubtype")
	private String templateSubType;
	
	@Column(name="sourcename")
	private String sourceName;
	
	@Column(name="sourcepath")
	private String sourcePath;
	
	@Column(name="sourcetype")
	private String sourceType;
	
	@Column(name="serviceconfig")
	private String serviceConfig;
	
	@Column(name="distributioninfo")
	private String distributionInfo;
	
	@Column(name="datadelimeter")
	private char dataDelimeter;

	@Column(name="frequencyoverride")
	private String frequencyOverride;
	
	@Column(name="distributiontype")
	private String distributionType;
	
	private String properties;
	
	public String getTemplateType() {
		return templateType;
	}
	
	public String getSourceType() {
		return sourceType;
	}
	
	public String getTemplateSubType() {
		return templateSubType;
	}

}
