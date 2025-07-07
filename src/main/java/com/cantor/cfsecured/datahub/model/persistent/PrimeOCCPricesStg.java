package com.cantor.cfsecured.datahub.model.persistent;

import lombok.Data;

import javax.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Date;

@Data
@Entity
@Table(name = "PrimeOCCPricesStg")
public class PrimeOCCPricesStg implements Serializable {

    private static final long serialVersionUID = 1L;

    @EmbeddedId
    PrimeOCCPricesPK primeOCCPricesPK;

    @Column(name = "source")
    public String source;

    @Column(name = "ccy")
    public String currency;

    @Column(name = "cfi")
    public String cfi;

    @Column(name = "sym")
    public String sym;

    @Column(name = "priceDate")
    public Date priceDate;

    @Column(name = "maturityDate")
    public Date maturityDate;

    @Column(name = "lastUpdatedDt")
    public java.util.Date  lastUpdatedDt;

    @Column(name = "priceLast")
    private BigDecimal priceLast;

}
