package com.example.project4.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.ModelAndView;

@Component
public class DemoInterceptor implements HandlerInterceptor
{
    // Normally HandlerAdapter invokes the controller, so preHandle() will get called before HandlerAdapter.
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception
    {

        System.out.println("Request entering DemoInterceptor...");
        System.out.println("HTTP Method: " + request.getMethod());
        System.out.println("Request URI: " + request.getRequestURI());
        System.out.println("Request URL: " + request.getRequestURL());
        System.out.println("Client IP : " + request.getRemoteAddr());
        System.out.println("Client Host : " + request.getRemoteHost());
        System.out.println("Client Port : " + request.getRemotePort());

        System.out.println("Request parameters : " + request.getQueryString());
        System.out.println("Token : " + request.getHeader("authorizationToken"));

        // Unlike http header or http body Request attributes are internal data stored on the server side. They are NOT part of the HTTP request sent by Postman.
        request.setAttribute("startTime", System.currentTimeMillis());

        if(handler instanceof HandlerMethod handlerMethod)
        {
            String controllerName = handlerMethod.getBeanType().getName();
            String controllerMethodName = handlerMethod.getMethod().getName();
            System.out.println("controllerName: " + controllerName);
            System.out.println("controllerMethodName: " + controllerMethodName);
        }
        return true; // means call next interceptor or if no next interceptor call controller.
    }

    @Override
    public void postHandle(HttpServletRequest request, HttpServletResponse response, Object handler, ModelAndView modelAndView) throws Exception
    {
        System.out.println("Inside postHandle()");
        // ModelAndView modelAndView model related and view related information, if u forgot some attribute to model in controller then we can add here.
        // To deal with static resource like html pages.
        // modelAndView will be null in case of json, This is generally true for @RestController and @ResponseBody handlers because they write the response body directly rather than rendering a view.
    }

    // After view is completly rendered, we will use this.
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception
    {
        if(ex != null) // Normally it will be null as we handle exception using GlobalExceptionHandler.
        {
            System.out.println("Exception: " + ex.getMessage());
        }
        System.out.println("Response status : " + response.getStatus());

        long startTime = (long) request.getAttribute("startTime");
        long endTime = System.currentTimeMillis();
        long executionTime = endTime - startTime;
        System.out.println("Request processing time: " + executionTime + " ms");
        // Now Postman can display this in the Response Headers:
        response.setHeader("X-Execution-Time", executionTime + " ms");

        System.out.println("Request exiting DemoInterceptor...");
    }
}