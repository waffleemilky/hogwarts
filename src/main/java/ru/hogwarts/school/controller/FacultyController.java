package ru.hogwarts.school.controller;

import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.hogwarts.school.model.Faculty;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repository.FacultyRepository;
import ru.hogwarts.school.service.FacultyService;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;

@RestController
@RequestMapping("/faculty")
public class FacultyController {
    private final FacultyService service;
    private final FacultyRepository repository;

    public FacultyController(FacultyService service, FacultyRepository repository) {
        this.service = service;
        this.repository = repository;
    }

    @PostMapping
    public Faculty create(@RequestBody Faculty faculty) {
        return service.create(faculty);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Faculty> read(@PathVariable long id) {
        Faculty faculty = service.read(id).orElse(null);
        return faculty != null
                ? ResponseEntity.ok(faculty)
                : ResponseEntity.notFound().build();
    }

    @PutMapping
    public ResponseEntity<Faculty> update(@RequestBody Faculty faculty) {
        Faculty updated = service.update(faculty);
        return updated != null
                ? ResponseEntity.ok(updated)
                : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable long id) {
        service.delete(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping
    public Collection<Faculty> getAll() {
        return service.getAll();
    }

    @GetMapping("/by-color")
    public Collection<Faculty> findByColor(@RequestParam String color) {
        return service.findByColor(color);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Faculty>> search(@RequestParam String query) {
        return ResponseEntity.ok(service.searchFaculties(query));
    }

    @GetMapping("/{id}/students")
    public ResponseEntity<List<Student>> getStudents(@PathVariable long id) {
        return ResponseEntity.ok(service.getFacultyStudents(id));
    }

    @GetMapping("/longest-name")
    public String getLongestFacultyName() {
        return FacultyRepository.findAll().stream()
                .map(Faculty::getName)
                .max(Comparator.comparingInt(String::length))
                .orElse("");
    }
}
