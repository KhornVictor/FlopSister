package edu.itc.library.domain;

import jakarta.persistence.Entity;
import java.util.UUID;

@Entity
public class Staff extends Member {

    private String department;

    protected Staff() {
        // Required by JPA
    }

    public Staff(UUID id, String name,
                 Email email, String department) {

        super(id, name, email);
        this.department = department;
    }

    public Staff(UUID id, String name,
                 Email email, String phoneNumber,
                 String department) {

        super(id, name, email, phoneNumber);
        this.department = department;
    }

    public Staff(UUID id, String name,
                 Email email, String phoneNumber,
                 String department,
                 ContactPreference contactPreference) {

        super(id, name, email, phoneNumber, contactPreference);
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