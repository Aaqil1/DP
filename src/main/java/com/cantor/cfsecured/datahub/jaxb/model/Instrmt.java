package com.cantor.cfsecured.datahub.jaxb.model;


import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlAttribute;

@XmlAccessorType(XmlAccessType.FIELD)
public class Instrmt {

    @XmlAttribute(name = "Sym")
    protected String sym;
    @XmlAttribute(name = "MMY")
    protected String mmy;
    @XmlAttribute(name = "MatDt")
    protected String matDt;
    @XmlAttribute(name = "CFI")
    protected String cfi;
    @XmlAttribute(name = "StrkPx")
    protected String strkPx;
    @XmlAttribute(name = "StrkMult")
    protected String strkMult;
    @XmlAttribute(name = "StrkValu")
    protected String strkValu;
    @XmlAttribute(name = "Mult")
    protected String mult;
    @XmlAttribute(name = "StrkCcy")
    protected String strkCcy;


    public String getSym() {
        return sym;
    }

    public void setSym(String sym) {
        this.sym = sym;
    }

    public String getStrkValu() {
        return strkValu;
    }

    public void setStrkValu(String strkValu) {
        this.strkValu = strkValu;
    }

    public String getStrkPx() {
        return strkPx;
    }

    public void setStrkPx(String strkPx) {
        this.strkPx = strkPx;
    }

    public String getStrkMult() {
        return strkMult;
    }

    public void setStrkMult(String strkMult) {
        this.strkMult = strkMult;
    }

    public String getStrkCcy() {
        return strkCcy;
    }

    public void setStrkCcy(String strkCcy) {
        this.strkCcy = strkCcy;
    }

    public String getMult() {
        return mult;
    }

    public void setMult(String mult) {
        this.mult = mult;
    }

    public String getMmy() {
        return mmy;
    }

    public void setMmy(String mmy) {
        this.mmy = mmy;
    }

    public String getMatDt() {
        return matDt;
    }

    public void setMatDt(String matDt) {
        this.matDt = matDt;
    }

    public String getCfi() {
        return cfi;
    }

    public void setCfi(String cfi) {
        this.cfi = cfi;
    }
}
