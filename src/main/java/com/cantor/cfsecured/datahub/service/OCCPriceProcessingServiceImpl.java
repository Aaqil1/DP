package com.cantor.cfsecured.datahub.service;


import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.cantor.cfsecured.datahub.jaxb.model.Full;
import com.cantor.cfsecured.datahub.jaxb.model.Instrmt;
import com.cantor.cfsecured.datahub.jaxb.model.MktDataFull;
import com.cantor.cfsecured.datahub.jaxb.model.OCCPrice;
import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.model.DataEventTask;
import com.cantor.cfsecured.datahub.model.DataTemplate;
import com.cantor.cfsecured.datahub.utils.DateUtils;
import com.cantor.cfsecured.datahub.utils.FileUtils;
import com.cantor.cfsecured.datahub.utils.parser.StaxJAXBXmlParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.Unmarshaller;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Component
@Scope("prototype")
@Slf4j
public class OCCPriceProcessingServiceImpl {

    @Autowired
    private DataEventService dataEventService;
    @Autowired
    private LoggingService loggingService;
    @Autowired
    private DataEventTaskService dataEventTaskService;
    @Autowired
    StaxJAXBXmlParser staxJAXBXmlParser;
    @Autowired
    OCCPricePreprocessor occPricePreprocessor;

    private static final String FILE_ARCHIVE_FOLDER_NAME = "ArchiveDir";
    private static final String ERROR_FILE_FOLDER_NAME = "ErrorFileDir";

    public void readFile(File fileName, DataTemplate dataTemplate) {
        DataEvent dataEvent = null;
        boolean fileReadingSuccessful = false;
        boolean errorReadingFile = false;
        long startTime = System.currentTimeMillis();
        long endTime = 0;
        String businessDateString = null;

        try {
            dataEvent = dataEventService.createDataEvent(fileName, dataTemplate);
            //businessDateString = FileUtils.getBusinessDateFromFileName(fileName.getName(), dataTemplate.getSourceName())[0];
            //System.out.println("businessDateString: - " + businessDateString);

            if (isValidFileExt(dataTemplate, fileName)) {
                InputStream inputStream = new FileInputStream(fileName);
                XMLStreamReader xmlStreamReader = staxJAXBXmlParser.getXMLStreamReader(inputStream);
                try {
                    readXml(xmlStreamReader, dataEvent, dataTemplate);
                    dataEvent.setStatusDescription(
                            "File reading is COMPLETED for fileName " + fileName.getName() + " and TemplatedId "
                                    + dataTemplate.getTemplateId());
                    //  + " with Number of records = " + (counter - 1));
                    setDataStatus(dataEvent, DataPublisherConstants.DB_STATUS_COMPLETED, "File reading is COMPLETED for " + fileName.getName() + " and TemplatedId "
                            + dataTemplate.getTemplateId(), startTime, dataTemplate.getFrequencyOverride());
                    dataEventService.save(dataEvent);
                    fileReadingSuccessful = true;
                } catch (Exception e) {
                    log.error("Exception occurred when reading xml : ", e.getMessage());
                } finally {
                    xmlStreamReader.close();
                    inputStream.close();
                }

            } else {
                log.info("Either invalid file format or file extention, Please check file.");
                setDataStatus(dataEvent, DataPublisherConstants.DB_STATUS_FAILED, "File reading is Failed for fileName " + fileName.getName()
                        + " and TemplatedId " + dataTemplate.getTemplateId(), startTime, dataTemplate.getFrequencyOverride());
                //dataEventService.save(dataEvent);
                errorReadingFile = true;
            }

            if (fileReadingSuccessful) {
                // move the file to Archive directory, After successful reading.
                Path path = FileUtils.getDestinationDirPath(dataTemplate.getSourcePath(), FILE_ARCHIVE_FOLDER_NAME);
                FileUtils.moveFile(fileName, path);
                FileUtils.deleteFile(fileName);
            }
            if (errorReadingFile) {
                // move valid extension file to error directory, if the file reading is failed.
                Path path = FileUtils.getDestinationDirPath(dataTemplate.getSourcePath(), ERROR_FILE_FOLDER_NAME);
                FileUtils.moveFile(fileName, path);
                FileUtils.deleteFile(fileName);
            }

        } catch (FileNotFoundException e) {
            log.error("File not found at given location", e.getMessage());
        } catch (Exception e) {
            setDataStatus(dataEvent, DataPublisherConstants.DB_STATUS_FAILED, e.getMessage(), startTime, dataTemplate.getFrequencyOverride());
            log.error("Exception occurred when processing xml: ", e.getMessage());
            dataEventService.save(dataEvent);
        }


    }


    void setDataStatus(DataEvent dataEvent, String status, String statusDescription, long startTime, String frequencyOverride) {

        dataEvent.setEventType(frequencyOverride);
        dataEvent.setStatus(status);
        dataEvent.setStatusDescription((statusDescription != null && statusDescription.length() > 150)
                ? statusDescription.substring(0, 150) : statusDescription);
        long endTime = System.currentTimeMillis();
        dataEvent.setLastModifiedTime(new Date(System.currentTimeMillis()));
        dataEvent.setTimeTotal(endTime - startTime);
    }

    boolean isValidFileExt(DataTemplate dataTemplate, File file) {
        int index = file.getName().lastIndexOf('.');
        return dataTemplate.getSourceType()
                .equalsIgnoreCase(file.getName().substring(index + 1));
    }

    private DataEvent saveDataEvent(DataEvent dataEvent, String businessDate, String freqOverride){
            dataEvent.setBusinessDate(java.sql.Date.valueOf(businessDate));
            dataEvent.setEventType(freqOverride);
            dataEvent = dataEventService.save(dataEvent);
            return dataEvent;
    }

    private void readXml(XMLStreamReader xmlStreamReader, DataEvent persistedObj, DataTemplate dataTemplate) {
        String status = null;
        String statusDescription = null;
        String jsonMsg = null;
        List<DataEventTask> dataEventTaskList = new ArrayList<>();
        try {
            JAXBContext jaxbContext = JAXBContext.newInstance(MktDataFull.class);
            Unmarshaller um = jaxbContext.createUnmarshaller();
            while (xmlStreamReader.hasNext()) {
                int event = xmlStreamReader.next();
                if (event == XMLStreamConstants.START_ELEMENT && "MktDataFull".equalsIgnoreCase(xmlStreamReader.getLocalName())) {
                    MktDataFull mktDataFullElement = um.unmarshal(xmlStreamReader, MktDataFull.class).getValue();

                    if (isValidMktDataFull(mktDataFullElement)) {
                        //set BusinessDate
                        if(persistedObj.getEventId() == null){
                            persistedObj = saveDataEvent(persistedObj, mktDataFullElement.getBizDt(), dataTemplate.getFrequencyOverride());
                        }
                        OCCPrice occPrice = buildOCCPrice(mktDataFullElement);
                        String prodLookUpSymbol = createProductLookupSymbolString(occPrice, mktDataFullElement.getInstrmt().getStrkPx());
                        Long productId = occPricePreprocessor.getProductIdByKey(prodLookUpSymbol);
                        if (productId != null) {
                            occPrice.setProductId(productId);
                            jsonMsg = buildJsonObject(occPrice);
                            DataEventTask dataEventTask = dataEventTaskService.
                                  createDataEventTask(persistedObj.getEventId(), jsonMsg, DataPublisherConstants.DB_STATUS_PUBLISHED,
                                       "Valid record found as required fields are Present");
                            dataEventTaskList.add(dataEventTask);
                        }
                    } else {
                        log.debug("Not valid MktDataFull. Skipping it!");
                    }
                }
            }
            dataEventTaskService.saveTasks(dataEventTaskList);
        } catch (Exception e) {
            e.printStackTrace();
            log.error("Exception occurred when parsing file: ", e.getMessage());
        }
    }

    private boolean isValidMktDataFull(MktDataFull mktDataFull) {
        return (mktDataFull != null && (mktDataFull.getFullList() != null && !mktDataFull.getFullList().isEmpty())
                && mktDataFull.getInstrmt() != null);
    }


    private OCCPrice buildOCCPrice(MktDataFull mktDataFull) {
        OCCPrice occPrice = new OCCPrice();
        List<Full> fullList;
        try {
            Instrmt instrmt = mktDataFull.getInstrmt();
            fullList = mktDataFull.getFullList();
            if ((fullList != null && !fullList.isEmpty())) {
                Full full = fullList.get(0);
                occPrice.setCurrency(StringUtils.isNotBlank(full.getCcy()) ? full.getCcy() : "");
                occPrice.setPriceDate(StringUtils.isNotBlank(full.getDt()) ? full.getDt() : "");
                occPrice.setPriceLast(StringUtils.isNotBlank(full.getPx()) ? full.getPx() : "");
            }
            occPrice.setBusinessDate(mktDataFull.getBizDt());
            occPrice.setMaturityDate(DateUtils.convertDatePattern(instrmt.getMatDt(), "yyyy-MM-dd", "yyMMdd"));
            occPrice.setCfi(instrmt.getCfi());
            occPrice.setSym(instrmt.getSym());
            occPrice.setSource("PRIME_OCC");
        } catch (Exception e) {
            log.error("Exception occurred when OCCPrice object: ", e.getMessage());
        }
        return occPrice;
    }

    private String buildJsonObject(OCCPrice occPrice) {
        ObjectMapper mapper = new ObjectMapper();
        String message = null;
        try {
            message = mapper.writeValueAsString(occPrice);
        } catch (JsonProcessingException e) {
            log.error("Exception occurred when building Json object: ", e.getMessage());
        }
        return message;
    }

    private String createProductLookupSymbolString(OCCPrice occPrice, String strikePrice) {
        StringBuilder prodSymbol = new StringBuilder();
        ;
        try {
            String formattedStrikePrice = buildStrikePrice(strikePrice);
            prodSymbol.append(occPrice.getSym()).append("  ").append(occPrice.getMaturityDate())
                    .append(getCFIChar(occPrice.getCfi()).get()).append(formattedStrikePrice);
        } catch (Exception e) {
            log.error("Exception occurred when building Product Look Up key: ", e.getMessage());
        }
        return prodSymbol.toString();
    }


    private static String buildStrikePrice(String strikePrice) {
        String formattedStrikePrice = null;
        try {
            String[] parts = strikePrice.split("\\.");
            String beforeDecimalStr = parts[0];
            String afterDecimalStr = parts.length > 1 ? parts[1] : "";
            beforeDecimalStr = String.format("%05d", Integer.valueOf(beforeDecimalStr));
            afterDecimalStr = (afterDecimalStr.length() < 3) ? String.format("%-3s", afterDecimalStr).replace(" ", "0")
                    : afterDecimalStr.substring(0, 3);
            formattedStrikePrice = beforeDecimalStr.concat(afterDecimalStr);
        } catch (IllegalArgumentException illegalArgumentException) {
            log.error("Exception occurred when building strike price: ", illegalArgumentException.getMessage());
        }
        return formattedStrikePrice;
    }

    private static Optional<Character> getCFIChar(String cfi) {
        Optional<Character> optional = Optional.empty();
        try {
            if (cfi == null || cfi.length() <= 2) {
                throw new IllegalArgumentException();
            }
            optional = Optional.of(cfi.charAt(1));
        } catch (IllegalArgumentException illegalArgumentException) {
            log.error("Exception occurred when reading CFI string: ", illegalArgumentException.getMessage());
        }
        return optional;
    }

}
