package com.library.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "LIBRARIANS")
public class Librarian {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // works with Oracle trigger + sequence
    @Column(name = "LIBRARIAN_ID")
    private Long id;

    @Column(name = "NAME", nullable = false, length = 100)
    private String name;

    @Column(name = "EMAIL", nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "PASSWORD", nullable = false, length = 100)
    private String password;

    public Librarian() {}

    public Librarian(String name, String email, String password) {
        this.name = name;
        this.email = email;
        this.password = password;
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    @Override
    public String toString() {
        return "Librarian { " +
                "id=" + id +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                " }";
    }
}
