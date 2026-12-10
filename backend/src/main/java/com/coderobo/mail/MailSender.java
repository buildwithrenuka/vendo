package com.coderobo.mail;

public interface MailSender {

	void send(String to, String subject, String text);

}
