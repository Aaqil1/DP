package com.cantor.cfsecured.datahub;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.ApplicationContext;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

import com.cantor.cfsecured.datahub.model.DataTemplate;
import com.cantor.cfsecured.datahub.service.DataTemplateService;
import com.cantor.cfsecured.datahub.watcher.FileWatcher;

import lombok.extern.slf4j.Slf4j;

@SpringBootApplication
@EnableScheduling
@EnableAsync
//@EntityScan({"com.cantor.cfsecured.datahub.model","com.cantor.cfsecured.datahub.pbtrade.model"})
@Slf4j
public class DataHubPublisherApplication implements CommandLineRunner {

	@Autowired
	private DataTemplateService dataTemplateService;
	
	@Autowired
	private FileWatcher fileWatcher;
	
	@Autowired
    private ApplicationContext appContext;
	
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


	
	/* @Bean(name="fileReaderTaskExecutor")
	 public ThreadPoolTaskExecutor taskExecutor() {
	        ThreadPoolTaskExecutor taskExecutor = new ThreadPoolTaskExecutor();
	        taskExecutor.setCorePoolSize(5);
	        taskExecutor.setMaxPoolSize(10);
	        taskExecutor.setQueueCapacity(50);
	        taskExecutor.setWaitForTasksToCompleteOnShutdown(true);
	        taskExecutor.setThreadNamePrefix("FileReaderTaskExecutor -");
	        taskExecutor.initialize();
	        return taskExecutor;
	    }*/
}
