package com.example.project4.filter;

import jakarta.servlet.*;
import java.io.IOException;

// @Component --> We registered using FilterRegistrationBean, so no need of @Component here.
public class ParentFilter implements Filter
{
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException
    {
        System.out.println("Request entering the ParentFilter...");
        chain.doFilter(request, response);
        System.out.println("Request exiting the ParentFilter...");
    }
}