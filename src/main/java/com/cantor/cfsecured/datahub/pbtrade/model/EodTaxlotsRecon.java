package com.cantor.cfsecured.datahub.pbtrade.model;

import java.io.Serializable;
import java.math.BigInteger;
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

@Entity
@Table(name="FCT_EOD_TAXLOT_RECON")
@Getter @Setter @ToString
public class EodTaxlotsRecon implements Serializable{
	private static final long serialVersionUID = 1L;
	
	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	@Column(name="reconid")
	private Integer ReconId;
	
	@Column(name="t_acctDimId")
	private String t_AcctDimId;
	
	@Column(name="t_productDimId")
	private BigInteger t_ProductDimId;
	
	@Column(name="p_acctDimId")
	private String p_AcctDimId;
	
	@Column(name="p_productDimId")
	private BigInteger p_ProductDimId;
	
	@Column(name="taxlot_qty")
	private Integer Taxlot_Qty;
	
	@Column(name="p3_qty")
	private Integer P3_Qty;
	
	@Column(name="qty_diff")
	private Integer Qty_Diff;
	
	@Column(name="ReconDate")
	private java.sql.Date ReconDate;
	
	@Column(name="createDate")
	private Date CreateDate=new Date();
	
	@Column(name="ReconStatus")
	private String ReconStatus;
	
	@Column(name="t_SourceCusip")
	private String t_SourceCusip;
	
	@Column(name="p_SourceCusip")
	private String p_SourceCusip;
	
}
