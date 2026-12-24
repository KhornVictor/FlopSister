package edu.itc.library.domain;

public interface NotificationChannel {

    void send(Member to, Notification notification);

    boolean supports(ContactPreference preference);
}
