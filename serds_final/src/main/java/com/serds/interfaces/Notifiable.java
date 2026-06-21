package com.serds.interfaces;

import com.serds.model.Incident;

// Interface — implemented by roles that receive emergency notifications
public interface Notifiable {
    void receiveNotification(Incident incident);
    String getNotificationChannel();
}
