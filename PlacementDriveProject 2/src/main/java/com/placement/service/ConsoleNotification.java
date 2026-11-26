package com.placement.service;

import org.springframework.stereotype.Component;

@Component("consoleNotification")
public class ConsoleNotification implements NotificationService {
    @Override public void send(String recipient, String message) {
        System.out.println("[CONSOLE NOTIFICATION to " + recipient + "] " + message);
    }
}
