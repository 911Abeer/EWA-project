package com.placement.service;

import org.springframework.stereotype.Component;

@Component("emailSimulationNotification")
public class EmailSimulationNotification implements NotificationService {
    @Override public void send(String recipient, String message) {
        System.out.println("[EMAIL SIMULATION to " + recipient + "] " + message);
    }
}
