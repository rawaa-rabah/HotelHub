package com.hotelhub.command;

import com.hotelhub.exception.UndoNotAllowedException;
import com.hotelhub.notification.AuditLog;
import java.util.ArrayDeque;
import java.util.Deque;

public class CommandHistory {
    private final Deque<Command> undoStack = new ArrayDeque<>();
    private final Deque<Command> redoStack = new ArrayDeque<>();
    private final AuditLog auditLog;

    public CommandHistory(AuditLog auditLog) { this.auditLog = auditLog; }

    public void run(Command command) {
        command.execute();
        undoStack.push(command);
        redoStack.clear();
        auditLog.record("EXECUTE: " + command.describe());
    }

    public void undo() {
        if (undoStack.isEmpty()) {
            System.out.println("Nth to undo");
            return; }
        Command command = undoStack.pop();
        try {
            command.undo();
            redoStack.push(command);
            auditLog.record("UNDO: " + command.describe());
        } catch (UndoNotAllowedException e) {
            System.out.println("undo failed: " + e.getMessage());
            undoStack.push(command);
        }
    }

    public void redo() {
        if (redoStack.isEmpty()) { System.out.println("Nothing to redo"); return; }
        Command command = redoStack.pop();
        command.execute();
        undoStack.push(command);
        auditLog.record("REDO: " + command.describe());
    }
}