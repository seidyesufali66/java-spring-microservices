package net_javaguides.springboot.controller;
import net_javaguides.springboot.Beans.Student;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@Controller
@ResponseBody
public class HelloWorldController {
    @GetMapping("/hello")
    public String helloWorld() {
        return "hello world We are doing greate";
    }

    @GetMapping("student")
    public ResponseEntity<Student> getStudent() {
        Student student = new Student(
                224,
                "seid",
                "yesuf"

        );
        return new ResponseEntity<>(student, HttpStatus.OK);
    }

    @GetMapping("students")
    public ResponseEntity<List<Student>> getStudents() {
        List<Student> students = new ArrayList<>();
        students.add(new Student(224, "seid", "yesuf"));
        students.add(new Student(225, "obo", "ali"));
        students.add(new Student(226, "ss", "yesudsfff"));
        return new ResponseEntity<>(students, HttpStatus.OK);
    }

    @GetMapping("student/{id}")
    public ResponseEntity<Student> getStudentPathVaible(@PathVariable int id) {
        return new ResponseEntity<>(new Student (id, "seid", "yesuf"),HttpStatus.OK);
    }

    @GetMapping("student/quary")
    public Student getStudentRequstParam(@RequestParam int id) {
        return new Student(id, "seid", "yesuf");
    }

    @PostMapping("students/create")
    public ResponseEntity<Student> createStudent(@RequestBody Student student) {
        System.out.println(student.getId());
        System.out.println(student.getFname());
        System.out.println(student.getLname());
        return ResponseEntity.ok(student);
    }
    @PutMapping("/students/{id}/update")
    public Student updateStudent(
            @PathVariable Integer id,
            @RequestBody Student student
           ) {
        student.setId(id);
        System.out.println(student.getId());
        System.out.println(student.getFname());
        System.out.println(student.getLname());

        return student;
    }
}
