package ru.hogwarts.school.service;

import jakarta.transaction.Transactional;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import ru.hogwarts.school.NotFoundException;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repository.StudentRepository;

import java.util.*;
import java.util.logging.Logger;
import java.util.stream.Collectors;

@Service
public class StudentService {
    private final Logger logger = LoggerFactory.getLogger(StudentService.class);
    private final StudentRepository studentRepository;
    private long lastId = 0;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    public Student createStudent(Student student) {
        logger.info("Was invoked method for create student");
        logger.debug("Creating student: {}", student);
        return studentRepository.save(student);
    }

    public Student findStudentById(Long id) {
        logger.info("Was invoked method for find student by id: {}", id);
        logger.debug("Searching for student with id: {}", id);
        return studentRepository.findById(id)
                .orElseThrow(() -> {
                    logger.error("There is not student with id = " + id);
                    return new NotFoundException("Student not found");
                });
    }

    public Student update(Student student) {
        return studentRepository.save(student);
    }

    public void deleteStudent(Long id) {
        logger.info("Was invoked method for delete student with id: {}", id);
        if (!studentRepository.existsById(id)) {
            logger.warn("Attempt to delete non-existing student with id: {}", id);
            throw new NotFoundException("Student not found");
        }
        studentRepository.deleteById(id);
        logger.debug("Student with id {} was deleted", id);
    }

    public Collection<Student> findByAge(int age) {
        return studentRepository.findByAge(age);
    }

    public Collection<Student> getAll() {
        return studentRepository.findAll();
    }

    public List<Student> findStudentsByAgeBetween(int min, int max) {
        logger.info("Was invoked method for find students by age between {} and {}", min, max);
        logger.debug("Searching for students with age range: {} - {}", min, max);
        if (min > max) {
            logger.warn("Minimum age {} is greater than maximum age {}", min, max);
        }
        return studentRepository.findByAgeBetween(min, max);
    }

    public Faculty getStudentFaculty(long studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new NotFoundException("Student not found"))
                .getFaculty();
    }

    public List<String> getStudentNamesStartingWithA() {
        logger.info("Getting students whose names start with A");
        return studentRepository.findAll().stream()
                .map(Student::getName)
                .filter(name -> name.toUpperCase().startsWith("А"))
                .map(String::toUpperCase)
                .sorted()
                .collect(Collectors.toList());
    }

    public Double getAverageAge() {
        logger.info("Calculating average age of students");
        return studentRepository.findAll().stream()
                .mapToInt(Student::getAge)
                .average()
                .orElse(0.0);
    }

    public Integer getTotalStudentsCount() {
        return studentRepository.getTotalCount();
    }

    public Double getAverageStudentsAge() {
        return studentRepository.getAverageAge();
    }

    public List<Student> getLastFiveStudents() {
        return studentRepository.findLastFiveStudents();
    }

    public void printStudentsParallel() {
        List<Student> students = studentRepository.findAll();

        if (students.size() > 0) System.out.println(students.get(0).getName());
        if (students.size() > 1) System.out.println(students.get(1).getName());

        List<Thread> threads = new ArrayList<>();

        if (students.size() > 2) {
            Thread thread1 = new Thread(() -> {
                if (students.size() > 2) System.out.println(students.get(2).getName());
                if (students.size() > 3) System.out.println(students.get(3).getName());
            });
            threads.add(thread1);
            thread1.start();
        }

        if (students.size() > 4) {
            Thread thread2 = new Thread(() -> {
                if (students.size() > 4) System.out.println(students.get(4).getName());
                if (students.size() > 5) System.out.println(students.get(5).getName());
            });
            threads.add(thread2);
            thread2.start();
        }

        for (Thread thread : threads) {
            thread.join();
        }
    }

    private synchronized void printName(String name) {
        System.out.println(name);
    }

    public void printStudentsSynchronized() {
        List<Student> students = studentRepository.findAll();

        if (students.size() > 0) printName(students.get(0).getName());
        if (students.size() > 1) printName(students.get(1).getName());

        List<Thread> threads = new ArrayList<>();

        if (students.size() > 2) {
            Thread thread1 = new Thread(() -> {
                if (students.size() > 2) printName(students.get(2).getName());
                if (students.size() > 3) printName(students.get(3).getName());
            });
            threads.add(thread1);
            thread1.start();
        }

        if (students.size() > 4) {
            Thread thread2 = new Thread(() -> {
                if (students.size() > 4) printName(students.get(4).getName());
                if (students.size() > 5) printName(students.get(5).getName());
            });
            threads.add(thread2);
            thread2.start();
        }

        for (Thread thread : threads) {
            thread.join();
        }
    }
}
