package com.example.project4.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE) // Control the execution order using @Order, HIGHEST_PRECEDENCE = Integer.MIN_VALUE (-2147483648) and LOWEST_PRECEDENCE = Integer.MAX_VALUE (2147483647)
public class LoggingFilter implements Filter
{
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException
    {
        System.out.println("Request entering the LoggingFilter...");

        // Casting
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String requestId = UUID.randomUUID().toString(); // Every request will be unique, useful for tracking log of perticular request.

        System.out.println("Incoming request with requestId =  " + requestId + " --> " + httpRequest.getMethod() + " " + httpRequest.getRequestURI());

        // Add request ID to outgoing response, Normally while returning the response to client from controller, i.e client <-- tomcat <-- Filters <-- Dispatcher servlet <-- Controller, response will be locked that is read only, so while going only modify the response if you want to modify the response.
        // U can check this under header section of response in postman
        // X-API-KEY is simply a custom HTTP header name. The X- prefix was traditionally used to indicate non-standard, custom HTTP headers.
        httpResponse.setHeader("X-Request-ID", requestId);
        // we can set response header, body using wrappeer
        // But we can't set httpRequest header, method, URI or body.
        // Request body one time if you read request body in filter or anywhere then it is expired then again in controller or anywhere can't read it.

        // Pass to next filter (Filter chaining)
        // If this is the last filter then call DispatchServlet(doPost(), doGet(), doPut(), doPatch(), doDelete() methods)
        chain.doFilter(request, response);

        System.out.println("Response returning from the LoggingFilter...");
        System.out.println("Response status --> " + httpResponse.getStatus());
        System.out.println("Response exiting the LoggingFilter...");
    }
}