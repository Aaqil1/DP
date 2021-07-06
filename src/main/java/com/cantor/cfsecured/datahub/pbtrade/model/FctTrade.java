package com.cantor.cfsecured.datahub.pbtrade.model;

import java.io.Serializable;
import java.util.Date;
import java.util.Set;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity(name="FctTrade")
@Table(name="FctTrade")
@Getter @Setter @ToString
public class FctTrade implements Serializable{

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column(name="tradeid")
	private Long tradeId;
	
	@Column(name = "tradedate")
	private Date tradeDate;
	
	@Column(name = "productdimid")
	private Long productDimID;
	
	@Column(name="brokerid")
	private String brokerID;
	
	/*@OneToMany(targetEntity=FctTradeActivity.class, mappedBy="tranRefID", orphanRemoval = false, fetch = FetchType.LAZY)
	private Set<FctTradeActivity> activities;*/
}
