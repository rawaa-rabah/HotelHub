package com.hotelhub.ui;

import com.hotelhub.command.CommandHistory;
import com.hotelhub.housekeeping.*;
import com.hotelhub.notification.*;
import java.time.*;

public class Main {
    public static void main(String[] args) {

        AdjustableClock clock = new AdjustableClock(LocalDate.of(2026, 3, 1), ZoneId.systemDefault());
        AuditLog auditLog = new InMemoryAuditLog();
        BookingEventPublisher publisher = new SimpleBookingEventPublisher();
        HousekeepingTaskRepository hkRepo = new InMemoryHousekeepingTaskRepository();
        HousekeepingService hkService = new HousekeepingService(hkRepo);
        CommandHistory history = new CommandHistory(auditLog);

        publisher.subscribe(new EmailObserver(new ConsoleEmailSender()));
        publisher.subscribe(new SmsObserver(new ConsoleSmsSender()));
        publisher.subscribe(new AuditLogObserver(auditLog));
        publisher.subscribe(new HousekeepingObserver(hkService));

        ReceptionistMenu recMenu = new ReceptionistMenu(history, null);
        HousekeepingMenu hkMenu = new HousekeepingMenu(hkService);
        ManagerMenu mgrMenu = new ManagerMenu();

        ConsoleMenu menu = new ConsoleMenu(recMenu, hkMenu, mgrMenu);
        menu.run();
    }
}