package com.sms.studentsystem.repository;

import com.sms.studentsystem.model.Students;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Students, Long> {
    boolean existsByEmailIgnoreCase(String email);

    Page<Students> findByActiveTrue(Pageable pageable);

    // select case when count(*) > 0 then true else false end from students as s where s.email = :email and s.id <> :id;
    boolean existsByEmailIgnoreCaseAndIdNot(String code, Long id);

    List<Students> findByActiveTrue();

    @EntityGraph(attributePaths = {"enrollments", "enrollments.course"})
    @Query(value = """
            select distinct s from Students s join s.enrollments e
        """, countQuery = """
            select count(distinct s) from Students s join s.enrollments e
        """)
    Page<Students> findEnrolledStudent(Pageable pageable);

    @Query("""
    select s from Students s join fetch s.enrollments
         e join fetch e.course c where s.id = :id
    """)
    Optional<Students> findEnrolledStudentCourseDetails(@Param("id") Long id);
}
