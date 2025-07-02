package com.cantor.cfsecured.datahub.jaxb.model;



import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
public class MktDataFull {

    @XmlElement(name = "Full", required = true)
    protected List<Full> fullList;
    @XmlAttribute(name = "RptID")
    protected String rptID;
    @XmlAttribute(name = "BizDt")
    protected String bizDt;
    @XmlElement(name = "Instrmt", required = true)
    protected Instrmt instrmt;

    public String getBizDt() {
        return bizDt;
    }

    public void setBizDt(String bizDt) {
        this.bizDt = bizDt;
    }

    public List<Full> getFullList() {
        return fullList;
    }

    public void setFullList(List<Full> fullList) {
        this.fullList = fullList;
    }

    public Instrmt getInstrmt() {
        return instrmt;
    }

    public void setInstrmt(Instrmt instrmt) {
        this.instrmt = instrmt;
    }

    public String getRptID() {
        return rptID;
    }

    public void setRptID(String rptID) {
        this.rptID = rptID;
    }
}
