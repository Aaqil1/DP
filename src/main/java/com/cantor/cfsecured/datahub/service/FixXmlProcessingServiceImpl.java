package com.cantor.cfsecured.datahub.service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Timestamp;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.model.DataEvent;
import com.cantor.cfsecured.datahub.model.DataTemplate;
import com.cantor.cfsecured.datahub.model.OccTrade;
import com.cantor.cfsecured.datahub.model.TemplateFields;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

@Component
@Scope("prototype")
@Slf4j
public class FixXmlProcessingServiceImpl implements FixXmlProcessingService {

	@Autowired
	private ConvertFixml2JavaObj convertFixml2JavaObj;
	
	@Override
	public boolean isFileAlreadyProcessed(Integer templateId, String fileName) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public void readFile(File latestFile, DataTemplate dataTemplate) {
		
		try {
			String data = new String(Files.readAllBytes(Paths.get(latestFile.toURI())));
			
			List<Map<String, String>> tradeList = convertFixml2JavaObj.covertFixMLToJava(data);
			
			processAndPublishMessages(tradeList);
		
		} catch (IOException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

	}

	@Override
	public boolean isValidFileFormat(String[] headers, List<TemplateFields> templateFields) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean isValidRecord(List<TemplateFields> templateFields, String[] nextLine) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public void copyFile(File sourceFile) {
		// TODO Auto-generated method stub

	}

	@Override
	public void moveFile(File latestFile, Path destinationDir) {
		// TODO Auto-generated method stub

	}

	@Override
	public void deleteFile(File latestFile) {
		// TODO Auto-generated method stub

	}

	@Override
	public DataEvent save(DataEvent fileDescriptor) {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public Path getDestinationDirPath(String sourceDir, String newFolderName) {
		// TODO Auto-generated method stub
		return null;
	}
	
	private void processAndPublishMessages(List<Map<String, String>> tradeMapList) {
		
		String id="";
		String R = "";
		String symbol=null;
		String optionExpDate = null;
		String optionPutCallInd=null;
		String optionStrikePrice = null;
		
		int i =0;
		System.out.println("Size of tradeMapList before pulishing "+tradeMapList.size());
		for (Map<String, String> map : tradeMapList) {			
			OccTrade trade = new OccTrade();
			int count=0;
			String cusip = null;
			for (Entry<String, String> entry : map.entrySet()) {
				//optionlog.info("key => value :" + entry.getKey() + " => " + entry.getValue());
				/* newly added setters for internal elements */
				trade.setTradeSource("OCC");
				
				java.util.Date utilDate = new java.util.Date();
				long sqltimestamp = utilDate.getTime();
				Timestamp time = new Timestamp(sqltimestamp);
				//optionlog.info("timestamp time >>>>>>>>>>>>>>>>>>>>>>>" + time.toString());
				
				trade.setCreateTimeStamp(time.toString());
				trade.setModifiedTimeStamp(time.toString());
				trade.setModificationCount("0");
				if (entry.getKey().equalsIgnoreCase("TransTyp")) {
					
					 String transType = entry.getValue();
					trade.setTransactionType((entry.getValue()));
					if(transType.equals("0"))
					{
						trade.setTransactionStatus("NEW");
					}
					else {
						trade.setTransactionStatus("CANCEL");
					}
				}
				if (entry.getKey().equalsIgnoreCase("TrdSubTyp")) {
					trade.setTradeSubType((entry.getValue()));
				}
				if (entry.getKey().equalsIgnoreCase("RptTyp")) {
					trade.setRptType((entry.getValue()));
				}
				if (entry.getKey().equalsIgnoreCase("CFI")) {
					String optionType = entry.getValue();
					
					  String charecter = optionType.substring(1, 2);
					  //optionlog.info("CFI Option type :" + charecter);
					  optionPutCallInd = charecter;
					  if(charecter.equalsIgnoreCase("P"))
						  trade.setTradeOptionType("PUT");
					  if(charecter.equalsIgnoreCase("C")) 
						  trade.setTradeOptionType("CALL");
					 
					
				}

				if (entry.getKey().equalsIgnoreCase("RptID")) {
					trade.setTradeId(entry.getValue());
				}

				if (entry.getKey().equalsIgnoreCase("LastQty")) {
					trade.setTradeQuantity((entry.getValue()));
				}
				if (entry.getKey().equalsIgnoreCase("LastPx")) {
					trade.setTradePrice((entry.getValue()));
				}
				if (entry.getKey().equalsIgnoreCase("TrdDt")) {
					trade.setTradeDate((entry.getValue()));
				}
				if (entry.getKey().equalsIgnoreCase("TrdTyp")) {
					trade.setTradeTypeCode(entry.getValue());
				}
				if (entry.getKey().equalsIgnoreCase("BizDt")) {
					trade.setEntryDate((entry.getValue()));
				}
				if (entry.getKey().equalsIgnoreCase("Sym")) {
					symbol = entry.getValue();
					trade.setTradeOptionSymbol(entry.getValue());
				}
				if (entry.getKey().equalsIgnoreCase("MatDt")) {
					optionExpDate = entry.getValue();
					trade.setTradeOptionExpDate((entry.getValue()));
				}
				if (entry.getKey().equalsIgnoreCase("StrkPx")) {
					optionStrikePrice=entry.getValue();
					trade.setTradeOptionStrikePrice((entry.getValue()));
				}
				if (entry.getKey().equalsIgnoreCase("StrkCcy")) {
					trade.setCurrency(entry.getValue());
				}
				if (entry.getKey().equalsIgnoreCase("Exch")) {
					trade.setExchangeCode(entry.getValue());
				}
				if (entry.getKey().equalsIgnoreCase("Amt")) {
					trade.setTradeNetAmount((entry.getValue()));
				}
				if (entry.getKey().equalsIgnoreCase("Side")) {
					String buysell = entry.getValue();
					if(buysell.equals("1"))
						trade.setTradeBuySell("BUY");
					if(buysell.equals("2"))
						trade.setTradeBuySell("SELL");
				}
				if (entry.getKey().equalsIgnoreCase("Ccy")) {

				}
				if (entry.getKey().equalsIgnoreCase("PosEfct")) {
					trade.setOptionCode(entry.getValue());
				}

				if (entry.getKey().equalsIgnoreCase("R")) {
					R=entry.getValue();
					

				}
				
				if (entry.getKey().equalsIgnoreCase("ID") ) {
					   id= entry.getValue();
					   if (R.equals("2")) {
							trade.setBrokerId(id);
							//optionlog.info("BrokerId :" + id);
							R="";
						}
						if (R.equals("24")) {
							trade.setClient(id);
							//optionlog.info("client :" + id);
							R="";
						}
					  	if(R.equals("1"))
					  	{
					  		trade.setExecutingClearingFirm(id);
					  		R="";
					  	}
					  	if(R.equals("18"))
					  	{
					  		trade.setClearingMember(entry.getValue());
					  		R="";
					  	}
					  
					}
				if (entry.getKey().equalsIgnoreCase("PosEfct")) {
					String optionCode = entry.getValue();
					if(optionCode.equalsIgnoreCase("O"))
						trade.setOptionCode("OPEN");
					if(optionCode.equalsIgnoreCase("C"))
						trade.setOptionCode("CLOSE");
				}
				
				
			
				/*orfFee
				commision
				occBrokerCode
				otherFees yet to discuss*/
				
				/*
				 * if (entry.getKey().equalsIgnoreCase("Txt")) {
				 * trade.setClearingMember(entry.getValue()); }
				 */
				
				if (entry.getKey().equalsIgnoreCase("ClOrdID")) {
					trade.setOrderID(entry.getValue());
				}
				
				if (entry.getKey().equalsIgnoreCase("CustCpcty")) {
					trade.setCtiCode(entry.getValue());
				}
				
				if (entry.getKey().equalsIgnoreCase("ExchSpeclInstr")) {
					trade.setExchangeInstructions(entry.getValue());
				}
				
				if (entry.getKey().equalsIgnoreCase("MLegRptTyp")) {
					trade.setSpreadIndicator(entry.getValue());
				}
				if (entry.getKey().equalsIgnoreCase("TrdID")) {
					trade.setExchangeAssignedTradeID(entry.getValue());
				}
				if (entry.getKey().equalsIgnoreCase("TrdCode")) {
					trade.setTradeCode(entry.getValue());
				}
				
				if (optionExpDate != null && optionStrikePrice != null && symbol != null && optionPutCallInd != null) {
					count++;
					String[] ddmmyyyy = optionExpDate.split("-");
					String _optionExpDate = "";
					
					if(symbol.length()>6)
					{
						symbol = symbol.substring(0,6);
					}
					
					int symbolLength = symbol.length();
					for(int l = 6;l>symbolLength;l--)
					{
						symbol+=" ";
					}
					
					for (String s : ddmmyyyy) {
						if(s.length()==4)
						{
							String s1 = s.substring(2, s.length());
							_optionExpDate += s1;
						}
						else 
							_optionExpDate += s;
					}
					
					String[] price = optionStrikePrice.split("\\.");
					String _optionStrikePrice = "";
					String _optionStrikePriceDecimal = "";
					for (int k = 0 ;k<price.length;k++) {
						 
						if(k==0)
						{
							int len = price[k].length();;
							
							for (int j = 5; j > len; j--) {
								price[k]= "0" + price[k];
							}
							_optionStrikePrice = price[k];
						}
						if(k==1)
						{
							int len = price[k].length();
							for(int m = 3;m>len;m--)
							{
								price[k]=  price[k] +"0";
							}
							_optionStrikePriceDecimal = price[k];
						}
					}
				
					if(price.length==1)
						_optionStrikePrice +="000";
					else
						_optionStrikePrice +=_optionStrikePriceDecimal;
				
				cusip = (symbol + _optionExpDate + optionPutCallInd + _optionStrikePrice).trim();
				
				}
			}
			
			trade.setCusip(cusip);
			
			symbol="";
			optionExpDate = "";
			optionPutCallInd="";
			optionStrikePrice = "";
			
			String json = null;
			try {
				json = new ObjectMapper().writeValueAsString(trade);
			} catch (JsonProcessingException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
			}
			System.out.println("COnversion of OCC trade Msg ----> Json >>>>>>>"+json);
			
			// Publishing to Kafka topic 
			//	producer.sendMessage(json);
		}
	}

}
