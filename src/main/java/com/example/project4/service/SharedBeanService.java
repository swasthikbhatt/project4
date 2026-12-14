package com.example.project4.service;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Profile({"dev", "qa"}) // @Profile("dev | qa") --> same thing written as an expression or @Profile("!prod") --> everything except prod
@Component
public class SharedBeanService
{
    public String info()
    {
        return "SharedBean is active (dev or qa environment)";
    }
}