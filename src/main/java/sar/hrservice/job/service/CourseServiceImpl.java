package sar.hrservice.job.service;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import sar.hrservice.job.model.Course;
import sar.hrservice.job.repository.CourseRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.*;

@Service
@Transactional
public class CourseServiceImpl implements CourseService {

    private static final Logger logger = LoggerFactory.getLogger(CourseServiceImpl.class);

    private final CourseRepository courseRepository;
    
    @Value("${course.upload.dir}") 
    private String uploadPath;
    
    private static final Set<String> ALLOWED_FILE_TYPES = Set.of("image/jpeg", "image/png", "image/jpg");

    @Autowired
    public CourseServiceImpl(CourseRepository courseRepository) {
        this.courseRepository = courseRepository;
    }

    @Override
    public Course createCourse(Course course, MultipartFile imageFile) {
        if (imageFile == null || imageFile.isEmpty()) {
            throw new IllegalArgumentException("Image upload failed: No file provided.");
        }

        // Validate file type
        validateImageFile(imageFile);

        // Process and save image
        course.setImageUrl(storeImage(imageFile));

        // Save course details
        return courseRepository.save(course);
    }

    private String storeImage(MultipartFile imageFile) {
        try {
            // Ensure upload directory exists
            Path uploadDir = Paths.get(uploadPath);
            Files.createDirectories(uploadDir); // No need for if-check, this method ensures existence

            // Generate unique filename
            String fileName = UUID.randomUUID() + "_" + sanitizeFileName(imageFile.getOriginalFilename());
            Path filePath = uploadDir.resolve(fileName);

            // Save file
            Files.copy(imageFile.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            logger.info("Image successfully saved: {}", filePath);

            return "/uploads/" + fileName; // Adjust based on server's file serving strategy
        } catch (IOException e) {
            logger.error("Image storage error: {}", e.getMessage(), e);
            throw new ImageStorageException("Failed to store image file.", e);
        }
    }

    private void validateImageFile(MultipartFile imageFile) {
        String contentType = imageFile.getContentType();
        if (!ALLOWED_FILE_TYPES.contains(contentType)) {
            throw new IllegalArgumentException("Invalid file type: " + contentType + ". Allowed types: JPG, PNG, GIF.");
        }
    }

    private String sanitizeFileName(String fileName) {
        return fileName.replaceAll("[^a-zA-Z0-9\\.\\-]", "_");
    }

    @Override
    public void deleteCourse(UUID courseId) {
        if (!courseRepository.existsById(courseId)) {
            logger.error("Course deletion failed: ID {} not found.", courseId);
            throw new CourseNotFoundException("Course not found with ID: " + courseId);
        }
        courseRepository.deleteById(courseId);
        logger.info("Successfully deleted course with ID: {}", courseId);
    }

    @Override
    public Course getCourseById(UUID courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> {
                    logger.error("Course retrieval failed: ID {} not found.", courseId);
                    return new CourseNotFoundException("Course not found with ID: " + courseId);
                });
    }

    @Override
    public List<Course> getAllCourses() {
        List<Course> courses = courseRepository.findAll();
        logger.info("Fetched {} courses from database.", courses.size());
        return courses;
    }
}
