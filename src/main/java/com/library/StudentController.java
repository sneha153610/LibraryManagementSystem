
package com.library;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;


@Controller
public class StudentController {

    private final StudentRepository studentRepository;

    public StudentController(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    // Display all students
    @GetMapping("/students")
    public String students(Model model) {
        model.addAttribute("students", studentRepository.findAll());
        return "students";
    }

    // Add new student
    @PostMapping("/addStudent")
    public String addStudent(
            @RequestParam("studentId") String studentId,
            @RequestParam("studentName") String studentName,
            @RequestParam("branch") String branch,
            @RequestParam("phone") String phone,
            RedirectAttributes redirectAttributes) {

        Student student = new Student();

        student.setStudentId(studentId);
        student.setStudentName(studentName);
        student.setBranch(branch);
        student.setPhone(phone);

        studentRepository.save(student);

        redirectAttributes.addFlashAttribute(
                "success", "Student added successfully!");

        return "redirect:/students";
    }

    // Delete student
    
@PostMapping("/deleteStudent/{studentId}")
public String deleteStudent(
        @PathVariable String studentId,
        RedirectAttributes redirectAttributes) {

    studentRepository.deleteById(studentId);

    redirectAttributes.addFlashAttribute(
            "success", "Student deleted successfully!");

    return "redirect:/students";
}


    // Display student details for editing
    @GetMapping("/editStudent/{studentId}")
    public String editStudent(@PathVariable String studentId, Model model) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        model.addAttribute("student", student);
        return "edit-student";
    }

    // Update student details
    @PostMapping("/updateStudent")
    public String updateStudent(@ModelAttribute Student student,
                                RedirectAttributes redirectAttributes) {
        studentRepository.save(student);
        redirectAttributes.addFlashAttribute("success", "Student updated successfully!");
        return "redirect:/students";
    }

}
