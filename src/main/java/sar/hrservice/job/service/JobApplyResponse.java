package sar.hrservice.job.service;

import sar.hrservice.job.model.JobApply;

public class JobApplyResponse {
	private String message;
    private JobApply jobApplication;

    public JobApplyResponse(String message, JobApply jobApplication) {
        this.message = message;
        this.jobApplication = jobApplication;
    }

    public String getMessage() {
        return message;
    }

    public JobApply getJobApplication() {
        return jobApplication;
    }
}
