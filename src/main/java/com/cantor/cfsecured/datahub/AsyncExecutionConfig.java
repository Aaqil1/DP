package com.cantor.cfsecured.datahub;

import java.util.Arrays;

import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
@EnableAsync
public class AsyncExecutionConfig implements AsyncConfigurer {

	@Bean
	@Override
	public AsyncTaskExecutor getAsyncExecutor() {
	        final ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
	        executor.setThreadNamePrefix("File Processing -");
	        executor.setDaemon(false);
	        executor.setCorePoolSize(100);
	        executor.setMaxPoolSize(150);
	        executor.setQueueCapacity(500);
	        executor.initialize();

	        return executor;
	}
	
	@Override
	public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return (ex, method, params) ->
                System.err.println("Error while executing Async task in " + method + " with params " + Arrays.toString(params) + "\n "+ex.getMessage());
    }
}
