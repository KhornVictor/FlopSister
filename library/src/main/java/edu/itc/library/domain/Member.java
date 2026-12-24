package edu.itc.library.domain;

public abstract class Member {

    private Long memberId;
    private String name;
    private String email;
    private String phoneNumber;

    public Member(Long memberId, String name, String email, String phoneNumber) {
        this.memberId = memberId;
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
    }

    public abstract int maxLoans();

    public abstract int loanPeriodDays();

    public boolean canBorrow(int currentLoans) {
        return currentLoans < maxLoans();
    }

    public Long getMemberId() {
        return memberId;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }
}
