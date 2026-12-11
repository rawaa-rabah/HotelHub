package com.hotelhub.ui;

import com.hotelhub.housekeeping.HousekeepingService;
import com.hotelhub.housekeeping.HousekeepingTask;
import java.util.List;
import java.util.Scanner;

public class HousekeepingMenu {
    private final HousekeepingService service;
    private final Scanner scanner = new Scanner(System.in);

    public HousekeepingMenu(HousekeepingService service) { this.service = service; }

    public void show() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- Housekeeping menu ---");
            System.out.println("1. List Open Tasks | 2. Mark Cleaned | 0. Back");
            String choice = scanner.nextLine();
            switch (choice) {
                case "1":
                    List<HousekeepingTask> tasks = service.listOpenTasks();
                    if (tasks.isEmpty()) System.out.println("No open tasks");
                    else tasks.forEach(t -> System.out.println("Task: " + t.getId() + " | Room: " + t.getRoomNumber()));
                    break;
                case "2": System.out.print("Enter task ID: "); service.markCleaned(scanner.nextLine()); break;
                case "0": running = false; break;
            }
        }
    }
}