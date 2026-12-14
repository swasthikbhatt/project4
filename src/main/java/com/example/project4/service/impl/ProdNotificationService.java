package com.example.project4.service.impl;

import com.example.project4.service.NotificationService;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

/** Active when you run with --spring.profiles.active=prod
 *  @Service marks the class as a bean candidate, so Spring would normally create it.
 *  @Profile("prod") adds a condition: create bean of ProdNotificationService only profile prod is active.
 */
@Service
@Profile("prod")
public class ProdNotificationService implements NotificationService
{
    @Override
    public void send(String msg)
    {
        // real email / SMS sending code here
        System.out.println("PROD: " + msg);
    }
}