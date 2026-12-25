package edu.itc.library.domain;

import jakarta.persistence.*;

@Entity
public class Librarian {

    @Id
    private Long employeeId;

    private String name;

    @Embedded
    @AttributeOverride(
        name = "value",
        column = @Column(name = "email")
    )
    private Email email;

    protected Librarian() {
        // Required by JPA
    }

    public Librarian(Long employeeId, String name,
                     Email email) {

        this.employeeId = employeeId;
        this.name = name;
        this.email = email;
    }
}