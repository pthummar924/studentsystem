package com.sms.studentsystem.services.impl;

import com.sms.studentsystem.dto.CourseDTO;
import com.sms.studentsystem.dto.EnrollmentDTO;
import com.sms.studentsystem.dto.EnrollmentSummaryDTO;
import com.sms.studentsystem.model.Courses;
import com.sms.studentsystem.model.Enrollment;
import com.sms.studentsystem.model.Students;
import com.sms.studentsystem.repository.CourseRepository;
import com.sms.studentsystem.repository.EnrollmentRepository;
import com.sms.studentsystem.repository.StudentRepository;
import com.sms.studentsystem.services.EnrollmentService;
import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Service
public class EnrollmentServiceImpl implements EnrollmentService {

    private static final Logger log = LoggerFactory.getLogger(EnrollmentServiceImpl.class);

    EnrollmentRepository enrollmentRepository;
    StudentRepository studentRepository;
    CourseRepository  courseRepository;
    ModelMapper modelMapper;

    public EnrollmentServiceImpl(EnrollmentRepository enrollmentRepository,
                                 StudentRepository studentRepository,
                                 CourseRepository courseRepository,
                                 ModelMapper modelMapper) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public void enrollStudentToCourses(EnrollmentDTO enrollmentDTO) {
        log.info("request for enrollStudentToCourses");

        Students students = studentRepository.findById(enrollmentDTO.getStudentId())
                .orElseThrow(() -> new RuntimeException("Student not found"));

        for (Long courseId : enrollmentDTO.getCourseIds()) {
            Courses courses = courseRepository.findById(courseId)
                    .orElseThrow(() -> new RuntimeException("Course not found"));

            if (enrollmentRepository.existsByStudentIdAndCourseId(enrollmentDTO.getStudentId(),
                    courseId)) {
                continue;
            }
            Enrollment enrollment = new Enrollment();
            enrollment.setStudent(students);
            enrollment.setCourse(courses);

            students.getEnrollments().add(enrollment);
            courses.getEnrollments().add(enrollment);

            enrollmentRepository.save(enrollment);
        }
    }

    @Override
    public Page<EnrollmentSummaryDTO> getEnrolledStudents(int page, int size) {
        log.info("list of enrolled student from: {}", page);

        PageRequest pageRequest = PageRequest.of(page, size
                , Sort.by(Sort.Direction.DESC, "id"));
        return studentRepository.findEnrolledStudent(pageRequest)
                .map(student -> {
                    EnrollmentSummaryDTO enrollmentSummaryDTO = new EnrollmentSummaryDTO();
                    enrollmentSummaryDTO.setStudentId(student.getId());
                    enrollmentSummaryDTO.setStudentName(student.getFirstName() + " " + student.getLastName());
                    enrollmentSummaryDTO.setEmail(student.getEmail());

                    enrollmentSummaryDTO.setCourseCount(student.getEnrollments().size());
                    BigDecimal totalFee = student.getEnrollments().stream()
                            .map(enrollment -> enrollment.getCourse().getFee())
                            .filter(Objects::nonNull)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    enrollmentSummaryDTO.setTotalFee(totalFee);
                    return enrollmentSummaryDTO;
                });
    }

    @Override
    public EnrollmentSummaryDTO findEnrolledStudentCourseDetails(Long studentId) {
        return studentRepository.findEnrolledStudentCourseDetails(studentId)
                .map(student -> {
                    EnrollmentSummaryDTO enrollmentSummaryDTO = new EnrollmentSummaryDTO();
                    enrollmentSummaryDTO.setStudentId(student.getId());
                    enrollmentSummaryDTO.setStudentName(student.getFirstName() + " " + student.getLastName());
                    enrollmentSummaryDTO.setEmail(student.getEmail());

                    enrollmentSummaryDTO.setCourseCount(student.getEnrollments().size());
                    BigDecimal totalFee = student.getEnrollments().stream()
                            .map(enrollment -> enrollment.getCourse().getFee())
                            .filter(Objects::nonNull)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    enrollmentSummaryDTO.setTotalFee(totalFee);

                    List<CourseDTO> courseList = student.getEnrollments().stream()
                            .map(Enrollment::getCourse)
                            .map(course -> modelMapper.map(course, CourseDTO.class))
                            .toList();

                    enrollmentSummaryDTO.setCourseList(courseList);

                    return enrollmentSummaryDTO;
                })
                .orElseThrow(() -> new RuntimeException("Student not found"));
    }

    @Override
    public List<EnrollmentSummaryDTO> getRecentlyEnrolledStudents() {
        log.info("list of recently enrolled student from");

        PageRequest pageRequest = PageRequest.of(0, 5
                , Sort.by(Sort.Direction.DESC, "id"));
        return studentRepository.findEnrolledStudent(pageRequest)
                .map(student -> {
                    EnrollmentSummaryDTO enrollmentSummaryDTO = new EnrollmentSummaryDTO();
                    enrollmentSummaryDTO.setStudentId(student.getId());
                    enrollmentSummaryDTO.setStudentName(student.getFirstName() + " " + student.getLastName());
                    enrollmentSummaryDTO.setEmail(student.getEmail());

                    enrollmentSummaryDTO.setCourseCount(student.getEnrollments().size());
                    BigDecimal totalFee = student.getEnrollments().stream()
                            .map(enrollment -> enrollment.getCourse().getFee())
                            .filter(Objects::nonNull)
                            .reduce(BigDecimal.ZERO, BigDecimal::add);
                    enrollmentSummaryDTO.setTotalFee(totalFee);
                    return enrollmentSummaryDTO;
                })
                .getContent();
    }
}
