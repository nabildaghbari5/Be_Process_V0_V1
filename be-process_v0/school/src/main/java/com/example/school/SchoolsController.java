package com.example.school;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("api/v1/schools")
@RequiredArgsConstructor
public class SchoolsController {

 private final SchoolsService schoolsService ;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void save(@RequestBody Schools schools) {
      schoolsService.save(schools);
    }

    @GetMapping
    @ResponseStatus(HttpStatus.ACCEPTED)
    public List<Schools> findAllSchools() {
    return  schoolsService.findAllSchools();
    }

   @GetMapping("with-students/{school-id}")
   @ResponseStatus(HttpStatus.ACCEPTED)
   public FullSchoolResponse findAllSchoolsId(
      @PathVariable("school-id") Integer  schoolId
   ) {

       return  schoolsService.findAllWithScoolId(schoolId);
   }
}
