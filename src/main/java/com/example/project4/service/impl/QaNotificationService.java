package com.example.project4.service.impl;

import com.example.project4.service.NotificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

/** Active when you run with --spring.profiles.active=qa
 *  @Service marks the class as a bean candidate, so Spring would normally create it.
 *  @Profile("qa") adds a condition: create bean of QaNotificationService only profile qa is active.
 */
@Service
@Profile("qa")
public class QaNotificationService implements NotificationService
{
    private static final Logger log = LoggerFactory.getLogger(QaNotificationService.class);

    @Override
    public void send(String msg)
    {
        // QA: don't spam real users, just log (or send to a test mailbox)
        log.info("QA notification (not sent to real users): {}", msg);
    }
}