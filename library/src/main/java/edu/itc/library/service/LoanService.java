package edu.itc.library.service;

import edu.itc.library.domain.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.UUID;

@Service
public class LoanService {

    private final LoanRepository loans;
    private final MemberRepository members;
    private final CopyRepository copies;

    public LoanService(LoanRepository loans,
                       MemberRepository members,
                       CopyRepository copies) {

        this.loans = loans;
        this.members = members;
        this.copies = copies;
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
                yield new Borrowed(saved);
            }

            case Rejected r -> r;
        };
    }
}