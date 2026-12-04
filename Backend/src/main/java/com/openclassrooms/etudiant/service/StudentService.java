package com.openclassrooms.etudiant.service;

import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Service;

import com.openclassrooms.etudiant.entities.Student;
import com.openclassrooms.etudiant.repository.StudentRepository;
import com.openclassrooms.etudiant.repository.VisiteRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class StudentService {

	private final StudentRepository studentRepository;
	private final VisiteService visiteService;

	public String createStudent(Student student) {
		if (student.getFirstVisit() == null) {
			student.setFirstVisit(new Date());
		}
		studentRepository.save(student);
		return "200";
	}
	
	public List<Student> getAllStudent()
	{
        log.info("Find All Student");
		return studentRepository.findAll();
	}

public void deleteStudent(Long id) {
    Student student = studentRepository.findById(id)
            .orElseThrow(() ->
                    new IllegalArgumentException("Student not found with id: " + id));

    visiteService.deleteAllVisitesByStudent(student);
    studentRepository.delete(student);
}

	public Student getStudentById(Long id) {
		return studentRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Student not found with id: " + id));
	}

	public void updateStudent(Long id, String firstName, String lastName, String section) {
		Student student = studentRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Student not found with id: " + id));
		student.setFirstName(firstName);
		student.setLastName(lastName);
		student.setSection(section);
		studentRepository.save(student);
	}

}