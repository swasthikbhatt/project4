package com.example.project4.service.impl;

import com.example.project4.service.NotificationService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

/** Active when you run with --spring.profiles.active=dev
 *  @Service marks the class as a bean candidate, so Spring would normally create it.
 *  @Profile("dev") adds a condition: create bean of DevNotificationService only profile dev is active.
 */
@Service
@Profile("dev")
public class DevNotificationService implements NotificationService
{
    @Override
    public void send(String msg)
    {
        System.out.println("DEV: " + msg);
    }
}