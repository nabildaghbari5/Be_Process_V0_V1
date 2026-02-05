package com.example.school.client;

import com.example.school.Student;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

/**
 * cette annotation feignClient il sera chargé  d'établir une communication et
    de faire un appel HTTP vers notre Api vers notre Api distante ou notre Api
  */
@FeignClient(name="student-service" , url ="${application.config.students-url}")
public interface StudentClient {
    @GetMapping("/school/{school-id}")
    List<Student> findAllStudents(@PathVariable("school-id") Integer schoolId);
}
