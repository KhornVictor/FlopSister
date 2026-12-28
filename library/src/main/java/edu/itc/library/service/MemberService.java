package edu.itc.library.service;

import edu.itc.library.domain.ContactPreference;
import edu.itc.library.domain.Member;
import edu.itc.library.domain.MemberRepository;
import edu.itc.library.domain.Notification;
import edu.itc.library.domain.NotificationChannel;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class MemberService {

    private final MemberRepository members;
    private final List<NotificationChannel> channels;

    public MemberService(MemberRepository members,
                         List<NotificationChannel> channels) {
        if (members == null) {
            throw new IllegalArgumentException("Member repository is required");
        }
        if (channels == null || channels.isEmpty()) {
            throw new IllegalArgumentException(
                "At least one notification channel is required"
            );
        }
        this.members = members;
        this.channels = List.copyOf(channels);
    }

    @Transactional
    public Member register(Member member) {
        if (member == null) {
            throw new IllegalArgumentException("Member is required");
        }
        Member saved = members.save(member);
        notifyMember(
            saved,
            new Notification("Welcome to the ITC Campus Library, " + saved.getName())
        );
        return saved;
    }

    public Optional<Member> find(UUID id) {
        return members.findById(id);
    }

    private void notifyMember(Member member, Notification notification) {
        ContactPreference preference = member.contactPreference();
        for (NotificationChannel channel : channels) {
            if (channel.supports(preference)) {
                channel.send(member, notification);
            }
        }
    }
}
