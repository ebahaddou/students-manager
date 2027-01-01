package com.vinsguru.students.mapper;

import com.vinsguru.students.dto.StudentRequest;
import com.vinsguru.students.dto.StudentResponse;
import com.vinsguru.students.entity.Student;

public final class StudentMapper {

    private StudentMapper() {
    }

    public static Student toEntity(StudentRequest request) {
        return new Student(request.name().trim(), request.age(), request.studentClass().trim());
    }

    public static void update(Student student, StudentRequest request) {
        student.setName(request.name().trim());
        student.setAge(request.age());
        student.setStudentClass(request.studentClass().trim());
    }

    public static StudentResponse toResponse(Student student) {
        return new StudentResponse(student.getId(), student.getName(), student.getAge(), student.getStudentClass());
    }
}
