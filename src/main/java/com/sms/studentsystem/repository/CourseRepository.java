package com.sms.studentsystem.repository;

import com.sms.studentsystem.model.Courses;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Courses, Long> {

    // select count(c) from Courses as c where c.code = code;
    boolean existsByCourseCodeIgnoreCase(String code);

    // select * from courses as c where c.active = true limit 10;
    Page<Courses> findByActiveTrue(Pageable pageable);

    // select * from courses as c where active = true order by c.courseName ASC;
    List<Courses> findByActiveTrue(Sort sort);
}
