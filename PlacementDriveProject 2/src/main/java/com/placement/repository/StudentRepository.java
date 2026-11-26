package com.placement.repository;

import com.placement.model.Student;
import java.util.List;

public interface StudentRepository {
    void save(Student student) throws Exception;
    List<Student> findAll() throws Exception;
}
