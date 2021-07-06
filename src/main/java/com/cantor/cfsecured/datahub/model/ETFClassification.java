package com.cantor.cfsecured.datahub.model;



import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity(name="ETFClassification")
@Table(name="ETFClassification")
@Getter @Setter @ToString
public class ETFClassification {
	
	@Id
	@Column(name = "etfId")
	private String etfId;
	
	@Column(name = "securityName")
	private String securityName;
	
	@Column(name = "abfType")
	private String abfType;
	
	@Column(name = "lastUpdBy")
	private String lastUpdBy;
	
	@Column(name = "lastUpdDate")	
	private Date lastUpdDate = new Date();
	

}
