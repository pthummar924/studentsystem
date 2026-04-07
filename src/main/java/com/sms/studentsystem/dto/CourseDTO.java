package com.sms.studentsystem.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public class CourseDTO {

    private Long id;

    @Pattern(regexp = "^[A-Z a-z]+$", message = "Only letters allowed")
    @NotBlank(message = "Course name is required.")
    @Size(max = 150, message = "Max of 150 characters allowed")
    private String courseName;

    @NotBlank(message = "Course code is required.")
    private String courseCode;

    @NotBlank(message = "Course duration is required.")
    private String duration;

    @NotNull(message = "Course fee is required.")
    private BigDecimal fee;

    @NotBlank(message = "Description is required")
    @Size(max = 500, message = "Max 500 characters allowed")
    private String description;

    private boolean active;

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getCourseCode() {
        return courseCode;
    }

    public void setCourseCode(String courseCode) {
        this.courseCode = courseCode;
    }

    public String getDuration() {
        return duration;
    }

    public void setDuration(String duration) {
        this.duration = duration;
    }

    public BigDecimal getFee() {
        return fee;
    }

    public void setFee(BigDecimal fee) {
        this.fee = fee;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
