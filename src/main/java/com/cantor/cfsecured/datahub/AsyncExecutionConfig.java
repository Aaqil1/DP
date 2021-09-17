package com.cantor.cfsecured.datahub;

import java.util.Arrays;
import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
@EnableAsync
public class AsyncExecutionConfig implements AsyncConfigurer {

	@Bean
	@Override
	public Executor getAsyncExecutor() {
	        final ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
	        executor.setThreadNamePrefix("File Processing -");
	        executor.setDaemon(false);
	        executor.setCorePoolSize(10);
	        executor.setMaxPoolSize(100);
	        executor.setQueueCapacity(500);
	        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
	        executor.initialize();
	        
	        return executor;
	}
	
	@Override
	public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
        return (ex, method, params) ->
                System.err.println("Error while executing Async task in " + method + " with params " + Arrays.toString(params) + "\n "+ex.getMessage());
    }
}
