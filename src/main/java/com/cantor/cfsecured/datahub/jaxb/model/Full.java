package com.cantor.cfsecured.datahub.jaxb.model;


import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
public class Full {

    @XmlAttribute(name = "Typ")
    protected String typ;
    @XmlAttribute(name = "Px")
    protected String px;
    @XmlAttribute(name = "Ccy")
    protected String ccy;
    @XmlAttribute(name = "PxDelta")
    protected String pxDelta;
    @XmlAttribute(name = "Dt")
    protected String dt;

    public String getTyp() {
        return typ;
    }

    public void setTyp(String typ) {
        this.typ = typ;
    }

    public String getPx() {
        return px;
    }

    public void setPx(String px) {
        this.px = px;
    }

    public String getCcy() {
        return ccy;
    }

    public void setCcy(String ccy) {
        this.ccy = ccy;
    }

    public String getPxDelta() {
        return pxDelta;
    }

    public void setPxDelta(String pxDelta) {
        this.pxDelta = pxDelta;
    }

    public String getDt() {
        return dt;
    }

    public void setDt(String dt) {
        this.dt = dt;
    }
}
