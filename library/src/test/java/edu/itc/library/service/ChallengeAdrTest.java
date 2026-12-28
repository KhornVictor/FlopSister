package edu.itc.library.service;

import edu.itc.library.domain.*;

import jakarta.persistence.CascadeType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class ChallengeAdrTest {

    private static final class RecordingChannel implements NotificationChannel {
        private final ContactPreference supported;
        private final List<String> sentMessages = new ArrayList<>();

        RecordingChannel(ContactPreference supported) {
            this.supported = supported;
        }

        @Override
        public void send(Member to, Notification notification) {
            sentMessages.add(to.getName() + ":" + notification.getMessage());
        }

        @Override
        public boolean supports(ContactPreference preference) {
            return this.supported == preference;
        }
    }

    @Test
    void bookCopyAssociationIsUnidirectionalComposition() throws NoSuchFieldException {
        // ADR-0001: Copy must not carry a back-reference to Book
        for (Field field : Copy.class.getDeclaredFields()) {
            assertNotEquals(Book.class, field.getType(),
                "Copy must not reference Book directly");
        }

        Field copiesField = Book.class.getDeclaredField("copies");
        OneToMany oneToMany = copiesField.getAnnotation(OneToMany.class);
        assertNotNull(oneToMany);
        assertEquals("", oneToMany.mappedBy());
        assertTrue(Arrays.asList(oneToMany.cascade()).contains(CascadeType.ALL));
        assertTrue(oneToMany.orphanRemoval());

        JoinColumn joinColumn = copiesField.getAnnotation(JoinColumn.class);
        assertNotNull(joinColumn);
        assertEquals("book_isbn", joinColumn.name());
        assertFalse(joinColumn.nullable());

        Book book = new Book("978-0134685991", "Effective Java");
        Copy copy = book.addCopy("BC-1", "A1");
        assertEquals(List.of(copy), book.copies());
        assertThrows(UnsupportedOperationException.class, () -> book.copies().clear());
    }

    @Test
    void memberRegistrationNotifiesThroughNotificationChannel() {
        // ADR-0002: Welcome notification goes through NotificationChannel matching preference
        Map<UUID, Member> store = new HashMap<>();
        MemberRepository members = new MemberRepository() {
            @Override public Optional<Member> findById(UUID id) {
                return Optional.ofNullable(store.get(id));
            }
            @Override public Member save(Member member) {
                store.put(member.getMemberId(), member);
                return member;
            }
        };

        RecordingChannel email = new RecordingChannel(ContactPreference.EMAIL);
        RecordingChannel sms = new RecordingChannel(ContactPreference.SMS);

        MemberService service = new MemberService(members, List.of(email, sms));
        Student student = new Student(
            UUID.randomUUID(),
            "Dara",
            new Email("dara@itc.edu"),
            "012345678",
            "S-2001",
            "Software Engineering",
            ContactPreference.EMAIL
        );

        Member saved = service.register(student);

        assertEquals(Optional.of(saved), service.find(student.getMemberId()));
        assertEquals(1, email.sentMessages.size());
        assertTrue(email.sentMessages.getFirst().contains("Welcome"));
        assertTrue(sms.sentMessages.isEmpty());
    }

    @Test
    void loanBorrowAndGiveBackNotifyThroughPreferredChannel() {
        Map<UUID, Member> memberStore = new HashMap<>();
        Map<String, Copy> copyStore = new HashMap<>();
        Map<UUID, Loan> loanStore = new HashMap<>();

        MemberRepository members = new MemberRepository() {
            @Override public Optional<Member> findById(UUID id) {
                return Optional.ofNullable(memberStore.get(id));
            }
            @Override public Member save(Member member) {
                memberStore.put(member.getMemberId(), member);
                return member;
            }
        };
        CopyRepository copies = new CopyRepository() {
            @Override public Optional<Copy> findById(String barcode) {
                return Optional.ofNullable(copyStore.get(barcode));
            }
            @Override public Copy save(Copy copy) {
                copyStore.put(copy.barcode(), copy);
                return copy;
            }
        };
        LoanRepository loans = new LoanRepository() {
            @Override public Optional<Loan> findById(UUID id) {
                return Optional.ofNullable(loanStore.get(id));
            }
            @Override public Loan save(Loan loan) {
                loanStore.put(loan.getLoanId(), loan);
                return loan;
            }
            @Override public List<Loan> findOverdue(LocalDate today) {
                return loanStore.values().stream()
                    .filter(l -> l.returnedOn() == null && l.dueOn().isBefore(today))
                    .toList();
            }
        };

        Staff staff = new Staff(
            UUID.randomUUID(),
            "Sophea",
            new Email("sophea@itc.edu"),
            "099888777",
            "Computer Science",
            ContactPreference.SMS
        );
        Book book = new Book("978-0134685991", "Effective Java");
        Copy copy = book.addCopy("BC-10", "B2");
        memberStore.put(staff.getMemberId(), staff);
        copyStore.put(copy.barcode(), copy);

        RecordingChannel email = new RecordingChannel(ContactPreference.EMAIL);
        RecordingChannel sms = new RecordingChannel(ContactPreference.SMS);

        LoanService service = new LoanService(loans, members, copies, List.of(email, sms));
        LocalDate borrowDate = LocalDate.of(2026, 9, 25);

        BorrowResult result = service.borrow(staff.getMemberId(), "BC-10", borrowDate);
        Loan loan = switch (result) {
            case Borrowed b -> b.loan();
            case Rejected r -> fail("Expected Borrowed, got Rejected: " + r.reason());
        };

        assertEquals(CopyStatus.ON_LOAN, copy.status());
        assertEquals(1, sms.sentMessages.size());
        assertTrue(email.sentMessages.isEmpty());

        LocalDate returnDate = borrowDate.plusDays(5);
        Loan returned = service.giveBack(loan.getLoanId(), returnDate);

        assertEquals(returnDate, returned.returnedOn());
        assertEquals(CopyStatus.AVAILABLE, copy.status());
        assertEquals(2, sms.sentMessages.size());
        assertTrue(sms.sentMessages.getLast().contains("Returned"));
    }

    @Test
    void fineServicePaysFineThroughDomainPorts() {
        Student student = new Student(
            UUID.randomUUID(), "Lina", new Email("lina@itc.edu"), "S-3001"
        );
        Book book = new Book("978-0134685991", "Effective Java");
        Copy copy = book.addCopy("BC-20", "C1");
        Loan loan = new Loan(
            UUID.randomUUID(),
            student,
            copy,
            LocalDate.of(2026, 9, 1),
            LocalDate.of(2026, 9, 15)
        );
        Money amount = new Money(new BigDecimal("2.50"), "USD");
        Fine fine = new Fine(loan, amount, LocalDate.of(2026, 9, 20));

        Map<Long, Fine> fineStore = new HashMap<>();
        fineStore.put(1L, fine);
        FineRepository fines = new FineRepository() {
            @Override public Optional<Fine> findById(Long fineId) {
                return Optional.ofNullable(fineStore.get(fineId));
            }
            @Override public Fine save(Fine saved) {
                fineStore.put(1L, saved);
                return saved;
            }
        };

        List<Money> charged = new ArrayList<>();
        PaymentGateway gateway = (money, token) -> {
            charged.add(money);
            return new Receipt(money);
        };
        FeePolicy policy = new DailyFeePolicy(
            "USD",
            new Money(new BigDecimal("0.50"), "USD"),
            new Money(new BigDecimal("20.00"), "USD")
        );

        FineService service = new FineService(fines, policy, gateway);
        Fine paid = service.pay(1L, "tok_visa");

        assertTrue(paid.isPaid());
        assertEquals(List.of(amount), charged);
    }

    @Test
    void servicesDependOnlyOnDomainPorts() {
        assertTrue(LoanService.class.getDeclaredFields().length <= 4,
            "LoanService must have at most 4 field dependencies");

        List<Class<?>> services = List.of(
            MemberService.class,
            LoanService.class,
            FineService.class,
            NotificationService.class
        );

        for (Class<?> serviceClass : services) {
            for (Field field : serviceClass.getDeclaredFields()) {
                String typeName = field.getType().getName();
                assertFalse(typeName.contains("JavaMailSender"),
                    serviceClass.getSimpleName() + " must not depend on JavaMailSender");
                assertFalse(typeName.contains("StripeClient"),
                    serviceClass.getSimpleName() + " must not depend on StripeClient");
                assertFalse(typeName.equals("java.time.Clock"),
                    serviceClass.getSimpleName() + " must not hold a Clock field");
                assertFalse(typeName.startsWith("edu.itc.library.repository."),
                    serviceClass.getSimpleName() + " must not depend on repository adapters");
                assertFalse(typeName.startsWith("edu.itc.library.infrastructure."),
                    serviceClass.getSimpleName() + " must not depend on infrastructure adapters");
                assertFalse(typeName.startsWith("edu.itc.library.web."),
                    serviceClass.getSimpleName() + " must not depend on web DTOs");
            }
        }
    }
}
