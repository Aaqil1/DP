package com.cantor.cfsecured.datahub.utils.parser;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.xml.bind.JAXBContext;
import javax.xml.stream.XMLInputFactory;
import javax.xml.stream.XMLStreamException;
import javax.xml.stream.XMLStreamReader;
import java.io.FileNotFoundException;
import java.io.InputStream;

@Component
@Slf4j
public class StaxJAXBXmlParser {

    private static XMLInputFactory staxFactory;

    private static XMLInputFactory staxFactory() {
        if (staxFactory == null) {
            staxFactory = buildStaxFactory();
        }
        return staxFactory;
    }

    private static XMLInputFactory buildStaxFactory() {
        XMLInputFactory staxFactory = XMLInputFactory.newInstance();
        staxFactory.setProperty(XMLInputFactory.IS_NAMESPACE_AWARE, false);
        return staxFactory;
    }

    public XMLStreamReader getXMLStreamReader(InputStream inputStream)
            throws FileNotFoundException, XMLStreamException {
        XMLStreamReader streamReader = null;
        try {
            streamReader = staxFactory().createXMLStreamReader(inputStream);

        } catch (XMLStreamException ex) {
            throw new RuntimeException(ex);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return streamReader;
    }





}
