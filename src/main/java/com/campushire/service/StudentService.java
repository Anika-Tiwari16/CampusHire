
package com.campushire.service;

import com.campushire.entity.Student;
import com.campushire.repository.StudentRepository;

import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    public StudentService(StudentRepository studentRepository,
                          PasswordEncoder passwordEncoder) {
        this.studentRepository = studentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Register and save a student with an encrypted password
    public Student saveStudent(Student student) {

        String encryptedPassword =
                passwordEncoder.encode(student.getPasswordHash());

        student.setPasswordHash(encryptedPassword);

        return studentRepository.save(student);
    }

    // Retrieve all students
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    // Find a student using ID
    public Optional<Student> getStudentById(Long id) {
        return studentRepository.findById(id);
    }

    // Check whether a student email already exists
    public boolean studentExistsByEmail(String email) {
        return studentRepository.existsByEmail(email);
    }

    // Verify student login credentials
    public Optional<Student> loginStudent(String email, String password) {

        Optional<Student> student =
                studentRepository.findByEmail(email);

        if (student.isPresent() &&
            passwordEncoder.matches(
                password,
                student.get().getPasswordHash())) {

            return student;
        }

        return Optional.empty();
    }
}
