package com.cantor.cfsecured.datahub.jaxb.model;


import javax.xml.bind.annotation.*;

@XmlRootElement(name = "FIXML")
@XmlAccessorType(XmlAccessType.FIELD)
public class FIXML {

    @XmlElement(name = "Batch", required = true)
    protected Batch batch;
    @XmlAttribute(name = "r")
    protected String r;
    @XmlAttribute(name = "s")
    protected String s;
    @XmlAttribute(name = "v")
    protected String v;
    @XmlAttribute(name = "xr")
    protected String xr;
    @XmlAttribute(name = "xv")
    protected String xv;


    /**
     * Gets the value of the r property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getR() {
        return r;
    }

    /**
     * Sets the value of the r property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setR(String value) {
        this.r = value;
    }

    /**
     * Gets the value of the s property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getS() {
        return s;
    }

    /**
     * Sets the value of the s property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setS(String value) {
        this.s = value;
    }

    /**
     * Gets the value of the v property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getV() {
        return v;
    }

    /**
     * Sets the value of the v property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setV(String value) {
        this.v = value;
    }

    /**
     * Gets the value of the xr property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getXr() {
        return xr;
    }

    /**
     * Sets the value of the xr property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setXr(String value) {
        this.xr = value;
    }

    /**
     * Gets the value of the xv property.
     *
     * @return
     *     possible object is
     *     {@link String }
     *
     */
    public String getXv() {
        return xv;
    }

    /**
     * Sets the value of the xv property.
     *
     * @param value
     *     allowed object is
     *     {@link String }
     *
     */
    public void setXv(String value) {
        this.xv = value;
    }


    public Batch getBatch() {
        return batch;
    }

    public void setBatch(Batch batch) {
        this.batch = batch;
    }


}
