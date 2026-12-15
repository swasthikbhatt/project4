package com.example.project4.filter;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FilterConfig
{
    @Bean
    public FilterRegistrationBean<ParentFilter> myFilterRegistration()
    {
        FilterRegistrationBean<ParentFilter> registration = new FilterRegistrationBean<>();
        registration.setFilter(new ParentFilter());
        registration.setName("myParentFilter");
        registration.setOrder(1);
        registration.addUrlPatterns("/wisconsin-madison/parents/*");
        return registration;
    }
}