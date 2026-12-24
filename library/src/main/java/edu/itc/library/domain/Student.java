package edu.itc.library.domain;

public class Student extends Member {

    private String studentNo;
    private String programme;

    public Student(Long memberId, String name, String email,
                   String phoneNumber, String studentNo, String programme) {
        super(memberId, name, email, phoneNumber);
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
