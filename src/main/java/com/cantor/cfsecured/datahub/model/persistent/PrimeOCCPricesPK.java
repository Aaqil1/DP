package com.cantor.cfsecured.datahub.model.persistent;

import lombok.Data;

import javax.persistence.Column;
import javax.persistence.Embeddable;
import java.io.Serializable;
import java.sql.Date;

@Embeddable
@Data
public class PrimeOCCPricesPK implements Serializable {

    private static final long serialVersionUID = 1L;

    @Column(name = "symbol")
    public String symbol;

    @Column(name = "businessDate")
    public Date businessDate;

    public PrimeOCCPricesPK() {
    }

    public PrimeOCCPricesPK(String symbol, Date businessDate) {
        this.symbol = symbol;
        this.businessDate = businessDate;
    }
}