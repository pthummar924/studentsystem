package com.sms.studentsystem.services.impl;

import com.sms.studentsystem.dto.CourseDTO;
import com.sms.studentsystem.model.Courses;
import com.sms.studentsystem.repository.CourseRepository;
import com.sms.studentsystem.services.CourseService;

import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class CourseServiceImpl implements CourseService {

    private static final Logger log = LoggerFactory.getLogger(CourseServiceImpl.class);

    CourseRepository courseRepository;
    ModelMapper mapper;

    public CourseServiceImpl(CourseRepository courseRepository, ModelMapper mapper) {
        this.courseRepository = courseRepository;
        this.mapper = mapper;
    }

    @Override
    public void createCourse(CourseDTO courseDTO) {
        log.info("creating course with code: {}", courseDTO.getCourseCode());
        Courses courses = mapper.map(courseDTO, Courses.class);
        courseRepository.save(courses);
        mapper.map(courses, CourseDTO.class);
    }

    @Override
    public boolean existsByCourseCode(String code) {
        log.info("checking if code is exists {}:", code);
        return courseRepository.existsByCourseCodeIgnoreCase(code);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<CourseDTO> getCourses(int page, int size) {
        log.info("list of course from: {}", page);

        PageRequest pageRequest = PageRequest.of(page, size,  Sort.by(Sort.Direction.DESC, "id"));
        return courseRepository.findByActiveTrue(pageRequest)
                .map(course -> mapper.map(course, CourseDTO.class));
    }

    @Override
    @Transactional(readOnly = true)
    public Courses getCourseById(Long id) {
        return courseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("No course found"));
    }

    @Override
    public List<CourseDTO> getAllCourse() {
        return courseRepository.findByActiveTrue(Sort.by("courseName"))
                .stream().map(course -> mapper.map(course, CourseDTO.class))
                .collect(Collectors.toList());
    }
}
