package com.exemple.student;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/students")
@RequiredArgsConstructor
@Slf4j
public class StudentController {

 private final StudentService studentService ;

    @PostMapping("saving")

    public void save(@RequestBody Student student) {
      studentService.save(student);
    }

    @GetMapping("")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public List<Student> findAllStudent() {

       return  studentService.findAllStudents();
    }
    @GetMapping("/school/{school-id}")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public List<Student> findAllStudentBySchoolId(
    @PathVariable("school-id")  Integer schoolId
    ) {
        return  studentService.findAllStudentBySchoolId(schoolId);
    }
}
