package com.example.project4.filter;

import jakarta.servlet.*;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 1)
public class RequestTimingFilter implements  Filter
{
    // Main logic.
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException
    {
        long startTime = System.nanoTime();
        System.out.println("Request entering the RequestTimingFilter...");

        try
        {
            chain.doFilter(request, response);
        }
        finally
        {
            long duration = (System.nanoTime() - startTime) / 1_000_000;
            System.out.println("Response returning from the RequestTimingFilter...");
            System.out.println("Total Request Duration --> " + duration + " ms");
            System.out.println("Response exiting the RequestTimingFilter...");
        }
    }
}