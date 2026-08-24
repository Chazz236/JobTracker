package com.jobtracker.backend.repository;

import com.jobtracker.backend.model.JobStatus;

public interface CompanyStatusCount {
    String getCompanyName();
    JobStatus getStatus();
    Long getCount();
}
