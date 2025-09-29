package sar.hrservice.job.model;

import jakarta.persistence.*;
import lombok.*;
import java.util.UUID;

@Entity
@Table(name = "resumes")
@Getter
@Setter
@AllArgsConstructor
public class Resume {
	public Resume() {
		super();
	}

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private UUID resumeId;

	@Column(nullable = false, unique = true)
	private UUID userId;

	@Column(nullable = false)
	private String filePath;

	@Column(nullable = false)
	private String fileType;
	


	// ✅ Custom Constructor for ResumeService
	public Resume(UUID userId, String filePath, String fileType) {
	    this.userId = userId;
	    this.filePath = filePath;
	    this.fileType = fileType;
	}

	public UUID getResumeId() {
		return resumeId;
	}

	public void setResumeId(UUID resumeId) {
		this.resumeId = resumeId;
	}

	public UUID getUserId() {
		return userId;
	}

	public void setUserId(UUID userId) {
		this.userId = userId;
	}

	public String getFilePath() {
		return filePath;
	}

	public void setFilePath(String filePath) {
		this.filePath = filePath;
	}

	public String getFileType() {
		return fileType;
	}

	public void setFileType(String fileType) {
		this.fileType = fileType;
	}

	@Override
	public String toString() {
		return "Resume [resumeId=" + resumeId + ", userId=" + userId + ", filePath=" + filePath + ", fileType="
				+ fileType + "]";
	}

}
