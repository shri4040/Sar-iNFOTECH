package sar.hrservice.job.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import sar.hrservice.job.model.Course;
import sar.hrservice.job.service.CourseNotFoundException;
import sar.hrservice.job.service.CourseService;

import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/courses")
@CrossOrigin(origins = "*") // ✅ Restrict CORS in production
public class CourseController {

    private static final Logger logger = LoggerFactory.getLogger(CourseController.class);
    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> createCourse(
            @RequestParam("courseName") String courseName,
            @RequestParam("startDate") String startDate,
            @RequestParam("endDate") String endDate,
            @RequestParam("slot") String slot,
            @RequestParam("modeOfConduct") String modeOfConduct,
            @RequestParam("includes") String includes,
            @RequestParam("courseContent") String courseContent,
            @RequestParam("cost") String cost,
            @RequestParam("image") MultipartFile imageFile) {

        Map<String, Object> response = new HashMap<>();
        try {
            // Validate image file
            if (imageFile == null || imageFile.isEmpty()) {
                response.put("error", "Image file must be provided");
                return ResponseEntity.badRequest().body(response);
            }

            // Create course entity
            Course course = new Course();
            course.setCourseName(courseName);
            course.setStartDate(LocalDate.parse(startDate));
            course.setEndDate(LocalDate.parse(endDate));
            course.setSlot(slot);
            course.setModeOfConduct(modeOfConduct);
            course.setIncludes(includes);
            course.setCourseContent(courseContent);
            course.setCost(cost);

            // Save course with image
            Course savedCourse = courseService.createCourse(course, imageFile);
            response.put("message", "Course created successfully");
            response.put("courseId", savedCourse.getCourseId());
            response.put("imageUrl", savedCourse.getImageUrl());
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            response.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        } catch (Exception e) {
            logger.error("Failed to create course", e);
            response.put("error", "Failed to create course");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @GetMapping
    public ResponseEntity<List<Course>> getAllCourses() {
        List<Course> courses = courseService.getAllCourses();
        return courses.isEmpty() ? ResponseEntity.noContent().build() : ResponseEntity.ok(courses);
    }

    @GetMapping("/{courseId}")
    public ResponseEntity<?> getCourseById(@PathVariable UUID courseId) {
        try {
            Course course = courseService.getCourseById(courseId);
            return ResponseEntity.ok(course);
        } catch (CourseNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (Exception e) {
            logger.error("Error while fetching course with ID: {}", courseId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred");
        }
    }

    @DeleteMapping("/{courseId}")
    public ResponseEntity<?> deleteCourse(@PathVariable UUID courseId) {
        try {
            courseService.deleteCourse(courseId);
            logger.info("✅ Course deleted: {}", courseId);
            return ResponseEntity.noContent().build();
        } catch (Exception e) {
            logger.error("❌ Error deleting course", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Failed to delete course");
        }
    }
}
