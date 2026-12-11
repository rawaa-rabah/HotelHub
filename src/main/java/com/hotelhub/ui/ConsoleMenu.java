package com.hotelhub.ui;

import java.util.Scanner;

public class ConsoleMenu {
    private final ReceptionistMenu receptionist;
    private final HousekeepingMenu housekeeping;
    private final ManagerMenu manager;
    private final Scanner scanner = new Scanner(System.in);

    public ConsoleMenu(ReceptionistMenu r, HousekeepingMenu h, ManagerMenu m) {
        this.receptionist = r; this.housekeeping = h; this.manager = m;
    }

    public void run() {
        boolean running = true;
        System.out.println("Welcome to HotelHub!");
        while (running) {
            System.out.println("\n1. Receptionist | 2. Housekeeping | 3. Manager | 0. Exit");
            String choice = scanner.nextLine();
            switch (choice) {
                case "1": receptionist.show(); break;
                case "2": housekeeping.show(); break;
                case "3": manager.show(); break;
                case "0": running = false; break;
            }
        }
    }
}