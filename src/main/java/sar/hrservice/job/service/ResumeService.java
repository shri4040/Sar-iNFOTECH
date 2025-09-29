package sar.hrservice.job.service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import sar.hrservice.job.model.Resume;
import sar.hrservice.job.repository.ResumeRepository;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.Optional;
import java.util.UUID;
import java.util.logging.Logger;

@Service
public class ResumeService {

    private static final Logger LOGGER = Logger.getLogger(ResumeService.class.getName());
    private final ResumeRepository resumeRepository;

    @Value("${resume.upload.dir}") // Define this in application.properties
    private String uploadDir;

    public ResumeService(ResumeRepository resumeRepository) {
        this.resumeRepository = resumeRepository;
    }

    // ✅ Upload or Update Resume
    public Resume uploadResume(UUID userId, MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File cannot be empty");
        }

        String originalFilename = file.getOriginalFilename();
        String fileExtension = getFileExtension(originalFilename);
        
        // ✅ Validate File Type (Only Allow PDF for Now)
        if (!"pdf".equalsIgnoreCase(fileExtension)) {
            throw new IllegalArgumentException("Invalid file type. Only PDF files are allowed.");
        }

        // ✅ Create Directory if Not Exists
        Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(uploadPath);

        // ✅ Generate Unique File Name
        String fileName = "resume_" + userId + "_" + System.currentTimeMillis() + "." + fileExtension;
        Path filePath = uploadPath.resolve(fileName);

        // ✅ Copy File to Destination
        Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

        // ✅ Check if User Already Has a Resume
        Optional<Resume> existingResume = resumeRepository.findByUserId(userId);
        Resume resume;
        if (existingResume.isPresent()) {
            resume = existingResume.get();
            
            // ✅ Delete Old File Before Updating
            deleteFileSafely(resume.getFilePath());

            resume.setFilePath(filePath.toString());
            resume.setFileType(file.getContentType());
        } else {
            resume = new Resume(userId, filePath.toString(), file.getContentType());
        }
        return resumeRepository.save(resume);
    }

    // ✅ Fetch Resume Metadata
    public Optional<Resume> getResume(UUID userId) {
        return resumeRepository.findByUserId(userId);
    }
    
    
    
    public boolean userHasResume(UUID userId) {
        return resumeRepository.existsByUserId(userId);
    }

    // ✅ Download Resume
    public Resource downloadResume(UUID userId) throws IOException {
        Optional<Resume> resume = resumeRepository.findByUserId(userId);
        if (resume.isEmpty()) {
            throw new RuntimeException("Resume not found for user: " + userId);
        }

        Path filePath = Paths.get(resume.get().getFilePath()).toAbsolutePath().normalize();
        Resource resource = new UrlResource(filePath.toUri());

        if (!resource.exists() || !resource.isReadable()) {
            throw new RuntimeException("Could not read the file: " + filePath);
        }

        return resource;
    }

    // ✅ Delete Resume
    @Transactional
    public void deleteResume(UUID userId) {
        Resume resume = resumeRepository.findByUserId(userId)
            .orElseThrow(() -> new RuntimeException("Resume not found for user ID: " + userId));
        
        resumeRepository.deleteByUserId(userId);
    }
    // ✅ Utility: Delete File Securely
    private boolean deleteFileSafely(String filePath) {
        try {
            Path path = Paths.get(filePath).toAbsolutePath().normalize();
            if (Files.exists(path)) {
                return Files.deleteIfExists(path);
            }
        } catch (IOException e) {
            LOGGER.severe("Failed to delete file: " + filePath + " Error: " + e.getMessage());
        }
        return false;
    }

    // ✅ Utility: Extract File Extension
    private String getFileExtension(String fileName) {
        if (fileName != null && fileName.contains(".")) {
            return fileName.substring(fileName.lastIndexOf(".") + 1);
        }
        return "";
    }
}
