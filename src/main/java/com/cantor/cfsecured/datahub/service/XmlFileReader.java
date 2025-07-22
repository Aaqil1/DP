package com.cantor.cfsecured.datahub.service;

import com.cantor.cfsecured.datahub.handler.xml.XMLReaderApi;
import com.cantor.cfsecured.datahub.model.DataTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.io.File;

@Component
@Scope("singleton")
@Slf4j
public class XmlFileReader extends IDataReader {

    @Autowired
    private ApplicationContext applicationContext;

    public XMLReaderApi getFileProcessingClass(String bean) {
        return (XMLReaderApi) applicationContext.getBean(bean);
    }

    public void processFile(DataTemplate dataTemplate, File fileName) {
        try {
            XMLReaderApi handler = this.getFileProcessingClass(dataTemplate.getServiceConfig());
            handler.readFile(dataTemplate, fileName);
        } catch (Exception e) {
            log.error("Exception occurred when processing - ", e);
        }

    }

}
