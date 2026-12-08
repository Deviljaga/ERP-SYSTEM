package com.jagannath.studentmanagementsystem.security;


import com.jagannath.studentmanagementsystem.enums.Role;
import com.jagannath.studentmanagementsystem.faculty.Faculty;
import com.jagannath.studentmanagementsystem.faculty.FacultyRepository;
import com.jagannath.studentmanagementsystem.users.User;
import com.jagannath.studentmanagementsystem.users.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class FacultyAccountService {

    private final FacultyRepository facultyRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public FacultyAccountService(
            FacultyRepository facultyRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.facultyRepository = facultyRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public void createFacultyAccount(
            String empCode,
            String email,
            String username,
            String password) {

        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException(
                    "Username already exists");
        }

        Faculty faculty = facultyRepository
                .findByEmpCodeIgnoreCaseAndEmailIgnoreCase(
                        empCode, email);

        if (faculty == null) {
            throw new IllegalArgumentException(
                    "Invalid employee code or email");
        }

        if (faculty.getUser() != null) {
            throw new IllegalArgumentException(
                    "Faculty account already exists");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(Role.FACULTY);
        user.setEnabled(true);

        userRepository.save(user);

        faculty.setUser(user);
        faculty.setRole(Role.FACULTY);

        facultyRepository.save(faculty);
    }
}

