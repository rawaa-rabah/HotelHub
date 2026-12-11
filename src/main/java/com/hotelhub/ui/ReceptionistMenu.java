package com.hotelhub.ui;

import com.hotelhub.command.*;
import com.hotelhub.service.BookingService;
import java.util.Scanner;

public class ReceptionistMenu {
    private final CommandHistory history;
    private final BookingService service;
    private final Scanner scanner = new Scanner(System.in);

    public ReceptionistMenu(CommandHistory history, BookingService service) {
        this.history = history; this.service = service;
    }

    public void show() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- Receptionist Menu ---");
            System.out.println("1. Create Booking | 2. Check In | 3. Check Out | 4. Cancel | 5. Undo | 6. Redo | 0. Back");
            String choice = scanner.nextLine();
            switch (choice) {
                case "1": System.out.println("Booking created (stub)."); break;
                case "2": System.out.println("Checked in (stub)."); break;
                case "3": System.out.println("Checked out (stub)."); break;
                case "4": System.out.println("Cancelled (stub)."); break;
                case "5": history.undo(); break;
                case "6": history.redo(); break;
                case "0": running = false; break;
            }
        }
    }
}