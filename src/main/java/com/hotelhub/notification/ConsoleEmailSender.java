package com.hotelhub.notification;

import com.hotelhub.model.Email;

public class ConsoleEmailSender implements EmailSender {
    @Override
    public void send(Email to, String subject, String body) {
        System.out.println("[Email] To: " + to.getValue() + " | Subject: " + subject);
    }
}