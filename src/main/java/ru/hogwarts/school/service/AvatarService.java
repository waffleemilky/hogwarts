package ru.hogwarts.school.service;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.hogwarts.school.NotFoundException;
import ru.hogwarts.school.model.Avatar;
import ru.hogwarts.school.model.Student;
import ru.hogwarts.school.repository.AvatarRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Optional;

@Service
@Transactional
public class AvatarService {
    private final AvatarRepository avatarRepository;
    private final StudentService studentService;
    private final Path avatarsDir = Paths.get("avatars");

    public AvatarService(AvatarRepository avatarRepository, StudentService studentService) {
        this.avatarRepository = avatarRepository;
        this.studentService = studentService;
        try {
            Files.createDirectories(avatarsDir);
        } catch (IOException e) {
            throw new RuntimeException("Could not create avatars directory", e);
        }
    }

        public void uploadAvatar(Long studentId, MultipartFile file) throws IOException {
            Student student = studentService.findStudentById(studentId);

        String extension = Optional.ofNullable(file.getOriginalFilename())
                .filter(f -> f.contains("."))
                .map(f -> f.substring(f.lastIndexOf(".") + 1))
                .orElse("bin");
        Path filePath = avatarsDir.resolve(studentId + "." + extension);
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        Avatar avatar = avatarRepository.findByStudentId(studentId)
                .orElseGet(Avatar::new);

        avatar.setStudent(student);
        avatar.setFilePath(filePath.toString());
        avatar.setFileSize(file.getSize());
        avatar.setMediaType(file.getContentType());
        avatar.setData(file.getBytes()); // Сохраняем данные в БД

        avatarRepository.save(avatar);
    }

    @Transactional(readOnly = true)
    public Avatar getAvatarFromDb(Long studentId) {
        return avatarRepository.findByStudentId(studentId)
                .orElseThrow(() -> new NotFoundException("Avatar not found"));
    }

    public Resource getAvatarFromFile(Long studentId) throws IOException {
        Avatar avatar = getAvatarFromDb(studentId);
        Path filePath = Path.of(avatar.getFilePath());

        return new FileSystemResource(filePath);
    }

    public Page<Avatar> getAllAvatars(Pageable pageable) {
        return avatarRepository.findAll(pageable);
    }
}
