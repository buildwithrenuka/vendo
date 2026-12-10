package com.coderobo.mail;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Map;

import tools.jackson.databind.ObjectMapper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("!test")
public class ResendMailSender implements MailSender {

	private static final Logger log = LoggerFactory.getLogger(ResendMailSender.class);

	private final MailProperties properties;
	private final ObjectMapper mapper;
	private final HttpClient http;

	public ResendMailSender(MailProperties properties, ObjectMapper mapper) {
		this.properties = properties;
		this.mapper = mapper;
		this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
	}

	@Override
	public void send(String to, String subject, String text) {
		if (!properties.hasApiKey()) {
			log.info("RESEND_API_KEY is not set, so the email to {} was not sent. Subject: {}\n{}", to, subject, text);
			return;
		}
		try {
			String body = mapper.writeValueAsString(Map.of(
					"from", properties.getFrom(),
					"to", List.of(to),
					"subject", subject,
					"text", text));
			HttpRequest request = HttpRequest.newBuilder()
					.uri(URI.create("https://api.resend.com/emails"))
					.header("Authorization", "Bearer " + properties.getResendApiKey())
					.header("Content-Type", "application/json")
					.timeout(Duration.ofSeconds(20))
					.POST(HttpRequest.BodyPublishers.ofString(body))
					.build();
			HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
			if (response.statusCode() / 100 != 2) {
				throw new IllegalStateException("Resend rejected the email with status " + response.statusCode() + ": "
						+ response.body());
			}
		}
		catch (IllegalStateException exception) {
			throw exception;
		}
		catch (InterruptedException exception) {
			Thread.currentThread().interrupt();
			throw new IllegalStateException("Sending the email was interrupted.");
		}
		catch (Exception exception) {
			throw new IllegalStateException("Sending the email failed.");
		}
	}

}
