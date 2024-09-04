package com.cantor.cfsecured.datahub.utils;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateDeserializer;

import lombok.extern.slf4j.Slf4j;

@Slf4j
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
	
	
	public static String getUpdatedParamsJson(Map<String, Object> paramMap) {
		log.info("paramMap" + paramMap.toString());
		String jsonObj = null;
		if (paramMap.size() > 0) {

			try {
				jsonObj = new ObjectMapper().writeValueAsString(paramMap);
				log.info("params JSON1  -> {}", jsonObj.toString());
			} catch (JsonProcessingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}

		}
		return jsonObj;
	}
	
	
	public static <T> T readValues(String message, Class<T> type) {

		ObjectMapper objectMapper = getObjectMapper();

		try {
			return objectMapper.readValue(message, type);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return null;

	}

	public static <T> T readValuesForObject(ObjectMapper objectMapper, String message, Class<T> type) {

		try {
			return objectMapper.readValue(message, type);
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		return null;

	}
	
	public static String writeToJson(final Object obj) {
		try {
			return getObjectMapper().writeValueAsString(obj);
		} catch (JsonProcessingException e) {
			throw new RuntimeException(e);
		}
	}
}
