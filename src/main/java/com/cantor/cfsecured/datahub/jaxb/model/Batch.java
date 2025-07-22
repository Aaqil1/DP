package com.cantor.cfsecured.datahub.jaxb.model;



import javax.xml.bind.annotation.*;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
public class Batch {

    @XmlAttribute(name = "id")
    protected String id;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @XmlElement(name = "MktDataFull", required = true)
    protected List<MktDataFull> mktDataFull;

    public List<MktDataFull> getMktDataFull() {
        return mktDataFull;
    }

    public void setMktDataFull(List<MktDataFull> mktDataFull) {
        this.mktDataFull = mktDataFull;
    }

}


