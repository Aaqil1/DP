package com.cantor.cfsecured.datahub.handler.xml;

import com.cantor.cfsecured.datahub.constants.DataPublisherConstants;
import com.cantor.cfsecured.datahub.dao.PrimeOCCPriceRepository;
import com.cantor.cfsecured.datahub.dao.TemplateFieldsRepository;
import com.cantor.cfsecured.datahub.jaxb.model.Full;
import com.cantor.cfsecured.datahub.jaxb.model.Instrmt;
import com.cantor.cfsecured.datahub.jaxb.model.MktDataFull;
import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.model.DataEventTask;
import com.cantor.cfsecured.datahub.model.DataTemplate;
import com.cantor.cfsecured.datahub.model.TemplateFields;
import com.cantor.cfsecured.datahub.model.persistent.PrimeOCCPricesPK;
import com.cantor.cfsecured.datahub.model.persistent.PrimeOCCPricesStg;
import com.cantor.cfsecured.datahub.service.DataEventService;
import com.cantor.cfsecured.datahub.service.DataEventTaskService;
import com.cantor.cfsecured.datahub.service.LoggingService;
import com.cantor.cfsecured.datahub.service.OCCPricePreprocessor;
import com.cantor.cfsecured.datahub.utils.DateUtils;
import com.cantor.cfsecured.datahub.utils.FileUtils;
import com.cantor.cfsecured.datahub.utils.parser.StaxJAXBXmlParser;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import javax.xml.bind.JAXBContext;
import javax.xml.bind.Unmarshaller;
import javax.xml.stream.XMLStreamConstants;
import javax.xml.stream.XMLStreamReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Component
@Qualifier("primeOCCPricesFileHandler")
@Slf4j
public class PrimeOCCPricesFileHandler implements XMLReaderApi{

    private DataEventService dataEventService;
    private LoggingService loggingService;
    private DataEventTaskService dataEventTaskService;
    private StaxJAXBXmlParser staxJAXBXmlParser;
    private OCCPricePreprocessor occPricePreprocessor;
    private PrimeOCCPriceRepository primeOCCPriceRepository;
    private TemplateFieldsRepository templateFieldsRepository;


    @Autowired
    public PrimeOCCPricesFileHandler(DataEventService dataEventService,
                              LoggingService loggingService,
                              DataEventTaskService dataEventTaskService,
                              StaxJAXBXmlParser staxJAXBXmlParser,
                              OCCPricePreprocessor occPricePreprocessor,
                              PrimeOCCPriceRepository primeOCCPriceRepository,
                              TemplateFieldsRepository templateFieldsRepository) {
        this.dataEventService = dataEventService;
        this.loggingService = loggingService;
        this.dataEventTaskService = dataEventTaskService;
        this.staxJAXBXmlParser = staxJAXBXmlParser;
        this.occPricePreprocessor = occPricePreprocessor;
        this.primeOCCPriceRepository = primeOCCPriceRepository;
        this.templateFieldsRepository = templateFieldsRepository;
    }

    public void readFile(DataTemplate dataTemplate, File fileName) {
        DataEvent dataEvent = null;
        boolean fileReadingSuccessful = false;
        boolean errorReadingFile = false;
        long startTime = System.currentTimeMillis();
        try {
            log.info("Prime OCC XML file getting processed is -> {}", fileName);
            dataEvent = dataEventService.createDataEvent(fileName, dataTemplate);

            List<TemplateFields> templateFields = templateFieldsRepository
                    .findByTemplateid(dataTemplate.getTemplateId());

            if (isValidFileExt(dataTemplate, fileName)) {
                InputStream inputStream = new FileInputStream(fileName);
                XMLStreamReader xmlStreamReader = staxJAXBXmlParser.getXMLStreamReader(inputStream);
                try {
                    Integer counter = readXml(xmlStreamReader, dataEvent, dataTemplate, templateFields, fileName.getName());
                    dataEvent.setStatusDescription(
                            "Prime OCC price xml file reading is COMPLETED for fileName " + fileName.getName() + " and TemplatedId "
                                    + dataTemplate.getTemplateId() + " with Number of records = " + (counter - 1));
                    setDataStatus(dataEvent, DataPublisherConstants.DB_STATUS_COMPLETED, "File reading is COMPLETED for " + fileName.getName() + " and TemplatedId "
                            + dataTemplate.getTemplateId(), startTime, dataTemplate.getFrequencyOverride());
                    dataEventService.save(dataEvent);
                    fileReadingSuccessful = true;
                } catch (Exception e) {
                    log.error("Exception occurred when reading xml {}: ", e);
                    throw new Exception(e);
                } finally {
                    xmlStreamReader.close();
                    inputStream.close();
                }
            } else {
                log.info("Either invalid file format or file extention, Please check file.");
                setDataStatus(dataEvent, DataPublisherConstants.DB_STATUS_FAILED, "File reading is Failed for fileName " + fileName.getName()
                        + " and TemplatedId " + dataTemplate.getTemplateId(), startTime, dataTemplate.getFrequencyOverride());
                dataEventService.save(dataEvent);
                errorReadingFile = true;
            }

            if (fileReadingSuccessful) {
                // move the file to Archive directory, After successful reading.
                Path path = FileUtils.getDestinationDirPath(dataTemplate.getSourcePath(),
                        DataPublisherConstants.FILE_ARCHIVE_FOLDER_NAME);
                FileUtils.moveFile(fileName, path);
                FileUtils.deleteFile(fileName);
            }
            if (errorReadingFile) {
                // move valid extension file to error directory, if the file reading is failed.
                Path path = FileUtils.getDestinationDirPath(dataTemplate.getSourcePath(),
                        DataPublisherConstants.ERROR_FILE_FOLDER_NAME);
                FileUtils.moveFile(fileName, path);
                FileUtils.deleteFile(fileName);
            }
            log.info("Prime OCC XML file is processed succssfully!");

        } catch (FileNotFoundException e) {
            log.error("File not found at given location - ", e);
        } catch (Exception e) {
            setDataStatus(dataEvent, DataPublisherConstants.DB_STATUS_FAILED, e.getMessage(), startTime, dataTemplate.getFrequencyOverride());
            dataEventService.save(dataEvent);
            log.error("Exception occurred when processing - ", e);
        }
    }


    void setDataStatus(DataEvent dataEvent, String status, String statusDescription, long startTime, String frequencyOverride) {
        long endTime = System.currentTimeMillis();
        dataEvent.setEventType(frequencyOverride);
        dataEvent.setStatus(status);
        dataEvent.setStatusDescription((statusDescription != null && statusDescription.length() > 150)
                ? statusDescription.substring(0, 150) : statusDescription);
        dataEvent.setLastModifiedTime(new Date(System.currentTimeMillis()));
        dataEvent.setTimeTotal(endTime - startTime);
    }

    boolean isValidFileExt(DataTemplate dataTemplate, File file) {
        int index = file.getName().lastIndexOf('.');
        return dataTemplate.getSourceType()
                .equalsIgnoreCase(file.getName().substring(index + 1));
    }

    private DataEvent saveDataEvent(DataEvent dataEvent, String businessDate, String freqOverride) {
        dataEvent.setBusinessDate(java.sql.Date.valueOf(businessDate));
        dataEvent.setEventType(freqOverride);
        dataEvent = dataEventService.save(dataEvent);
        return dataEvent;
    }

    private Integer readXml(XMLStreamReader xmlStreamReader, DataEvent persistedObj, DataTemplate dataTemplate,
                            List<TemplateFields> templateFields, String fileName) throws Exception {
        String status ;
        String statusDescription;
        String jsonMsg ;
        List<DataEventTask> dataEventTaskList = new ArrayList<>();
        List<PrimeOCCPricesStg> primeOCCPricesStgArrayList = new ArrayList<>();
        Integer counter = 0;
        try {
            JAXBContext jaxbContext = JAXBContext.newInstance(MktDataFull.class);
            Unmarshaller um = jaxbContext.createUnmarshaller();
            while (xmlStreamReader.hasNext()) {
                int event = xmlStreamReader.next();
                if (event == XMLStreamConstants.START_ELEMENT && "MktDataFull".equalsIgnoreCase(xmlStreamReader.getLocalName())) {
                    MktDataFull mktDataFullElement = um.unmarshal(xmlStreamReader, MktDataFull.class).getValue();

                    if (isValidMktDataFull(mktDataFullElement)) {
                        if (persistedObj.getEventId() == null) {
                            persistedObj = saveDataEvent(persistedObj, mktDataFullElement.getBizDt(), dataTemplate.getFrequencyOverride());
                        }

                        String productLookUpKey = createProductLookupSymbolString(mktDataFullElement, mktDataFullElement.getInstrmt().getStrkPx());

                        Long productId = occPricePreprocessor.getProductIdByKey(productLookUpKey);

                        if (productId != null) {
                            PrimeOCCPricesStg primeOCCPricesStg = buildPrimeOCCPrice(mktDataFullElement, productLookUpKey);

                            if (isValidPrimeOCCPricesStg(primeOCCPricesStg)) {
                                counter ++;
                                status = DataPublisherConstants.DB_STATUS_PUBLISHED;
                                statusDescription = DataPublisherConstants.DATAEVENTTASK_STATUS_PUBLISHED_DESC;
                            } else {
                                status = DataPublisherConstants.DB_STATUS_FAILED;
                                statusDescription = DataPublisherConstants.DATAEVENTTASK_STATUS_FAILED_DESC;
                            }
                            jsonMsg = buildJsonObject(primeOCCPricesStg, templateFields, persistedObj, productId);

                            DataEventTask dataEventTask = dataEventTaskService.
                                    createDataEventTask(persistedObj.getEventId(), jsonMsg, status,
                                            statusDescription);
                            dataEventTaskList.add(dataEventTask);
                            primeOCCPricesStgArrayList.add(primeOCCPricesStg);
                        }

                    } else {
                        log.debug("Not valid MktDataFull. Skipping it!");
                    }
                }
            }
            log.info(" {} Number of valid records are read in the {} file , ",(counter-1), fileName);
            primeOCCPriceRepository.saveAll(primeOCCPricesStgArrayList);
            dataEventTaskService.saveTasks(dataEventTaskList);
        } catch (Exception e) {
            log.error("Exception occurred when parsing file: {} ", e.getMessage());
            throw new Exception(e);
        }
        return counter;
    }

    private boolean isValidMktDataFull(MktDataFull mktDataFull) {
        return (mktDataFull != null && (mktDataFull.getFullList() != null && !mktDataFull.getFullList().isEmpty())
                && mktDataFull.getInstrmt() != null);
    }

    private boolean isValidPrimeOCCPricesStg(PrimeOCCPricesStg primeOCCPricesStg) {
        return (primeOCCPricesStg.getPrimeOCCPricesPK().getBusinessDate() != null
                && primeOCCPricesStg.getPriceDate() != null
                && primeOCCPricesStg.getPriceLast() != null && primeOCCPricesStg.getCurrency() != null);
    }


    private PrimeOCCPricesStg buildPrimeOCCPrice(MktDataFull mktDataFull, String productLookUpKey) throws Exception {
        PrimeOCCPricesStg primeOCCPricesStg = new PrimeOCCPricesStg();
        PrimeOCCPricesPK primeOCCPricesPK = new PrimeOCCPricesPK();
        List<Full> fullList;
        try {
            Instrmt instrmt = mktDataFull.getInstrmt();
            fullList = mktDataFull.getFullList();
            if ((fullList != null && !fullList.isEmpty())) {
                Full full = fullList.get(0);
                primeOCCPricesStg.setCurrency(full.getCcy());
                primeOCCPricesStg.setPriceLast(new BigDecimal(full.getPx()));
                primeOCCPricesStg.setPriceDate(java.sql.Date.valueOf(full.getDt()));
            }
            primeOCCPricesStg.setMaturityDate(java.sql.Date.valueOf(instrmt.getMatDt()));
            primeOCCPricesStg.setCfi(instrmt.getCfi());
            primeOCCPricesStg.setSym(instrmt.getSym());
            primeOCCPricesStg.setSource(DataPublisherConstants.PRIME_OCC_PRICE_SOURCE);
            primeOCCPricesStg.setLastUpdatedDt(DateUtils.getSqlDate(new Date(System.currentTimeMillis())));
            primeOCCPricesPK.setSymbol(productLookUpKey);
            primeOCCPricesPK.setBusinessDate(java.sql.Date.valueOf(mktDataFull.getBizDt()));
            primeOCCPricesStg.setPrimeOCCPricesPK(primeOCCPricesPK);
        } catch (Exception e) {
            log.error("Exception occurred when building PrimeOCCPricesStg object: {} ", e.getMessage());
            throw  new Exception(e);
        }
        return primeOCCPricesStg;
    }

    private String buildJsonObject(PrimeOCCPricesStg primeOCCPricesStg, List<TemplateFields> templateFields,
                                   DataEvent dataEvent, Long productId) throws Exception {
        JSONObject obj = new JSONObject();
        try {
            if (templateFields != null && !templateFields.isEmpty()) {
                obj.put(templateFields.get(0).getFieldname(), primeOCCPricesStg.getPrimeOCCPricesPK().getBusinessDate());
                obj.put(templateFields.get(1).getFieldname(), primeOCCPricesStg.getCurrency());
                obj.put(templateFields.get(2).getFieldname(), primeOCCPricesStg.getPriceDate());
                obj.put(templateFields.get(3).getFieldname(), primeOCCPricesStg.getPriceLast());
                obj.put(templateFields.get(4).getFieldname(), productId);
                obj.put(templateFields.get(5).getFieldname(), primeOCCPricesStg.getSource());
                obj.put(templateFields.get(6).getFieldname(), dataEvent.getTemplateId());
                obj.put(templateFields.get(7).getFieldname(), dataEvent.getEventId());
            } else {
                log.info("Could not build json for row with product symbol {} ", primeOCCPricesStg.getPrimeOCCPricesPK().getSymbol());
            }
        } catch (Exception e) {
            log.error("Exception occurred when building Json object: {}", e.getMessage());
            throw new Exception(e);
        }
        return obj.toString();
    }

    private String createProductLookupSymbolString(MktDataFull mktDataFull, String strikePrice) throws Exception {
        StringBuilder prodSymbol = new StringBuilder();
        try {
            String formattedStrikePrice = buildStrikePrice(strikePrice);
            Instrmt instrmt = mktDataFull.getInstrmt();
            String maturityDate = DateUtils.convertDatePattern(instrmt.getMatDt(), "yyyy-MM-dd", "yyMMdd");
            prodSymbol.append(instrmt.getSym()).append("  ").append(maturityDate)
                    .append(getCFIChar(instrmt.getCfi()).get()).append(formattedStrikePrice);
        } catch (Exception e) {
            log.error("Exception occurred when building Product Look Up key: {} ", e.getMessage());
            throw new Exception(e);
        }
        return prodSymbol.toString();
    }


    private static String buildStrikePrice(String strikePrice) throws Exception {
        String formattedStrikePrice;
        try {
            String[] parts = strikePrice.split("\\.");
            String beforeDecimalStr = parts[0];
            String afterDecimalStr = parts.length > 1 ? parts[1] : "";
            beforeDecimalStr = String.format("%05d", Integer.valueOf(beforeDecimalStr));
            afterDecimalStr = (afterDecimalStr.length() < 3) ? String.format("%-3s", afterDecimalStr).replace(" ", "0")
                    : afterDecimalStr.substring(0, 3);
            formattedStrikePrice = beforeDecimalStr.concat(afterDecimalStr);
        } catch (IllegalArgumentException illegalArgumentException) {
            log.error("Exception occurred when building strike price: {}", illegalArgumentException.getMessage());
            throw new Exception(illegalArgumentException);
        }
        return formattedStrikePrice;
    }

    private static Optional<Character> getCFIChar(String cfi) throws Exception {
        Optional<Character> optional;
        try {
            if (cfi == null || cfi.length() <= 2) {
                throw new IllegalArgumentException();
            }
            optional = Optional.of(cfi.charAt(1));
        } catch (IllegalArgumentException illegalArgumentException) {
            log.error("Exception occurred when reading CFI string: {}", illegalArgumentException.getMessage());
            throw new Exception(illegalArgumentException);
        }
        return optional;
    }
}
