package edu.itc.library.domain;

import jakarta.persistence.Entity;
import java.util.UUID;

@Entity
public class Student extends Member {

    private String studentNo;
    private String programme;

    protected Student() {
        // Required by JPA
    }

    public Student(UUID id, String name,
                   Email email, String studentNo) {

        super(id, name, email);
        this.studentNo = studentNo;
    }

    public Student(UUID id, String name,
                   Email email, String phoneNumber,
                   String studentNo, String programme) {

        super(id, name, email, phoneNumber);
        this.studentNo = studentNo;
        this.programme = programme;
    }

    public Student(UUID id, String name,
                   Email email, String phoneNumber,
                   String studentNo, String programme,
                   ContactPreference contactPreference) {

        super(id, name, email, phoneNumber, contactPreference);
        this.studentNo = studentNo;
        this.programme = programme;
    }

    @Override
    public int maxLoans() {
        return 5;
    }

    @Override
    public int loanPeriodDays() {
        return 14;
    }

    public String getStudentNo() {
        return studentNo;
    }

    public String getProgramme() {
        return programme;
    }
}