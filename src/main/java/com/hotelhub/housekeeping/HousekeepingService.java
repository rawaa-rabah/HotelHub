package com.hotelhub.housekeeping;

import com.hotelhub.model.Room;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class HousekeepingService {
    private final HousekeepingTaskRepository repository;

    public HousekeepingService(HousekeepingTaskRepository repository) {
        this.repository = repository;
    }

    public HousekeepingTask createTaskFor(Room room) {
        HousekeepingTask task = new HousekeepingTask(room.getRoomNumber());
        repository.save(task);
        System.out.println("Housekeeping task created for room " + room.getRoomNumber());
        return task;
    }

    public void removeTaskFor(Room room) {
        repository.findAll().stream()
                .filter(t -> t.getRoomNumber().equals(room.getRoomNumber()) && t.getStatus() == TaskStatus.OPEN)
                .findFirst().ifPresent(t -> repository.remove(t.getId()));
    }

    public void markCleaned(String taskId) {
        Optional<HousekeepingTask> taskOpt = repository.findById(taskId);
        if (taskOpt.isPresent()) {
            taskOpt.get().complete(LocalDateTime.now());
            System.out.println("Task " + taskId + " marked as DONE. Room is now AVAILABLE.");
        }
    }

    public List<HousekeepingTask> listOpenTasks() {
        return repository.findAll().stream()
                .filter(t -> t.getStatus() == TaskStatus.OPEN).toList();
    }
}