package edu.itc.library.web;

import edu.itc.library.domain.*;
import edu.itc.library.service.LoanService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.NoSuchElementException;
import java.util.UUID;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping("/borrow")
    public ResponseEntity<BorrowResponse> borrow(
            @RequestBody BorrowRequest request) {

        BorrowResult result = loanService.borrow(
            request.memberId(),
            request.barcode(),
            LocalDate.now()
        );

        return switch (result) {
            case Borrowed b -> ResponseEntity.ok(
                new BorrowResponse(
                    true,
                    b.loan().getLoanId(),
                    b.loan().dueOn(),
                    null
                )
            );

            case Rejected r -> ResponseEntity.badRequest()
                .body(new BorrowResponse(
                    false,
                    null,
                    null,
                    r.reason()
                ));
        };
    }

    @PostMapping("/{loanId}/return")
    public ResponseEntity<LoanDto> giveBack(@PathVariable UUID loanId) {
        try {
            Loan loan = loanService.giveBack(loanId, LocalDate.now());
            return ResponseEntity.ok(new LoanDto(
                loan.getLoanId(),
                loan.member().getMemberId(),
                loan.copy().barcode(),
                loan.borrowedOn(),
                loan.dueOn(),
                loan.returnedOn()
            ));
        } catch (NoSuchElementException ex) {
            return ResponseEntity.notFound().build();
        } catch (IllegalStateException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }
}
