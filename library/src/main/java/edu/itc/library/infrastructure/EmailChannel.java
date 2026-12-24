package edu.itc.library.infrastructure;

import edu.itc.library.domain.Member;
import edu.itc.library.domain.ContactPreference;
import edu.itc.library.domain.Notification;
import edu.itc.library.domain.NotificationChannel;

public class EmailChannel implements NotificationChannel {

    @Override
    public void send(Member to, Notification notification) {
        System.out.println("Sending EMAIL to: " + to.getEmail());
        System.out.println("Message: " + notification.getMessage());
    }

    @Override
    public boolean supports(ContactPreference preference) {
        return preference == ContactPreference.EMAIL;
    }
}
