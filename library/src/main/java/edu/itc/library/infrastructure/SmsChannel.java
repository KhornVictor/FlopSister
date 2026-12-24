package edu.itc.library.infrastructure;

import edu.itc.library.domain.Member;
import edu.itc.library.domain.ContactPreference;
import edu.itc.library.domain.Notification;
import edu.itc.library.domain.NotificationChannel;

public class SmsChannel implements NotificationChannel {

    @Override
    public void send(Member to, Notification notification) {
        System.out.println("Sending SMS to: " + to.getPhoneNumber());
        System.out.println("Message: " + notification.getMessage());
    }

    @Override
    public boolean supports(ContactPreference preference) {
        return preference == ContactPreference.SMS;
    }
}
