package com.sms.studentsystem.controller;

import com.sms.studentsystem.dto.CourseDTO;
import com.sms.studentsystem.model.Courses;
import com.sms.studentsystem.services.impl.CourseServiceImpl;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/course")
public class CourseController {

    private static final Logger log = LoggerFactory.getLogger(CourseController.class);

    CourseServiceImpl courseService;

    public CourseController(CourseServiceImpl courseService) {
        this.courseService = courseService;
    }

    @GetMapping("/new")
    public String showCreateCourses(Model model) {
        log.info("Get /course/new - showing create course page.");
        CourseDTO courseDTO = new CourseDTO();
        model.addAttribute("courseDto", courseDTO);
        return "add-course";
    }

    @GetMapping("/list")
    public ModelAndView listCourse(@RequestParam(defaultValue = "0") int page
            , @RequestParam(defaultValue = "3") int size
            , @RequestParam(value = "message", required = false) String message) {

        log.info("Get /course/list - showing course list page.");
        ModelAndView modelAndView = new ModelAndView();
        Page<CourseDTO> courses = courseService.getCourses(page, size);
        modelAndView.addObject("courses", courses);
        modelAndView.addObject("message", message);
        modelAndView.setViewName("courses");
        return modelAndView;
    }

    @GetMapping("/details/{id}")
    public String viewCourse(@PathVariable Long id, Model model) {
        model.addAttribute("viewCourse"
                , courseService.getCourseById(id));
        return "view-course";
    }

    // pending task ...
    @GetMapping("/{id}")
    public String editCourse(@PathVariable Long id, Model model) {
        Courses course = courseService.getCourseById(id);
        model.addAttribute("courseEdt", course);
        return "edit-course";
    }

    @PostMapping("/save")
    public String addCourse(@Valid @ModelAttribute("courseDto") CourseDTO courseDTO
            , BindingResult bindingResult, Model model
            , RedirectAttributes redirectAttributes) {
                
        log.info("Post /course/ - create course request received.");

        if (bindingResult.hasErrors()) {
            log.error("Post /course/ - page return due to validation errors.");
            return "add-course";
        }

        if (courseService.existsByCourseCode(courseDTO.getCourseCode())) {
            log.error("Post /course/ - code must be unique.");
            bindingResult.rejectValue("courseCode", null,
                    "error.course code already.exists");
            return "add-course";
        }

        courseService.createCourse(courseDTO);
        redirectAttributes.addAttribute("message", "Course has been created");

        log.info("Post /course/ - create course successfully created.");
        return "redirect:/course/list";
    }
}
