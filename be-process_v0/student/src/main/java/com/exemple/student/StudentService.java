package com.exemple.student;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentService {
    private final StudentRepository studentRepository;

    public void save(Student student) {
        studentRepository.save(student);
    }

    public List<Student> findAllStudents() {
       return studentRepository.findAll();
    }


    public List<Student> findAllStudentBySchoolId(Integer schoolId) {

       return studentRepository.findAllBySchoolId(schoolId);
    }
}
