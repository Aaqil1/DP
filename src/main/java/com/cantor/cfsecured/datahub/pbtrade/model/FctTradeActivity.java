package com.cantor.cfsecured.datahub.pbtrade.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.Table;

import org.hibernate.annotations.Fetch;
import org.hibernate.annotations.FetchMode;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity(name="FctTradeActivity")
@Table(name="FctTradeActivity")
@Getter @Setter @ToString
public class FctTradeActivity implements Serializable {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column(name="activityid")
	private Long activityID;
	
	@Column(name="tranrefid")
	private Long tranRefID;
	
	@Column(name="internalid")
	private String internalID;
	
	@Column(name = "tradedate")
	private Date tradeDate;
	
	@Column(name="acctnbr")
	private String acctNbr;
	
	@Column(name = "quantity")
	private BigDecimal quantity;
	
	@Column(name = "price")
	private BigDecimal price;
	
	@Column(name = "netamount")
	private BigDecimal netAmount;
	
	@Column(name = "tradetypecode")
	private String tradeTypeCode;
	
	@Column(name = "entrydate")
	private Date entryDate;
	
	@Column(name = "clientvisible")
	private String clientVisible;
	
	/*@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name="tradeId", insertable = false, updatable = false)
	@Fetch(FetchMode.JOIN)
	private FctTrade fctTrade;*/
}
