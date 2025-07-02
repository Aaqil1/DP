package com.cantor.cfsecured.datahub.service;

import com.cantor.cfsecured.datahub.AsyncExecutionConfig;
import com.cantor.cfsecured.datahub.model.DataTemplate;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

@Component
@Scope("prototype")
@Slf4j
public class XmlFileReader extends IDataReader {

    private static final String FILENAME1 = "C:\\codebase\\xml\\OCC_Export_2025-04-25.xml";
    @Autowired
    private AsyncExecutionConfig asyncExecutionConfig;
    @Autowired
    OCCPriceProcessingServiceImpl occPriceProcessingService;
    @Autowired
    private DataTemplateService dataTemplateService;
    @Autowired
    private FixXmlProcessingService fixXmlProcessingService;


    public void processFile(DataTemplate dataTemplate, File fileName) {

        if (dataTemplate.getSourceName().equals("OCC_Export")) {
            log.info("OCC XML file getting processed is -> {}", fileName);
            occPriceProcessingService.readFile(fileName, dataTemplate);
            log.info("OCC XML file getting processed is -> {}", fileName);

        } else {
            log.info("No matching source name found to process xml file");
        }

        if (asyncExecutionConfig.getAsyncExecutor() instanceof ThreadPoolTaskExecutor) {
            ThreadPoolTaskExecutor executor = (ThreadPoolTaskExecutor) asyncExecutionConfig.getAsyncExecutor();
            log.info(" FR Executor active count -----> {} ", executor.getActiveCount() + ":" + executor.getPoolSize());
        }


    }

}
