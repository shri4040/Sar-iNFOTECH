package sar.hrservice.job.service;

import java.util.List;
import java.util.UUID;

import org.springframework.web.multipart.MultipartFile;

import sar.hrservice.job.model.Course;

public interface CourseService {

    // Method to create a new course and return the created Course
    Course createCourse(Course course, MultipartFile imageFile);

    // Method to update an existing course by courseId and return the updated Course
  //  Course updateCourse(UUID courseId, Course course);

    // Method to delete a course by courseId
    void deleteCourse(UUID courseId);

    // Method to get a course by courseId and return the Course
    Course getCourseById(UUID courseId);

    // Method to get all courses and return a list of Courses
    List<Course> getAllCourses();
}
