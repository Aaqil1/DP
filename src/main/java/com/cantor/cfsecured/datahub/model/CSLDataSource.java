package com.cantor.cfsecured.datahub.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import lombok.Data;

@Entity
@Table(name = "DataSources")
@Data
public class CSLDataSource {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column
	private Integer sourceId;
	@Column
	private String sourceType;
	@Column
	private String sourceName;
	@ManyToOne
	@JoinColumn(name = "sourceServerId")
	private CSLDataServer sourceServer;
	@Column
	private String initCommand;
	@Column
	private String runCommand;
}
