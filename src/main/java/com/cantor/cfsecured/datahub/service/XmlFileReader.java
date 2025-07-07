package com.cantor.cfsecured.datahub.service;

import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.cantor.cfsecured.datahub.model.DataTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.io.File;

@Component
@Scope("prototype")
@Slf4j
public class XmlFileReader extends IDataReader {

    private OCCPriceProcessingServiceImpl occPriceProcessingService;
    private FixXmlProcessingService fixXmlProcessingService;

    @Autowired
    public XmlFileReader(FixXmlProcessingService fixXmlProcessingService, OCCPriceProcessingServiceImpl occPriceProcessingService) {
        this.fixXmlProcessingService = fixXmlProcessingService;
        this.occPriceProcessingService = occPriceProcessingService;
    }

    public void processFile(DataTemplate dataTemplate, File fileName) {

        if (DataPublisherConstants.OCC_FILE_PREFIX.equalsIgnoreCase(dataTemplate.getSourceName())) {
            log.info("Prime OCC XML file getting processed is -> {}", fileName);
            occPriceProcessingService.readFile(fileName, dataTemplate);
            log.info("Prime OCC XML file is processed succssfully!");
        } else {
            log.info("No matching source name found to process xml file");
        }
    }

}
