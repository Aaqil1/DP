package com.cantor.cfsecured.datahub.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Data;

@Entity
@Table(name = "DataServers")
@Data
public class CSLDataServer {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column
	private Integer serverId;
	@Column
	private String serverName;
	@Column
	private String serverURL;
	@Column
	private String serverCredentials;
	@Column
	private String DriverClassName;
}
