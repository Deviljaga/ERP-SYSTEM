package com.jagannath.studentmanagementsystem.security;

import com.jagannath.studentmanagementsystem.enums.Role;
import com.jagannath.studentmanagementsystem.students.Student;
import com.jagannath.studentmanagementsystem.students.StudentRepository;
import com.jagannath.studentmanagementsystem.users.User;
import com.jagannath.studentmanagementsystem.users.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;
    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;


    public String login(String username,String password){
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username,password)
        );

        return tokenService.create(authentication);
    }


    @Transactional
    public void register(RegisterRequestDto dto) {

        // Check username
        if (userRepository.existsByUsername(dto.username())) {
            throw new IllegalArgumentException(
                    "Username already exists"
            );
        }

        // Find existing student using registration number and email
        Student student =
                studentRepository.findByRegdnoIgnoreCaseAndEmailIgnoreCase(
                        dto.regdno(),
                        dto.email()
                );

        if (student == null) {
            throw new IllegalArgumentException(
                    "Invalid registration number or email"
            );
        }

        // Check whether student already has an account
        if (student.getUser() != null) {
            throw new IllegalArgumentException(
                    "Student account already exists"
            );
        }

        // Create User
        User user = new User();

        user.setUsername(dto.username());
        user.setPassword(
                passwordEncoder.encode(dto.password())
        );
        user.setRole(Role.STUDENT);
        user.setEnabled(true);

        userRepository.save(user);

        // Link User with existing Student
        student.setUser(user);
        student.setRole(Role.STUDENT);

        studentRepository.save(student);
    }
}
