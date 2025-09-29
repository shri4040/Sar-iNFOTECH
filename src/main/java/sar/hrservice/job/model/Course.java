package sar.hrservice.job.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "courses")
public class Course {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	@Column(name = "course_id") // Explicit column name for courseId
	private UUID courseId;

	@Column(name = "course_name", nullable = false) // Explicit column name for courseName
	private String courseName;

	@Column(name = "start_date", nullable = false) // Explicit column name for startDate
	private LocalDate startDate;

	@Column(name = "end_date", nullable = false) // Explicit column name for endDate
	private LocalDate endDate;

	@Column(name = "slot", nullable = false) // Explicit column name for slot
	private String slot;

	@Column(name = "mode_of_conduct", nullable = false) // Explicit column name for modeOfConduct
	private String modeOfConduct;

	@Column(name = "includes", columnDefinition = "TEXT") // Explicit column name for includes
	private String includes;

	@Column(name = "course_content", columnDefinition = "TEXT", nullable = false) // Explicit column name for
																					// courseContent
	private String courseContent;

	@Column(name = "image_url", nullable = false) // Explicit column name for imageUrl
	private String imageUrl;

	@Column(name = "cost", nullable = false)
	private String cost;

	// Getters and Setters
	public UUID getCourseId() {
		return courseId;
	}

	public void setCourseId(UUID courseId) {
		this.courseId = courseId;
	}

	public String getCourseName() {
		return courseName;
	}

	public void setCourseName(String courseName) {
		this.courseName = courseName;
	}

	public LocalDate getStartDate() {
		return startDate;
	}

	public void setStartDate(LocalDate startDate) {
		this.startDate = startDate;
	}

	public LocalDate getEndDate() {
		return endDate;
	}

	public void setEndDate(LocalDate endDate) {
		this.endDate = endDate;
	}

	public String getSlot() {
		return slot;
	}

	public void setSlot(String slot) {
		this.slot = slot;
	}

	public String getModeOfConduct() {
		return modeOfConduct;
	}

	public void setModeOfConduct(String modeOfConduct) {
		this.modeOfConduct = modeOfConduct;
	}

	public String getIncludes() {
		return includes;
	}

	public void setIncludes(String includes) {
		this.includes = includes;
	}

	public String getCost() {
		return cost;
	}

	public void setCost(String cost) {
		this.cost = cost;
	}

	public String getImageUrl() {
		return imageUrl;
	}

	public void setImageUrl(String imageUrl) {
		this.imageUrl = imageUrl;
	}

	public String getCourseContent() {
		return courseContent;
	}

	public void setCourseContent(String courseContent) {
		this.courseContent = courseContent;
	}

	@Override
	public String toString() {
		return "Course [courseId=" + courseId + ", courseName=" + courseName + ", startDate=" + startDate + ", endDate="
				+ endDate + ", slot=" + slot + ", modeOfConduct=" + modeOfConduct + ", includes=" + includes
				+ ", courseContent=" + courseContent + ", imageUrl=" + imageUrl + ", cost=" + cost + "]";
	}
}
