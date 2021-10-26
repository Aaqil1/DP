package com.cantor.cfsecured.datahub.benchmark.service;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import org.apache.kafka.clients.producer.Producer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.benchmark.model.BenchmarkRateValue;
import com.cantor.cfsecured.datahub.controller.RestTemplateController;
import com.cantor.cfsecured.datahub.dao.BuisnessDateRepository;
import com.cantor.cfsecured.datahub.service.KafkaPublisherService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
public class BenchMarkRateLoadServiceImpl implements BenchMarkRateLoadService {

	@Autowired
	private BuisnessDateRepository buisnessDateRepository;

	@Autowired
	private KafkaPublisherService kafkaPublisherService;

	@Autowired
	private RestTemplateController restTemplateController;

	@Value("${kafka.benchmarkrate.topic}")
	private String topicName;

	@Override
	public void loadBenchMarkRateDetails() {
		String businessDate = buisnessDateRepository.findByActiveNd("Y");
		System.out.println(" business Date from DB " + businessDate);
		List<Object[]> objArrList = Collections.emptyList();
		objArrList = (List<Object[]>) restTemplateController.findRateUsingGET(businessDate);

		System.out.println("size of objects Recieved " + objArrList.size());
		List<BenchmarkRateValue> benchmarkRateValueList = null;
		if (objArrList.size() > 0) {
			benchmarkRateValueList = new ArrayList<>();
			for (Object[] objArr : objArrList) {
				BenchmarkRateValue benchmarkRateValue = new BenchmarkRateValue();

				benchmarkRateValue.setBenchmarkDefinitionId(Integer.valueOf((String) objArr[0]));
				benchmarkRateValue.setBusinessDate((Date) objArr[1]);
				benchmarkRateValue.setLoadTime((LocalTime) objArr[2]);
				benchmarkRateValue.setRateDate((Date) (objArr[3]));
				benchmarkRateValue.setValue(Integer.valueOf((String) objArr[4]));

				benchmarkRateValueList.add(benchmarkRateValue);
			}
		}
		System.out.println("size of the resultsList " + benchmarkRateValueList.size());

		Producer<String, String> producer = kafkaPublisherService.initialize();

		for (BenchmarkRateValue benchmarkRateValue : benchmarkRateValueList) {

			populateAndPublishKafkaMsg(producer, benchmarkRateValue);

		}

		if (benchmarkRateValueList.size() > 0) {
			kafkaPublisherService.flushData(producer);
			log.info("Flush all data on the topic ");
		}
		kafkaPublisherService.closeProducer(producer);
	}

	private void populateAndPublishKafkaMsg(Producer<String, String> producer, BenchmarkRateValue benchmarkRateValue) {
		ObjectMapper mapper = new ObjectMapper();
		String message;
		try {
			message = mapper.writeValueAsString(benchmarkRateValue);
			System.out.println("benchmark message -> "+ message);
			kafkaPublisherService.sendMsgToKafka(producer, topicName, message);
		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

}
