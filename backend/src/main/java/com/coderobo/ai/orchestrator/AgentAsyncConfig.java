package com.coderobo.ai.orchestrator;

import java.util.concurrent.Executor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
@EnableAsync
public class AgentAsyncConfig {

	@Bean(name = "agentExecutor")
	@Profile("!test")
	public Executor agentExecutor() {
		ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
		executor.setThreadNamePrefix("coderobo-agent-");
		executor.setCorePoolSize(2);
		executor.setMaxPoolSize(4);
		executor.setQueueCapacity(50);
		executor.initialize();
		return executor;
	}

	@Bean(name = "agentExecutor")
	@Profile("test")
	public Executor testAgentExecutor() {
		return Runnable::run;
	}

}
