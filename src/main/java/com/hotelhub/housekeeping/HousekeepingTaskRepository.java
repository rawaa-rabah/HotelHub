package com.hotelhub.housekeeping;

import java.util.List;
import java.util.Optional;

public interface HousekeepingTaskRepository {
    void save(HousekeepingTask task);
    Optional<HousekeepingTask> findById(String id);
    List<HousekeepingTask> findAll();
    void remove(String id);
}