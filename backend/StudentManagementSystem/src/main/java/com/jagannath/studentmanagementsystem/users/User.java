package com.jagannath.studentmanagementsystem.users;

import com.jagannath.studentmanagementsystem.enums.Role;
import com.jagannath.studentmanagementsystem.faculty.Faculty;
import com.jagannath.studentmanagementsystem.students.Student;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;


@Entity
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Username is required")
    @Column(nullable = false, unique = true)
    private String username;

    @NotBlank
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    @Column(nullable = false)
    private Boolean enabled = true;

    @OneToOne(mappedBy = "user", fetch = FetchType.LAZY)
    private Faculty faculty;

    @OneToOne(mappedBy = "user", fetch = FetchType.LAZY)
    private Student student;

    public User() {
    }

    public User(Long id, String username, String password, Role role, Boolean enabled) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.role = role;
        this.enabled = enabled;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public @NotBlank String getUsername() {
        return username;
    }

    public void setUsername(@NotBlank String username) {
        this.username = username;
    }

    public @NotBlank String getPassword() {
        return password;
    }

    public void setPassword(@NotBlank String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }
}
