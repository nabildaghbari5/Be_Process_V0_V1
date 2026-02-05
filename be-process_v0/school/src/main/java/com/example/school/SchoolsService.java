package com.example.school;

import com.example.school.client.StudentClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SchoolsService {
    private final SchoolsRepository schoolsRepository;
    private final StudentClient client ;
    public void save(Schools schools) {
        schoolsRepository.save(schools);
    }

    public List<Schools> findAllSchools() {
       return schoolsRepository.findAll();
    }

    public  FullSchoolResponse findAllWithScoolId(Integer schoolId) {
     var school = schoolsRepository.findById(schoolId)
             .orElse(
             Schools.builder()
                     .name("Name not found")
                     .email("Email not found")
                     .build()
               ); 

       var students= client.findAllStudents(schoolId) ; // find all student from the student micro-service
     return FullSchoolResponse.builder()
             .name(school.getName())
             .email(school.getEmail())
             .students(students)
             .build() ;
    }
}
