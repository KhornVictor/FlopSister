package edu.itc.library.domain;

public class Staff extends Member {

    private String department;

    public Staff(Long memberId, String name, String email,
                 String phoneNumber, String department) {
        super(memberId, name, email, phoneNumber);
        this.department = department;
    }

    @Override
    public int maxLoans() {
        return 10;
    }

    @Override
    public int loanPeriodDays() {
        return 30;
    }

    public String getDepartment() {
        return department;
    }
}
