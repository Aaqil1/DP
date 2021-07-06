package com.cantor.cfsecured.datahub.service;

import java.io.File;

import org.springframework.stereotype.Service;

import com.cantor.cfsecured.datahub.model.DataTemplate;

public abstract class IDataReader {

	public abstract void processFile(DataTemplate dataTemplate, File fileName);
}
