
package com.library;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StudentRepository extends JpaRepository<Student, String> {

    // Search students by name
    List<Student> findByStudentNameContainingIgnoreCase(String studentName);

    // Search students by ID
    List<Student> findByStudentIdContainingIgnoreCase(String studentId);

}
