package com.cantor.cfsecured.datahub;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

import lombok.extern.slf4j.Slf4j;
import springfox.documentation.swagger2.annotations.EnableSwagger2;

@EnableWebMvc
@EnableSwagger2
@EnableDiscoveryClient
@SpringBootApplication
@EnableScheduling
@EnableAsync
//@EntityScan({"com.cantor.cfsecured.datahub.model","com.cantor.cfsecured.datahub.pbtrade.model"})
@Slf4j
public class DataHubPublisherApplication implements CommandLineRunner {

	
	public static void main(String[] args) {
		SpringApplication application = new SpringApplication(DataHubPublisherApplication.class); 
		application.run(args);
	}

	@Override
	public void run(String... args) throws Exception {
		log.info("inside run method ");
		//startFileWatcher();
		/*String[] beans = appContext.getBeanDefinitionNames();
        Arrays.sort(beans);
        for (String bean : beans) {
            System.out.println(bean);
        }*/
		
	}


}
