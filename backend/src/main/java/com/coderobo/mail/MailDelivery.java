package com.coderobo.mail;

import java.util.concurrent.Executor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class MailDelivery {

	private static final Logger log = LoggerFactory.getLogger(MailDelivery.class);

	private final MailSender sender;

	public MailDelivery(MailSender sender) {
		this.sender = sender;
	}

	@Async("mailExecutor")
	@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
	public void deliver(MailRequested mail) {
		try {
			sender.send(mail.to(), mail.subject(), mail.text());
		}
		catch (RuntimeException exception) {
			log.warn("Email to {} was not delivered: {}", mail.to(), exception.getMessage());
		}
	}

	@Configuration
	static class MailExecutorConfig {

		@Bean(name = "mailExecutor")
		@Profile("!test")
		Executor mailExecutor() {
			ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
			executor.setThreadNamePrefix("coderobo-mail-");
			executor.setCorePoolSize(1);
			executor.setMaxPoolSize(2);
			executor.setQueueCapacity(100);
			executor.initialize();
			return executor;
		}

		@Bean(name = "mailExecutor")
		@Profile("test")
		Executor testMailExecutor() {
			return Runnable::run;
		}

	}

}
