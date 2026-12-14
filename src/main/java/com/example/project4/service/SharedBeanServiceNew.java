package com.example.project4.service;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Profile({"dev & swagger"}) // If a bean is marked @Profile("dev & swagger"), you need to start with both profiles for it to exist: bash --spring.profiles.active=dev,swagger
@Component
public class SharedBeanServiceNew
{
    public String info()
    {
        return "SharedBeanNew is active (dev and swagger environment)";
    }
}