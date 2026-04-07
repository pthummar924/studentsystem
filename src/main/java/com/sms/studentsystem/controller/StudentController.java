package com.sms.studentsystem.controller;

import com.sms.studentsystem.dto.StudentDTO;
import com.sms.studentsystem.services.impl.StudentServiceImpl;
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
@RequestMapping("/student")
public class StudentController {

    private static final Logger log = LoggerFactory.getLogger(StudentController.class);

    StudentServiceImpl studentService;

    public StudentController(StudentServiceImpl studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/new")
    public String showCreateCourses(Model model) {
        log.info("Get /student/new - showing create student page.");
        StudentDTO studentDTO = new StudentDTO();
        model.addAttribute("studentDto", studentDTO);
        return "add-student";
    }

    @GetMapping("/list")
    public String listStudent(@RequestParam(defaultValue = "0")  int page
            , @RequestParam(defaultValue = "3") int  size
            , @RequestParam(value = "message", required = false) String message, Model model) {

        log.info("Get /student/list - showing student list page.");
        Page<StudentDTO> students = studentService.getStudents(page, size);
        model.addAttribute("students", students);
        model.addAttribute("message", message);
        return "students";
    }

    @GetMapping("/details/{id}")
    public String viewStudent(@PathVariable Long id, Model model) {
        model.addAttribute("viewStudent",  studentService.getStudentById(id));
        return "view-student";
    }

    @GetMapping("/edit/{id}")
    public String editStudent(@PathVariable Long id, Model model) {
        StudentDTO students = studentService.getStudentById(id);
        model.addAttribute("studentsDto", students);
        return "edit-student";
    }

    @PostMapping("/save")
    public String addStudent(@Valid @ModelAttribute("studentDto")  StudentDTO studentDTO
            , BindingResult bindingResult
            , Model model, RedirectAttributes redirectAttributes) {

        log.info("Post /save/ - create student request received.");

        if (bindingResult.hasErrors()) {
            return "add-student";
        }

        if (studentService.existsByEmailIgnoreCase(studentDTO.getEmail())) {
            log.error("post/save - email must be unique");

            bindingResult.rejectValue("email", null, "error.email must be unique");
            return "add-student";
        }

        studentService.createStudent(studentDTO);
        redirectAttributes.addAttribute("message", "Student has been created");

        log.info("Post /course/ - create student successfully created.");
        return "redirect:/student/list";
    }

    // pending error solved
    @PostMapping("/{id}/update")
    public String updateStudent(@PathVariable Long id
            , @Valid @ModelAttribute("studentsDto")  StudentDTO studentDTO
            , BindingResult bindingResult, Model model
            , RedirectAttributes redirectAttributes) {

        log.info("Post /update/ - update student request received {}", id);

        if (bindingResult.hasErrors()) {
            log.error("Post /update - page return due to validation errors");
            return "edit-student";
        }

        if (studentService.existsByEmailIgnoreCaseAndIdNot(studentDTO.getEmail(), id)) {
            log.error("Post /update - email must be unique");

            bindingResult.rejectValue("email", null, "error.email must be unique");
            return "edit-student";
        }

        studentService.updateStudent(id, studentDTO);
        redirectAttributes.addAttribute("message", "Student has been updated");
        return "redirect:/student/list";
    }
}
