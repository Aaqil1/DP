package com.cantor.cfsecured.datahub.model;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity(name="csltradetypexref")
@Table(name="csltradetypexref")
@Getter @Setter @ToString
public class CSLTradeTypeXref implements Serializable {

	@Id
	@Column(name="transactiontype")
	private String transactionType;
	
	@Id
	@Column(name="category")
	private String category;
	
	@Column(name="transactiondescription")
	private String TransactionDescription;
	
}
