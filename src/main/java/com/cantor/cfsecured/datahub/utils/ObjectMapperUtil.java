package com.cantor.cfsecured.datahub.utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;

public final class ObjectMapperUtil {

	private static ObjectMapper objectMapper;

	private ObjectMapperUtil() {

	}

	public static ObjectMapper getInstance() {
		if (objectMapper == null) {
			synchronized (ObjectMapper.class) {
				if (objectMapper == null) {
					objectMapper = new ObjectMapper();
				}
			}
		}
		return objectMapper;
	}

	public static ObjectMapper getObjectMapper() {

		ObjectMapper mapper = ObjectMapperUtil.getInstance();
		mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
		JavaTimeModule javaLocalDateModule = new JavaTimeModule();
		javaLocalDateModule.addDeserializer(LocalDate.class, new LocalDateDeserializer(DateTimeFormatter.ISO_DATE));
		mapper.registerModule(javaLocalDateModule);

		return mapper;
	}

}
