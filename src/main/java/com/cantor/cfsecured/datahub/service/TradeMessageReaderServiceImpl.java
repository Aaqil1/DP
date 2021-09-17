package com.cantor.cfsecured.datahub.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.apache.kafka.clients.producer.Producer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.dao.BuisnessDateRepository;
import com.cantor.cfsecured.datahub.pbtrade.dao.FctTradeActivityRepository;
import com.cantor.cfsecured.datahub.pbtrade.model.FctTradeActivity;
import com.cantor.cfsecured.datahub.pbtrade.model.FctTradeAndTradeActivity;
import com.cantor.cfsecured.datahub.pbtrade.model.OptionBalanceTransaction;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;


@Slf4j
@Component
public class TradeMessageReaderServiceImpl implements TradeMessageReaderService {

	@Autowired
	private FctTradeActivityRepository fctTradeActivityRepository;
	
	@Autowired
	private BuisnessDateRepository buisnessDateRepository;
	
	@Autowired
	private KafkaPublisherService kafkaPublisherService;
	
	@Value("${kafka.optionsbalancing.topic}")
	private String topicName;
	
	@Override
	public void getFctTradeData() {
		String businessDate = buisnessDateRepository.findByActiveNd("Y");
		System.out.println(" business Date from DB " + businessDate);
		//List<Object[]> objArrList = fctTradeActivityRepository.getTradeDetails(previousDate);
		List<Object[]> objArrList = Collections.emptyList();
		int count = 0;
		String previousDate = businessDate;
		do {
			previousDate = buisnessDateRepository.getPreviousDate(previousDate);
			System.out.println(" previous business Date "+ previousDate);
			objArrList = fctTradeActivityRepository.getTradeDetails(previousDate);
			count++;
		} while (objArrList.size() == 0 && count < 5);
		System.out.println("size of activities "+objArrList.size());
		List<FctTradeAndTradeActivity> tradeAndActivities = null;
		if(objArrList.size() > 0) {
			tradeAndActivities = new ArrayList<>();
			for(Object[] objArr : objArrList) {
				FctTradeAndTradeActivity fctTradeAndTradeActivity = new FctTradeAndTradeActivity();
				
				fctTradeAndTradeActivity.setAcctNbr(String.valueOf(objArr[0]));
				fctTradeAndTradeActivity.setBrokerID(String.valueOf(objArr[1]));
				fctTradeAndTradeActivity.setQuantity(String.valueOf(objArr[2]));
				fctTradeAndTradeActivity.setPrice(String.valueOf(objArr[3]));
				
				fctTradeAndTradeActivity.setTradeDate(String.valueOf(objArr[4]));
				fctTradeAndTradeActivity.setNetAmount(String.valueOf(objArr[5]));
				
				fctTradeAndTradeActivity.setTransactionDescription(String.valueOf(objArr[6]));
				fctTradeAndTradeActivity.setSymbol(String.valueOf(objArr[7]));
				fctTradeAndTradeActivity.setOptionPutCallInd(String.valueOf(objArr[8]));
				fctTradeAndTradeActivity.setOptionExpDate(String.valueOf(objArr[9]));
				fctTradeAndTradeActivity.setOptionStrikePrice(String.valueOf(objArr[10]));
				fctTradeAndTradeActivity.setTransactionTypeCode(String.valueOf(objArr[11]));
				fctTradeAndTradeActivity.setTradeId(String.valueOf(objArr[12]));
				fctTradeAndTradeActivity.setInternalId(String.valueOf(objArr[13]));
				fctTradeAndTradeActivity.setEntryDate(String.valueOf(objArr[14]));
				fctTradeAndTradeActivity.setOptionCode(null);
				
				tradeAndActivities.add(fctTradeAndTradeActivity);
			}
			
			System.out.println("size of the fctTradeAndActivity List " + tradeAndActivities.size());
			
			Producer<String, String> producer = kafkaPublisherService.initialize();
			
			for(FctTradeAndTradeActivity fctTradeAndTradeActivity : tradeAndActivities) {
				System.out.println("AcctNbr "+fctTradeAndTradeActivity.getAcctNbr());
				System.out.println("BrokerID "+fctTradeAndTradeActivity.getBrokerID());
				System.out.println("Quantity "+fctTradeAndTradeActivity.getQuantity());
				System.out.println("Price "+fctTradeAndTradeActivity.getPrice());
				System.out.println("TradeDate "+fctTradeAndTradeActivity.getTradeDate());
				System.out.println("NetAmount "+fctTradeAndTradeActivity.getNetAmount());
				System.out.println("TransactionDescription "+fctTradeAndTradeActivity.getTradeStatus());
				System.out.println("Symbol "+fctTradeAndTradeActivity.getSymbol());
				System.out.println("PutCallInd "+fctTradeAndTradeActivity.getOptionPutCallInd());
				System.out.println("OptionExpDate "+fctTradeAndTradeActivity.getOptionExpDate());
				System.out.println("StrikePrice "+fctTradeAndTradeActivity.getOptionStrikePrice());
				System.out.println("OptionCode "+fctTradeAndTradeActivity.getOptionCode());
				System.out.println("TransactionType code "+fctTradeAndTradeActivity.getTransactionTypeCode());
				System.out.println("TradeId "+fctTradeAndTradeActivity.getTradeId());
				System.out.println("InternalId "+fctTradeAndTradeActivity.getInternalId());
				System.out.println("Entry Date "+fctTradeAndTradeActivity.getEntryDate());
				
				populateAndPublishTradeMsg(producer, fctTradeAndTradeActivity);
				
			}
			
			if(tradeAndActivities.size() > 0) {
				kafkaPublisherService.flushData(producer);
				log.info("Flush all data on the topic ");
			}
			kafkaPublisherService.closeProducer(producer);
		}
	}
	
	private void populateAndPublishTradeMsg(Producer<String, String> producer,FctTradeAndTradeActivity fctTradeAndTradeActivity) {
		OptionBalanceTransaction optionBalanceTransaction = new OptionBalanceTransaction();
		optionBalanceTransaction.setTradeSource("CSL");
		optionBalanceTransaction.setClient(fctTradeAndTradeActivity.getAcctNbr());
		optionBalanceTransaction.setBrokerId(fctTradeAndTradeActivity.getBrokerID());
		optionBalanceTransaction.setTradeQuantity(fctTradeAndTradeActivity.getQuantity());
		optionBalanceTransaction.setTradePrice(fctTradeAndTradeActivity.getPrice());
		optionBalanceTransaction.setTradeDate(fctTradeAndTradeActivity.getTradeDate());
		optionBalanceTransaction.setTradeOptionSymbol(fctTradeAndTradeActivity.getSymbol());
		//below is temporary
		optionBalanceTransaction.setCusip(fctTradeAndTradeActivity.getSymbol());
		optionBalanceTransaction.setTradeOptionType(fctTradeAndTradeActivity.getOptionPutCallInd());
		optionBalanceTransaction.setTradeOptionExpDate(fctTradeAndTradeActivity.getOptionExpDate());
		optionBalanceTransaction.setTradeOptionStrikePrice(fctTradeAndTradeActivity.getOptionStrikePrice());
		optionBalanceTransaction.setTradeNetAmount(fctTradeAndTradeActivity.getNetAmount());
		optionBalanceTransaction.setTradeBuySell(fctTradeAndTradeActivity.getTransactionDescription());
		optionBalanceTransaction.setOptionCode(fctTradeAndTradeActivity.getOptionCode());
		// hard code for now to overwrite above line
		optionBalanceTransaction.setOptionCode("Open");
		optionBalanceTransaction.setTransactionStatus("New");
		
		optionBalanceTransaction.setTradeId(fctTradeAndTradeActivity.getTradeId());
		optionBalanceTransaction.setTransactionType(fctTradeAndTradeActivity.getTransactionTypeCode());
		optionBalanceTransaction.setEntryDate(fctTradeAndTradeActivity.getEntryDate());
		
		ObjectMapper mapper = new ObjectMapper();
		String message;
		try {
			message = mapper.writeValueAsString(optionBalanceTransaction);
			System.out.println("Option Balancing msg -> "+ message);
			kafkaPublisherService.sendMsgToKafka(producer, topicName, message);
		} catch (JsonProcessingException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		
	}

}
