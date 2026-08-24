package com.jobtracker.backend.repository;

import com.jobtracker.backend.model.JobStatus;

public interface LocationStatusCount {
    String getLocation();
    JobStatus getStatus();
    Long getCount();
}
