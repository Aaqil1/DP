package com.cantor.cfsecured.datahub.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name="Templatefields")
@Getter @Setter @ToString
public class TemplateFields {

	@Id
	@GeneratedValue(strategy=GenerationType.IDENTITY)
	private Integer fieldid;
	private Integer templateid;
	private String fieldname;
	private String fieldtype;
	private Integer fieldlength;
	private String allownullvalues;
	private Integer fieldseq;
}
