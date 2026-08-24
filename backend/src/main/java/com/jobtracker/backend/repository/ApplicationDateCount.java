package com.jobtracker.backend.repository;

import java.time.LocalDate;

public interface ApplicationDateCount {
    LocalDate getDate();
    Long getCount();
}
