package com.cantor.cfsecured.datahub.scheduler;

import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;

import com.cantor.cfsecured.datahub.AsyncExecutionConfig;
import com.cantor.cfsecured.datahub.model.DataTemplate;
import com.cantor.cfsecured.datahub.service.DataTemplateService;
import com.cantor.cfsecured.datahub.watcher.CustomFileWatcher;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class TemplateReaderScheduler {

	@Autowired
	private DataTemplateService dataTemplateService;

	@Autowired
	private CustomFileWatcher customFileWatcher;

	@Autowired
	private AsyncExecutionConfig asyncExecutionConfig;

	// @Scheduled(cron="0/30 * * * * *")
	@Scheduled(fixedDelay = 30000)
	public void getDataTemplateMap() {
		log.info("Entering TemplateReaderScheduler {}", System.currentTimeMillis());

		startFileWatcher();

		log.info("Exiting TemplateReaderScheduler {}", System.currentTimeMillis());
	}

	private void startFileWatcher() {
		Iterable<DataTemplate> dataTemplates = dataTemplateService.getAllDataTemplates();
		Iterator<DataTemplate> itr = dataTemplates.iterator();
		Set<String> fileWatchDir = new HashSet<>();
		Set<String> messageTempSet = new HashSet<>();
		Set<String> dbTempSet = new HashSet<>();
		Set<String> restTempSet = new HashSet<>();
		while (itr.hasNext()) {
			DataTemplate dataTemplate = itr.next();
			if(!"ConsumerLoad".equalsIgnoreCase(dataTemplate.getTemplateType())) {
				if ("TXT".equals(dataTemplate.getSourceType()) || "CSV".equals(dataTemplate.getSourceType())
						|| "FIXML".equals(dataTemplate.getSourceType())) {
					fileWatchDir.add(dataTemplate.getSourcePath());
				} else if ("DB".equals(dataTemplate.getSourceType())) {
					dbTempSet.add(dataTemplate.getSourcePath());
				} else if ("MESSAGE".equals(dataTemplate.getSourceType())) {
					messageTempSet.add(dataTemplate.getSourcePath());
				} else if ("REST".equals(dataTemplate.getSourceType())) {
					restTempSet.add(dataTemplate.getSourcePath());
				}
			}
		}

		log.info("size of source path list {}", fileWatchDir);
		Iterator<String> watchItr = fileWatchDir.iterator();
		while (watchItr.hasNext()) {
			String sourcePath = watchItr.next();
			try {
				customFileWatcher.execute(sourcePath);

				if (asyncExecutionConfig.getAsyncExecutor() instanceof ThreadPoolTaskExecutor) {
					ThreadPoolTaskExecutor executor = (ThreadPoolTaskExecutor) asyncExecutionConfig.getAsyncExecutor();
					log.info("TR Executor active count -----> {} ",
							executor.getActiveCount() + ":" + executor.getPoolSize());
				}
			} catch (Exception ex) {
				log.error("Exception while starting the file watcher for sourcePath = " + sourcePath, ex);
				ex.printStackTrace();
			}
		}
	}
}
