package com.cantor.cfsecured.datahub.pbtrade.service;

import java.io.ByteArrayOutputStream;
import java.sql.Date;
import java.text.NumberFormat;
import java.util.Locale;
import javax.activation.DataHandler;
import javax.activation.DataSource;
import javax.mail.Message;
import javax.mail.Multipart;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;
import javax.mail.util.ByteArrayDataSource;

import org.apache.poi.hssf.usermodel.HSSFFont;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.CreationHelper;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.cantor.cfsecured.datahub.pbtrade.model.EodTaxlotsRecon;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class EmailNotificationServiceImpl implements EmailNotificationService {

	@Autowired
	private JavaMailSender emailSender;

	@Value("${notifications.mail.from.id}")
	private String fromMailId;

	@Value("${notifications.mail.to.id}")
	private String toMailId;
	
	@Value("${notifications.mail.subject}")
    private String subject;


	public void SendEmailwithMimeMessage(int count, Iterable<EodTaxlotsRecon> reconObj, Date businessdate) {
		log.info("Entering sendMimeMessageEMail method ");

		MimeMessage message = emailSender.createMimeMessage();

		try {
			message.setFrom(fromMailId);
			message.setRecipients(Message.RecipientType.TO, toMailId);
			message.setSubject(subject.replace("count", Integer.toString(count))+" for " + businessdate);
            String msg = "Total " + count + " taxlots mismatched in EOD Taxlot Recon Process \n" + "\n"
					+ "Please find the attached file for the mismatched taxlots\n" + "\n";

			Multipart multipart = new MimeMultipart();

			MimeBodyPart textBodyPart = new MimeBodyPart();
			textBodyPart.setText(msg);
			MimeBodyPart attachmentBodyPart = new MimeBodyPart();
			NumberFormat nf = NumberFormat.getInstance(new Locale("en", "US"));
			HSSFWorkbook xlsFile = new HSSFWorkbook();
			HSSFSheet sheet = xlsFile.createSheet("Reconciliation");
			CreationHelper helper = xlsFile.getCreationHelper();
			Row header = sheet.createRow(0);
			CellStyle style = xlsFile.createCellStyle();
			CellStyle style1 = xlsFile.createCellStyle();
			HSSFFont font = xlsFile.createFont();
			font.setFontName(HSSFFont.FONT_ARIAL);
			font.setFontHeightInPoints((short) 10);
			font.setBold(true);
			style.setFont(font);
			style.setBorderLeft(BorderStyle.THICK);
			style.setBorderRight(BorderStyle.THICK);
			style.setBorderTop(BorderStyle.THICK);
			style.setBorderBottom(BorderStyle.THICK);
			style1.setFillForegroundColor(IndexedColors.RED.getIndex());
			style1.setFillPattern(FillPatternType.SOLID_FOREGROUND);

			header.createCell(0).setCellValue(helper.createRichTextString("Recon Status"));
			header.createCell(1).setCellValue(helper.createRichTextString("Txlt_AccntDimId"));
			header.createCell(2).setCellValue(helper.createRichTextString("P3_AccntDimId"));
			header.createCell(3).setCellValue(helper.createRichTextString("Txlt_PrdctId"));
			header.createCell(4).setCellValue(helper.createRichTextString("P3_PrdctId"));
			header.createCell(5).setCellValue(helper.createRichTextString("Txlt_Quantity"));
			header.createCell(6).setCellValue(helper.createRichTextString("P3_Quantity"));
			header.createCell(7).setCellValue(helper.createRichTextString("QuantityDiff"));
			header.createCell(8).setCellValue(helper.createRichTextString("Key"));
			for (int j = 0; j <= 8; j++)
				header.getCell(j).setCellStyle(style);

			int i = 0;
			for (EodTaxlotsRecon taxlot : reconObj) {
				Row dataRow = sheet.createRow(i + 1);
				dataRow.createCell(0).setCellValue(taxlot.getReconStatus());
				if (taxlot.getReconStatus().equals("Extra"))
					dataRow.getCell(0).setCellStyle(style1);
				if (taxlot.getT_AcctDimId() != null)
					dataRow.createCell(1).setCellValue(taxlot.getT_AcctDimId());
				if (taxlot.getP_AcctDimId() != null)
					dataRow.createCell(2).setCellValue(taxlot.getP_AcctDimId());
				if (taxlot.getT_ProductDimId() != null) 
					dataRow.createCell(3).setCellValue(taxlot.getT_ProductDimId().toString());
				if (taxlot.getP_ProductDimId() != null)
					dataRow.createCell(4).setCellValue(taxlot.getP_ProductDimId().toString());
				if (taxlot.getTaxlot_Qty() != null)
					dataRow.createCell(5).setCellValue(nf.format(taxlot.getTaxlot_Qty()));
				if (taxlot.getP3_Qty() != null)
					dataRow.createCell(6).setCellValue(nf.format(taxlot.getP3_Qty()));
				if (taxlot.getQty_Diff() != null)
					dataRow.createCell(7).setCellValue(nf.format(taxlot.getQty_Diff()));
				if (taxlot.getT_AcctDimId() != null && taxlot.getT_ProductDimId() != null) {
					dataRow.createCell(8)
							.setCellValue((taxlot.getT_AcctDimId() + "_" + taxlot.getT_ProductDimId().toString()));
				} else
					dataRow.createCell(8).setCellValue("");
				i++;
			}

			ByteArrayOutputStream bos = new ByteArrayOutputStream();
            xlsFile.write(bos);
			bos.close();
			DataSource fds = new ByteArrayDataSource(bos.toByteArray(), "application/vnd.ms-excel");
			attachmentBodyPart.setDataHandler(new DataHandler(fds));
			attachmentBodyPart.setFileName("TaxlotReconFile_" + businessdate + ".xls");
			multipart.addBodyPart(textBodyPart); 
			multipart.addBodyPart(attachmentBodyPart); 
			message.setContent(multipart);
			emailSender.send(message);
		}   catch (Exception e) {
			e.printStackTrace();
		}
	}
	public CellStyle createHeaderStyle(HSSFWorkbook xlsFile ) {
		CellStyle style = xlsFile.createCellStyle();
		HSSFFont font = xlsFile.createFont();
		font.setFontName(HSSFFont.FONT_ARIAL);
		font.setFontHeightInPoints((short) 10);
		font.setBold(true);
		style.setFont(font);
		style.setBorderLeft(BorderStyle.THICK);
		style.setBorderRight(BorderStyle.THICK);
		style.setBorderTop(BorderStyle.THICK);
		style.setBorderBottom(BorderStyle.THICK);
		return style;
	}
	public CellStyle createDataStyle(HSSFWorkbook xlsFile ) {
		CellStyle style = xlsFile.createCellStyle();
		style.setFillForegroundColor(IndexedColors.RED.getIndex());
		style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		return style;
	}
	public Row createHeaderRow(HSSFSheet sheet,CreationHelper helper,HSSFWorkbook xlsFile  ) {
		int i=0;
		Row header = sheet.createRow(0);
		header.createCell(i).setCellValue(helper.createRichTextString("Recon Status"));
		header.createCell(i++).setCellValue(helper.createRichTextString("Txlt_AccntDimId"));
		header.createCell(i++).setCellValue(helper.createRichTextString("P3_AccntDimId"));
		header.createCell(i++).setCellValue(helper.createRichTextString("Txlt_PrdctId"));
		header.createCell(i++).setCellValue(helper.createRichTextString("P3_PrdctId"));
		header.createCell(i++).setCellValue(helper.createRichTextString("Txlt_Quantity"));
		header.createCell(i++).setCellValue(helper.createRichTextString("P3_Quantity"));
		header.createCell(i++).setCellValue(helper.createRichTextString("QuantityDiff"));
		header.createCell(i++).setCellValue(helper.createRichTextString("Key"));
		
		  
		 
		return header;
	}
	public Row createDataRow(HSSFSheet sheet,Iterable<EodTaxlotsRecon> reconObj,HSSFWorkbook xlsFile ) {
		int i=1;
		int j=0;
		Row dataRow=null;
		NumberFormat nf = NumberFormat.getInstance(new Locale("en", "US"));
		for (EodTaxlotsRecon taxlot : reconObj) {
			dataRow = sheet.createRow(i + 1);
			dataRow.createCell(j).setCellValue(taxlot.getReconStatus());
			if (taxlot.getReconStatus().equals("Extra"))
				dataRow.getCell(j).setCellStyle(createDataStyle(xlsFile));
			if (taxlot.getT_AcctDimId() != null)
				dataRow.createCell(j++).setCellValue(taxlot.getT_AcctDimId());
			if (taxlot.getP_AcctDimId() != null)
				dataRow.createCell(j++).setCellValue(taxlot.getP_AcctDimId());
			if (taxlot.getT_ProductDimId() != null) 
				dataRow.createCell(j++).setCellValue(taxlot.getT_ProductDimId().toString());
			if (taxlot.getP_ProductDimId() != null)
				dataRow.createCell(j++).setCellValue(taxlot.getP_ProductDimId().toString());
			if (taxlot.getTaxlot_Qty() != null)
				dataRow.createCell(j++).setCellValue(nf.format(taxlot.getTaxlot_Qty()));
			if (taxlot.getP3_Qty() != null)
				dataRow.createCell(j++).setCellValue(nf.format(taxlot.getP3_Qty()));
			if (taxlot.getQty_Diff() != null)
				dataRow.createCell(j++).setCellValue(nf.format(taxlot.getQty_Diff()));
			if (taxlot.getT_AcctDimId() != null && taxlot.getT_ProductDimId() != null) {
				dataRow.createCell(j++)
						.setCellValue((taxlot.getT_AcctDimId() + "_" + taxlot.getT_ProductDimId().toString()));
			} else
				dataRow.createCell(j++).setCellValue("");
			i++;
			j=0;
		}
		return dataRow;
	}
}