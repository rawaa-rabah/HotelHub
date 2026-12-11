package com.hotelhub.housekeeping;

import java.util.*;

public class InMemoryHousekeepingTaskRepository implements HousekeepingTaskRepository {
    private final Map<String, HousekeepingTask> tasks = new HashMap<>();
    @Override public void save(HousekeepingTask task) { tasks.put(task.getId(), task); }
    @Override public Optional<HousekeepingTask> findById(String id) { return Optional.ofNullable(tasks.get(id)); }
    @Override public List<HousekeepingTask> findAll() { return Collections.unmodifiableList(new ArrayList<>(tasks.values())); }
    @Override public void remove(String id) { tasks.remove(id); }
}