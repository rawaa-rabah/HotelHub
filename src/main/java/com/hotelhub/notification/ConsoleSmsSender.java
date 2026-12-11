package com.hotelhub.notification;

public class ConsoleSmsSender implements SmsSender {
    @Override
    public void send(String phone, String text) {
        System.out.println("[SMS] To: " + phone + " | Text: " + text);
    }
}