package com.hotelhub.notification;

import com.hotelhub.model.Email;

public interface EmailSender {
    void send(Email to, String subject, String body);
}
