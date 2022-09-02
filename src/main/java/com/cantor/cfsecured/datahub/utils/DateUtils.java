package com.cantor.cfsecured.datahub.utils;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class DateUtils {

	private DateUtils() {

	}

	public static List<LocalDate> getDatesBetween(LocalDate startDate, LocalDate endDate) {

		long numOfDaysBetween = ChronoUnit.DAYS.between(startDate, endDate);
		return IntStream.iterate(0, i -> i + 1).limit(numOfDaysBetween + 1).mapToObj(i -> startDate.plusDays(i))
				.collect(Collectors.toList());
	}
	
	

	public static Date getFormattedDate (String dateString, String fromFormat) {
		
		DateFormat dateFormat = new SimpleDateFormat(fromFormat); 
		Date date  =  null ;
		
		try {
			 date = dateFormat.parse(dateString);
			
		} catch (ParseException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		return date;
	}
	
	public static String getFormattedDateString (Date dateString, String fromFormat) {
		
		DateFormat dateFormat = new SimpleDateFormat(fromFormat); 
		String date  =  null ;
		
		try {
			 date = dateFormat.format(dateString);
			
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		return date;
	}

}
