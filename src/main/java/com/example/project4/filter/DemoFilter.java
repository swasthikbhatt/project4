package com.example.project4.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

// OncePerRequestFilter is useful bcoz here no typecasting needed from ServletRequest -> HttpServletRequest and ServletResponse -> HttpServletResponse
@Component
public class DemoFilter extends OncePerRequestFilter
{
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException
    {
        System.out.println("Request entering the DemoFilter...");
        filterChain.doFilter(request, response);
        System.out.println("Request exiting the DemoFilter...");
    }

    // If request does not starts with /wisconsin-madison/parents/ then do not apply this filter.
    // GET http://localhost:8081/wisconsin-madison/students/1, Since the URI does not start with /wisconsin-madison/parents/, shouldNotFilter() returns true.
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request)
    {
        return !request.getRequestURI().startsWith("/wisconsin-madison/parents/");
    }
}