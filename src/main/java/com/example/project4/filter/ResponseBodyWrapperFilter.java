package com.example.project4.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 3)
public class ResponseBodyWrapperFilter implements Filter
{
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException
    {
        // Casting
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // If body directly want to return back from filter we can modify using httpResponse.getWriter().write("Unauthorized access) like this but,
        // If we want to modify the body after controller, we can't modify the body which is returned by DispatcherServlet or Controllers.
        // So we send wrap httpResponse using a Wrapper object and send it to next filter/DispatcherServelt and till controller instead of sending the original httpResponse object.
        // By doing this we can modify the object.
        // This is the concept of decorator pattern in system design.
        ContentCachingResponseWrapper wrappedResponse = new ContentCachingResponseWrapper(httpResponse);
        chain.doFilter(request, wrappedResponse);

        // we get wrapped response as streams/stream of bytes, so store it in byte array.
        byte[] originalBodyInBytes = wrappedResponse.getContentAsByteArray();
        String originalBody = new String(originalBodyInBytes); // convert byte array to string using string's constructor.

        // Text block : new java feature.
        String modifiedBody = """
                             {  
                                "original_response" : %s,
                                "request_id" : %s
                             }""".formatted(originalBody, wrappedResponse.getHeader("X-Request-ID"));

        // Before writing the modified response, clear the existing cached body/buffer as it is already having the response simply do not append the modifiedbody.
        wrappedResponse.resetBuffer();
        wrappedResponse.getWriter().write(modifiedBody);
        wrappedResponse.copyBodyToResponse(); // Copy body of wrappedResponse to actual http response.
    }
}