package com.cantor.cfsecured.datahub.handler.xml;

import com.cantor.cfsecured.datahub.model.DataTemplate;

import java.io.File;

public interface XMLReaderApi {

    public void readFile(DataTemplate dataTemplate, File fileName);
}
