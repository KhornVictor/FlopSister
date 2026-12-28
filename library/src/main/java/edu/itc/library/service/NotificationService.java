package edu.itc.library.service;

import java.util.List;

import org.springframework.stereotype.Service;

import edu.itc.library.domain.Member;
import edu.itc.library.domain.ContactPreference;
import edu.itc.library.domain.Notification;
import edu.itc.library.domain.NotificationChannel;

@Service
public class NotificationService {

    private final List<NotificationChannel> channels;

    public NotificationService(List<NotificationChannel> channels) {
        if (channels == null || channels.isEmpty()) {
            throw new IllegalArgumentException(
                "At least one notification channel is required"
            );
        }
        this.channels = List.copyOf(channels);
    }

    public void notifyMember(
            Member to,
            Notification notification,
            ContactPreference preference) {

        for (NotificationChannel channel : channels) {
            if (channel.supports(preference)) {
                channel.send(to, notification);
            }
        }
    }
}
