package com.hotelhub.notification;

public interface SmsSender {
    void send(String phone, String text);
}
