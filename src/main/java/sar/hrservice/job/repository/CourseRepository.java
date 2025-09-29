package sar.hrservice.job.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import sar.hrservice.job.model.Course;

import java.util.UUID;

public interface CourseRepository extends JpaRepository<Course, UUID> {
}

