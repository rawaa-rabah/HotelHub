package com.hotelhub.ui;

import java.util.Scanner;

public class ManagerMenu {
    private final Scanner scanner = new Scanner(System.in);

    public void show() {
        System.out.println("\n--- Manager Menu ---");
        System.out.println("1. Switch Pricing Policy | 2. Switch Payment Provider | 3. View Audit Log | 0. Back");
        String choice = scanner.nextLine();
        if(choice.equals("3")) System.out.println("Audit log viewed.");
    }
}