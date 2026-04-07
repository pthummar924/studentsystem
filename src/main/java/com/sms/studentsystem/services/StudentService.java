package com.sms.studentsystem.services;

import com.sms.studentsystem.dto.StudentDTO;
import com.sms.studentsystem.model.Students;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface StudentService {
    boolean existsByEmailIgnoreCase(String email);

    void createStudent(StudentDTO studentDTO);

    Page<Students> findByActiveTrue(Pageable pageable);

    Page<StudentDTO> getStudents(int page, int size);

    StudentDTO getStudentById(Long studentId);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    void updateStudent(Long id, StudentDTO studentDTO);

    List<StudentDTO> getAllStudents();
}
