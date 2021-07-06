package com.cantor.cfsecured.datahub.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.cantor.cfsecured.datahub.model.DataTemplate;
import com.cantor.cfsecured.datahub.model.Product;
import com.cantor.cfsecured.datahub.service.DataTemplateService;

import lombok.extern.slf4j.Slf4j;

@RequestMapping(value="/product")
@RestController
@Slf4j
public class ProductController {
	
	@Autowired
	private DataTemplateService dataTemplateService;
	
	/*@Autowired
	private PriceDataExtractReportService priceDataService;

	@Value("${pricedata.source.service.url}")
	private String priceTargetURL;*/

	@RequestMapping(value="/get/{productId}", method=RequestMethod.GET, produces=MediaType.APPLICATION_JSON_VALUE)
	public Product getProduct(@PathVariable("productId") int productId) {
		Product product = new Product();
		//time being using product id as the template Id just for testing data template
		DataTemplate dataTemplate = dataTemplateService.getDataTemplateById(productId);
		if(dataTemplate != null) {
			log.info("TemplateId {}" ,dataTemplate.getTemplateId());
			log.info("ServiceConfig() {}" , dataTemplate.getServiceConfig());
			log.info("SourceName {}" , dataTemplate.getSourceName());
			log.info("SourcePath {}" , dataTemplate.getSourcePath());
			log.info("SourceType {}" , dataTemplate.getSourceType());
			log.info("TemplateSubType {}" , dataTemplate.getTemplateSubType());
			log.info("TemplateType {}" , dataTemplate.getTemplateType());
		}
		return product;
	}
	
	/*@RequestMapping(value = "/csl-priceData/{priceDate}/{priceType}/{subscriberCode}")
	@ResponseBody
	public String processCSLPriceData(@PathVariable("priceDate") Date priceDate,
										@PathVariable("priceType") String priceType,
										@PathVariable("subscriberCode") String subscriberCode) throws SQLException, Exception {
		long tmStart = 0, tmInit = 0, tmTotal = 0;
		tmStart = System.currentTimeMillis();
		String inputLine = "";
		HttpURLConnection connection = null;
		StringBuffer response = new StringBuffer();
		String runStatus = "";
		try {
			tmInit = System.currentTimeMillis();
			
			log.info("Start - ReportController:processCSLPriceData() in ms:" + (int) (tmInit - tmStart) + " ms");
			URL url = new URL(priceTargetURL + priceDate + "/" + priceType + "/" + subscriberCode);
			log.info("Requested URL:" + url);
			connection = (HttpURLConnection) url.openConnection();
			connection.setRequestMethod("POST");
			connection.setDoOutput(true);
			connection.setRequestProperty("Content-Type", "application/json");
			connection.setConnectTimeout(1000 * 60 * 5);
			connection.setReadTimeout(1000 * 60 * 5);
			connection.connect();

			log.info("Response code is: " + connection.getResponseCode());

			BufferedReader in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
			while ((inputLine = in.readLine()) != null) {
				response.append(inputLine);
			}

			if (priceDataService.readCSLResponseData(response.toString(), priceDate, priceType, subscriberCode))
				runStatus = "Success: Successfully price data process completed!!!";
			else
				runStatus = "Failed: Exception occured in price data process";

			in.close();			

		} catch (Exception e) {
			runStatus = "Failed: Exception occured in price data process";
			e.printStackTrace();
		} finally {
			connection.disconnect();
			response.setLength(0);
		}
		tmTotal = (int) (System.currentTimeMillis() - tmStart);
		log.info("End - ReportController:processCSLPriceData() in ms:" + tmTotal);
		return runStatus;
	}*/
}
