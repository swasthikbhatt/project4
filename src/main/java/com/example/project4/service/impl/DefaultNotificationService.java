package com.example.project4.service.impl;

import com.example.project4.service.NotificationService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

// Active when NO profile is set (Spring calls this the "default" profile)
@Service
@Profile("default")
public class DefaultNotificationService implements NotificationService
{
    @Override
    public void send(String msg)
    {
        System.out.println("DEFAULT (no profile): " + msg);
    }
}