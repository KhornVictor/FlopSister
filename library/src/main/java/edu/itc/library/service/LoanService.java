package edu.itc.library.service;

import edu.itc.library.domain.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class LoanService {

    private final LoanRepository loans;
    private final MemberRepository members;
    private final CopyRepository copies;
    private final List<NotificationChannel> channels;

    public LoanService(LoanRepository loans,
                       MemberRepository members,
                       CopyRepository copies,
                       List<NotificationChannel> channels) {
        if (loans == null || members == null || copies == null) {
            throw new IllegalArgumentException("Repositories are required");
        }
        if (channels == null || channels.isEmpty()) {
            throw new IllegalArgumentException(
                "At least one notification channel is required"
            );
        }
        this.loans = loans;
        this.members = members;
        this.copies = copies;
        this.channels = List.copyOf(channels);
    }

    @Transactional
    public BorrowResult borrow(UUID memberId,
                               String barcode,
                               LocalDate today) {

        Member member = members.findById(memberId)
            .orElse(null);

        if (member == null) {
            return new Rejected("member not found");
        }

        Copy copy = copies.findById(barcode)
            .orElse(null);

        if (copy == null) {
            return new Rejected("copy not found");
        }

        BorrowResult result = member.borrow(copy, today);

        return switch (result) {
            case Borrowed b -> {
                Loan saved = loans.save(b.loan());
                copies.save(copy);
                notifyMember(
                    member,
                    new Notification(
                        "Borrowed copy " + copy.barcode() + ", due on " + saved.dueOn()
                    )
                );
                yield new Borrowed(saved);
            }

            case Rejected r -> r;
        };
    }

    @Transactional
    public Loan giveBack(UUID loanId, LocalDate today) {
        Loan loan = loans.findById(loanId)
            .orElseThrow(() -> new NoSuchElementException("Loan not found: " + loanId));

        loan.markReturned(today);
        loan.copy().markAvailable();

        copies.save(loan.copy());
        Loan saved = loans.save(loan);

        notifyMember(
            loan.member(),
            new Notification("Returned copy " + loan.copy().barcode() + " on " + today)
        );

        return saved;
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
