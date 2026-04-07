package com.sms.studentsystem.controller;

import com.sms.studentsystem.dto.EnrollmentDTO;
import com.sms.studentsystem.dto.EnrollmentSummaryDTO;
import com.sms.studentsystem.services.CourseService;
import com.sms.studentsystem.services.StudentService;
import com.sms.studentsystem.services.impl.EnrollmentServiceImpl;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/enrollment")
public class EnrollmentController {

    private static final Logger log = LoggerFactory.getLogger(EnrollmentController.class);

    CourseService courseService;
    StudentService studentService;
    EnrollmentServiceImpl enrollmentService;

    public EnrollmentController(CourseService courseService,
                                StudentService studentService,
                                EnrollmentServiceImpl enrollmentService) {
        this.courseService = courseService;
        this.studentService = studentService;
        this.enrollmentService = enrollmentService;
    }

    @GetMapping("/showEnroll")
    public String showEnroll(Model model) {
        log.info("Get /enrollment/showEnroll - showing enrollment page.");

        model.addAttribute("enrollmentDto", new EnrollmentDTO());
        model.addAttribute("courseList", courseService.getAllCourse());
        model.addAttribute("studentList", studentService.getAllStudents());
        return "enroll-course";
    }

    @GetMapping("/enrollmentList")
    public String enrollmentList(@RequestParam(defaultValue = "0")  int page
            , @RequestParam(defaultValue = "3") int  size
            , @RequestParam(value = "message", required = false) String message, Model model) {

        log.info("Get /enrollmentList - showing enrolled student list page.");

        Page<EnrollmentSummaryDTO> students = enrollmentService.getEnrolledStudents(page, size);
        model.addAttribute("students", students);
        model.addAttribute("message", message);
        return "enrolled-students";
    }

    @PostMapping("/enrollCourse")
    public String addCourse(@Valid @ModelAttribute("enrollmentDto") EnrollmentDTO enrollmentDTO
            , BindingResult bindingResult, Model model
            , RedirectAttributes redirectAttributes) {

        log.info("Post /enrollment/enrollCourse - enrollment request received.");

        if (bindingResult.hasErrors()) {
            model.addAttribute("courseList", courseService.getAllCourse());
            model.addAttribute("studentList", studentService.getAllStudents());
            return "enroll-course";
        }

        enrollmentService.enrollStudentToCourses(enrollmentDTO);
        redirectAttributes.addAttribute("message", "Enrollment has been created");

        log.info("Post /enrollment/enrollCourse - create course successfully created.");
        return "redirect:/enrollment/enrollmentList";
    }

    @GetMapping("/getStudentEnrollmentDetails/{id}")
    public String getStudentEnrollmentDetails(@PathVariable Long id, Model model
            , @RequestParam(defaultValue = "enrollments") String source) {
        EnrollmentSummaryDTO enrollmentSummaryDTO = enrollmentService
                .findEnrolledStudentCourseDetails(id);
        model.addAttribute("enrollmentSummaryDTO", enrollmentSummaryDTO);
        model.addAttribute("source", source);
        return "enrollment-details";
    }

}
