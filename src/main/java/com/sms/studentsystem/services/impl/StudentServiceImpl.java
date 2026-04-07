package com.sms.studentsystem.services.impl;

import com.sms.studentsystem.dto.StudentDTO;
import com.sms.studentsystem.model.Students;
import com.sms.studentsystem.repository.StudentRepository;
import com.sms.studentsystem.services.StudentService;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class StudentServiceImpl implements StudentService {

    private static final Logger log = LoggerFactory.getLogger(StudentServiceImpl.class);

    StudentRepository studentRepository;
    ModelMapper mapper;

    public StudentServiceImpl(StudentRepository studentRepository, ModelMapper mapper) {
        this.studentRepository = studentRepository;
        this.mapper = mapper;
    }

    @Override
    public boolean existsByEmailIgnoreCase(String email) {
        log.info("email from create student");
        return studentRepository.existsByEmailIgnoreCase(email);
    }

    @Override
    public void createStudent(StudentDTO studentDTO) {
        log.info("saving student data");
        Students  students = mapper.map(studentDTO, Students.class);
        Students saved =  studentRepository.save(students);
        mapper.map(saved, StudentDTO.class);
    }

    @Override
    public Page<Students> findByActiveTrue(Pageable pageable) {
        return null;
    }

    @Override
    public Page<StudentDTO> getStudents(int page, int size) {
        log.info("list of student from: {}", page);

        PageRequest pageRequest = PageRequest.of(page, size
                , Sort.by(Sort.Direction.DESC, "id"));
        return studentRepository.findByActiveTrue(pageRequest)
                .map(student -> mapper.map(student, StudentDTO.class));
    }

    @Override
    public StudentDTO getStudentById(Long studentId) {
        Students student = studentRepository.findById(studentId)
                .orElseThrow(()-> new RuntimeException("student not found"));
        return mapper.map(student, StudentDTO.class);
    }

    @Override
    public boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id) {
        log.info("email for create student");
        return studentRepository.existsByEmailIgnoreCaseAndIdNot(email, id);
    }

    @Override
    public void updateStudent(Long id, StudentDTO studentDTO) {
        Students students = studentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No student found"));
        mapper.map(studentDTO, students);
        Students update =  studentRepository.save(students);
        mapper.map(update, StudentDTO.class);
    }

    @Override
    public List<StudentDTO> getAllStudents() {
        return studentRepository.findByActiveTrue()
                .stream().map(student -> mapper.map(student, StudentDTO.class))
                .collect(Collectors.toList());
    }
}
