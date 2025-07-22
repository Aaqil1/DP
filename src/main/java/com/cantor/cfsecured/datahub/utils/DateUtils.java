package com.cantor.cfsecured.datahub.utils;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.LongStream;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang.StringUtils;

@Slf4j
public class DateUtils {
	
	public static final String YYYY_MM_DD = "yyyyMMdd";
	
	public static final String HYPHEN = "-";
	
	public static final String MM_DD = "MMdd";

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
	
	public static String getFormattedDateString (Date dateString, String toFormat) {
		
		DateFormat dateFormat = new SimpleDateFormat(toFormat); 
		String date  =  null ;
		
		try {
			 date = dateFormat.format(dateString);
			
		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}
		
		return date;
	}
	
	public static boolean isWeekEnd(LocalDate date) {
		boolean isWeek = false;
		if (DayOfWeek.FRIDAY.equals(date.getDayOfWeek())) {
			isWeek = true;
		}

		return isWeek;
	}

	public static boolean isStartofMonth(LocalDate date) {
		boolean isStart = false;
		if (date.getDayOfMonth() == 1) {
			isStart = true;
		}
		if (date.getDayOfMonth() == 2) {
			if (DayOfWeek.SUNDAY.equals(date.getDayOfWeek())) {
				isStart = true;
			}
		}
		return isStart;
	}
	
	public static boolean isWeekDay(LocalDate date) {
		boolean isWeek = true;
		if (DayOfWeek.SATURDAY.equals(date.getDayOfWeek()) || DayOfWeek.SUNDAY.equals(date.getDayOfWeek())) {
			isWeek = false;
		}

		return isWeek;
	}

	public static Long getSqlDateInLong(Date strDate) {
		Long longDate = Long.MIN_VALUE;
		if (strDate != null) {
			try {
				Date date = getSqlDate(strDate);
				longDate = Long.valueOf(getLongFormattedDate(date.toString()));

			} catch (Exception ex) {
				ex.printStackTrace();
			}
		}

		return longDate;
	}

	public static java.sql.Date getSqlDate(Date date) {

		return new java.sql.Date(date.getTime());
	}

	public static String getLongFormattedDate(String date) {

		if (date != null && date.contains(HYPHEN)) {
			date = date.replaceAll(HYPHEN, "");
		}

		return date;
	}

	private static DateTimeFormatter getDateTimeFormatter(String pattern) {
		return new DateTimeFormatterBuilder().parseCaseInsensitive()
				.append(DateTimeFormatter.ofPattern(pattern)).toFormatter();
	}
	public static String getStringDateFromLocalDate(LocalDate fromFormat, String toFormat) {
		String toFormatDate = null;
		if (fromFormat != null) {
			DateTimeFormatter toDateFormatter = getDateTimeFormatter(toFormat);
			toFormatDate = toDateFormatter.format(fromFormat);
		}
		return toFormatDate;
	}

	public static String getSqlDateToString(java.sql.Date date, String toFormat) {

		DateFormat dateFormat = new SimpleDateFormat(toFormat);
		String dateString = null;

		try {
			dateString = dateFormat.format(date);

		} catch (Exception e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
		}

		return dateString;
	}
	
	public static LocalDate parseDateStringToLocalDate(String date, String format) {
		LocalDate localDate = LocalDate.now();

		if (date != null && !date.trim().isEmpty()) {

			localDate = LocalDate.parse(date, getDateTimeFormatter(format));
		}
		return localDate;

	}
	
	public static java.sql.Date getBusinessDate(String dateString) {
		Calendar cal = Calendar.getInstance();
		cal.set(Integer.parseInt(dateString.substring(0, 4)), Integer.parseInt(dateString.substring(4, 6)) - 1,
				Integer.parseInt(dateString.substring(6)));
		log.debug("business Date {}", new java.sql.Date(cal.getTimeInMillis()));
		return new java.sql.Date(cal.getTimeInMillis());
	}

	public static List<LocalDate> getWeekdaysBetween(LocalDate startDate, LocalDate endDate) {
		return LongStream.rangeClosed(0, ChronoUnit.DAYS.between(startDate, endDate))
				.mapToObj(startDate::plusDays)
				.filter(date -> {
					DayOfWeek day = date.getDayOfWeek();
					return day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY;
				})
				.collect(Collectors.toList());
	}

	public static String convertDatePattern(String inputDate, String fromPattern, String toPattern) throws Exception {
		DateTimeFormatter inputDtFormatter = DateTimeFormatter.ofPattern(fromPattern);
		DateTimeFormatter outputDtFormatter = DateTimeFormatter.ofPattern(toPattern);
		String outputDate = null;
		try{
			if(StringUtils.isBlank(inputDate)){
				throw new RuntimeException("Input date is null");
			}
			LocalDate localDate = LocalDate.parse(inputDate, inputDtFormatter);
			outputDate = localDate.format(outputDtFormatter);
		}catch(DateTimeParseException dateTimeParseException){
			throw  new RuntimeException(dateTimeParseException);
		} catch (Exception e) {
			log.debug("Exception occurred when converting date format- ", e.getMessage());
			throw new Exception(e);
		}
		return outputDate;
	}




}
