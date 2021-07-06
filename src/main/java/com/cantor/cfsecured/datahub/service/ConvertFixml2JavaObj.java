package com.cantor.cfsecured.datahub.service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Component;

@Component
public class ConvertFixml2JavaObj {

	public List<Map<String, String>> covertFixMLToJava(String msg1) throws IOException
	{
		List<Map<String, String>> list  = new ArrayList<Map<String, String>>();
		
		//Trade Msg starts with <Batch> and ends with </Batch>. Under a single msg multiple <trdCaptRpt> present
		String msg =msg1.substring(msg1.indexOf("<TrdCaptRpt"), msg1.indexOf("</Batch>")); 
		
		String[] sub = msg.split("</TrdCaptRpt>");   //Sub[] contains all trades  received from a FIXML 
		System.out.println("No . Of trade Present in FIXML File "+(sub.length-1));
		
		for(int i=0;i<sub.length;i++)
		{
			if(sub[i].contains("<TrdCaptRpt")) //conditioning for ignoring <posRpt>
				list.add(scanner(sub[i]));
		}
		System.out.println("No . Of trade Present in List of Map "+list.size());
		return list;
	}
	
	/**
	 * Received String Array and Split in further Smaller Portions based on citeria.
	 * @param sub
	 * @return void
	 */
	public Map<String, String> scanner(String sub) {
		ArrayList<String[]> scannerList = new ArrayList<String[]>();
		String[] subtrade = null;
		subtrade = sub.split(">");
		scannerList.add(subtrade);
		Map<String, String> list = subScanner(scannerList);
		
		return list;
	}
	
	public Map<String, String> subScanner(ArrayList<String[]> scannerList) {
		
		ArrayList<String[]> subTradeList = new ArrayList<String[]>();
		String[] subString = null;
		for (String[] scannerString : scannerList) {
			for (String newSubtrade : scannerString) {
				subString = newSubtrade.split(" ");
				subTradeList.add(subString);
			}
		}
		Map<String, String> list = refiner(subTradeList);
		
		return list;
	}
	
	public Map<String, String>  refiner(ArrayList<String[]> subTradeList) {
		Map<String, String> tradeMap = new HashMap<String, String>();
		
		for (String[] refinerString : subTradeList) {
			
			for (String element : refinerString) {
				if (element.contains("=")) {
					String[] elements = element.split("=");
					String value = elements[1].substring(1, elements[1].trim().length() - 1).contains("\"")?
							elements[1].substring(1, elements[1].trim().length() - 1).replace("\"", "").trim():
								elements[1].substring(1, elements[1].trim().length() - 1);
							
					tradeMap.put(elements[0], value);
				}
			}
		}
		
		return tradeMap;
	}
}
