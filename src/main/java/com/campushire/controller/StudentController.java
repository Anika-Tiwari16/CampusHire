
package com.campushire.controller;

import com.campushire.dto.StudentRegistrationRequest;
import com.campushire.dto.StudentRegistrationResponse;
import com.campushire.dto.StudentLoginRequest;
import com.campushire.dto.StudentLoginResponse;

import com.campushire.entity.Student;
import com.campushire.service.StudentService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/students")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    // Student Registration API
    @PostMapping("/register")
    public ResponseEntity<StudentRegistrationResponse> registerStudent(
            @Valid @RequestBody StudentRegistrationRequest request) {

        if (studentService.studentExistsByEmail(request.getEmail())) {

            StudentRegistrationResponse response =
                    new StudentRegistrationResponse(
                            null,
                            request.getFullName(),
                            request.getEmail(),
                            "Email is already registered!"
                    );

            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        Student student = new Student();

        student.setFullName(request.getFullName());
        student.setEmail(request.getEmail());
        student.setPasswordHash(request.getPassword());
        student.setPhone(request.getPhone());
        student.setCollege(request.getCollege());
        student.setBranch(request.getBranch());
        student.setGraduationYear(request.getGraduationYear());

        Student savedStudent = studentService.saveStudent(student);

        StudentRegistrationResponse response =
                new StudentRegistrationResponse(
                        savedStudent.getId(),
                        savedStudent.getFullName(),
                        savedStudent.getEmail(),
                        "Registration successful!"
                );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Student Login API
    @PostMapping("/login")
    public ResponseEntity<StudentLoginResponse> loginStudent(
            @Valid @RequestBody StudentLoginRequest request) {

        Optional<Student> student =
                studentService.loginStudent(
                        request.getEmail(),
                        request.getPassword()
                );

        if (student.isPresent()) {

            Student loggedInStudent = student.get();

            StudentLoginResponse response =
                    new StudentLoginResponse(
                            loggedInStudent.getId(),
                            loggedInStudent.getFullName(),
                            loggedInStudent.getEmail(),
                            "Login successful!"
                    );

            return ResponseEntity.ok(response);
        }

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                new StudentLoginResponse(
                        null,
                        null,
                        null,
                        "Invalid email or password!"
                )
        );
    }

    // Get Student Profile API
    @GetMapping("/{id}")
    public ResponseEntity<?> getStudentProfile(
            @PathVariable Long id) {

        Optional<Student> student =
                studentService.getStudentById(id);

        if (student.isPresent()) {

            Student foundStudent = student.get();

            // Never expose the stored password hash
            foundStudent.setPasswordHash(null);

            return ResponseEntity.ok(foundStudent);
        }

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Student not found!");
    }
}
