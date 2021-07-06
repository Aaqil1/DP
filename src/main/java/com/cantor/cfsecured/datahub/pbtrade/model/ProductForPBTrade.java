package com.cantor.cfsecured.datahub.pbtrade.model;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity(name="Product")
@Table(name="Product")
@Getter @Setter @ToString
public class ProductForPBTrade implements Serializable {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column(name="productid")
	private Long productID;
	
	@Column(name = "assetclasstype")
	private String assetClassType;
	
}
