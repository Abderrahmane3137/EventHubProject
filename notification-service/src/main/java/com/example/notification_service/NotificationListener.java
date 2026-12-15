package com.example.notification_service;

import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class NotificationListener {

    private final List<String> notifications = Collections.synchronizedList(new ArrayList<>());

    public void handleMessage(String message) {
        System.out.println("📩 Notification reçue : " + message);
        notifications.add(message);
    }

    public List<String> getNotifications() {
        return notifications;
    }
}