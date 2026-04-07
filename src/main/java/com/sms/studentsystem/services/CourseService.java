package com.sms.studentsystem.services;

import com.sms.studentsystem.dto.CourseDTO;
import com.sms.studentsystem.model.Courses;
import org.springframework.data.domain.Page;

import java.util.List;

public interface CourseService {

    void createCourse(CourseDTO courseDTO);

    boolean existsByCourseCode(String code);

    Page<CourseDTO> getCourses(int page, int size);

    Courses getCourseById(Long id);

    List<CourseDTO> getAllCourse();
}
