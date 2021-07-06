package com.cantor.cfsecured.datahub.pbtrade.service;

import java.sql.Date;

import javax.mail.MessagingException;

import org.springframework.stereotype.Service;

import com.cantor.cfsecured.datahub.pbtrade.model.EodTaxlotsRecon;

@Service
public interface EmailNotificationService {

	public void SendEmailwithMimeMessage(int count,Iterable<EodTaxlotsRecon> reconObj,Date businessdate) throws MessagingException;
}
