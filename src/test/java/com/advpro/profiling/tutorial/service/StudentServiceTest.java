package com.advpro.profiling.tutorial.service;

import com.advpro.profiling.tutorial.model.Course;
import com.advpro.profiling.tutorial.model.Student;
import com.advpro.profiling.tutorial.model.StudentCourse;
import com.advpro.profiling.tutorial.repository.StudentCourseRepository;
import com.advpro.profiling.tutorial.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentServiceTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private StudentCourseRepository studentCourseRepository;

    @InjectMocks
    private StudentService studentService;

    @Test
    void getAllStudentsWithCoursesUsesSingleRepositoryQuery() {
        Student student = new Student("S1", "Alice", "CS", 3.9);
        Course course = new Course("C1", "AdvProg", "desc");
        StudentCourse studentCourse = new StudentCourse(student, course);
        List<StudentCourse> expected = List.of(studentCourse);

        when(studentCourseRepository.findAllWithStudentAndCourse()).thenReturn(expected);

        List<StudentCourse> actual = studentService.getAllStudentsWithCourses();

        assertEquals(expected, actual);
        verify(studentCourseRepository).findAllWithStudentAndCourse();
    }

    @Test
    void findStudentWithHighestGpaDelegatesToRepositoryOrdering() {
        Student topStudent = new Student("S2", "Bob", "Math", 4.0);
        Optional<Student> expected = Optional.of(topStudent);

        when(studentRepository.findTopByOrderByGpaDesc()).thenReturn(expected);

        Optional<Student> actual = studentService.findStudentWithHighestGpa();

        assertSame(expected, actual);
        verify(studentRepository).findTopByOrderByGpaDesc();
    }

    @Test
    void joinStudentNamesUsesProjectedNames() {
        when(studentRepository.findAllNames()).thenReturn(List.of("Alice", "Bob", "Charlie"));

        String actual = studentService.joinStudentNames();

        assertEquals("Alice, Bob, Charlie", actual);
        verify(studentRepository).findAllNames();
    }

    @Test
    void joinStudentNamesReturnsEmptyStringForNoStudents() {
        when(studentRepository.findAllNames()).thenReturn(List.of());

        String actual = studentService.joinStudentNames();

        assertTrue(actual.isEmpty());
        verify(studentRepository).findAllNames();
    }
}
