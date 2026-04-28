package com.advpro.profiling.tutorial.repository;

import com.advpro.profiling.tutorial.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * @author muhammad.khadafi
 */
@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    @Query(value = "select * from students order by gpa desc limit 1", nativeQuery = true)
    Optional<Student> findTopByOrderByGpaDesc();

    @Query("select s.name from Student s")
    List<String> findAllNames();
}
