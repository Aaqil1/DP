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
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.client.RestTemplate;

import com.cantor.cfsecured.datahub.model.DataTemplate;
import com.cantor.cfsecured.datahub.service.DataTemplateService;
import com.cantor.cfsecured.datahub.service.RestTemplateReaderService;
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
	
	@Bean
	public RestTemplate restTemplate() {
	    return new RestTemplate();
	}
	
	@Autowired
	public RestTemplateReaderService restTemplateReaderService ;
	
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

//	private void startFileWatcher() {
//		Iterable<DataTemplate> dataTemplates = dataTemplateService.getAllDataTemplates();
//		Iterator<DataTemplate> itr = dataTemplates.iterator();
//		Set<String> fileWatchDir = new HashSet<>();
//		while(itr.hasNext()) {
//			DataTemplate dataTemplate = itr.next();
//			fileWatchDir.add(dataTemplate.getSourcePath());
//		}
//		log.info("size of source path list {}",fileWatchDir.toString());
//		Iterator<String> watchItr = fileWatchDir.iterator();
//		while(watchItr.hasNext()) {
//			String sourcePath = watchItr.next();
//			log.info("sourcePath {}",sourcePath);
//			try {
//				fileWatcher.execute(sourcePath);
//			} catch(Exception ex) {
//				log.error("Exception while starting the file watcher for sourcePath {}", sourcePath);
//				ex.printStackTrace();
//			}
//		}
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
//}
