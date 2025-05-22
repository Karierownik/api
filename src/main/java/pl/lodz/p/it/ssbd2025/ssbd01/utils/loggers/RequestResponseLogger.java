package pl.lodz.p.it.ssbd2025.ssbd01.utils.loggers;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.jmx.export.annotation.ManagedResource;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;

@ManagedResource
public class RequestResponseLogger extends OncePerRequestFilter {

    private final static Logger log = LoggerFactory.getLogger(RequestResponseLogger.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        if (isAsyncDispatch(request)) {
            filterChain.doFilter(request, response);
        } else {
            doFilterWrapped(wrapRequest(request), wrapResponse(response), filterChain);
        }
    }

    protected void doFilterWrapped(ContentCachingRequestWrapper request, ContentCachingResponseWrapper response, FilterChain filterChain) throws ServletException, IOException {
        StringBuilder msg = new StringBuilder();
        try {
            beforeRequest(request,msg);
            filterChain.doFilter(request, response);
        } finally {
            afterRequest(response, msg);
            log.info(msg.toString());
            response.copyBodyToResponse();
        }
    }

    protected void beforeRequest(ContentCachingRequestWrapper request, StringBuilder msg) {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        msg.append("\n-- REQUEST --\n");
        msg.append("IP address: ").append(request.getRemoteAddr()).append("\n");
        msg.append("User: ").append(securityContext.getAuthentication().getName()).append("\n");
        String queryString = request.getQueryString();
        msg.append(String.format("%s %s?%s", request.getMethod(), request.getRequestURI(), queryString!=null?queryString:"")).append("\n");
    }

    protected void afterRequest(ContentCachingResponseWrapper response, StringBuilder msg) {
        msg.append("-- RESPONSE --\n");
        int status = response.getStatus();
        msg.append(String.format("%s %s", status, HttpStatus.valueOf(status).getReasonPhrase())).append("\n");
    }

    private static ContentCachingRequestWrapper wrapRequest(HttpServletRequest request) {
        if (request instanceof ContentCachingRequestWrapper) {
            return (ContentCachingRequestWrapper) request;
        } else {
            return new ContentCachingRequestWrapper(request);
        }
    }

    private static ContentCachingResponseWrapper wrapResponse(HttpServletResponse response) {
        if (response instanceof ContentCachingResponseWrapper) {
            return (ContentCachingResponseWrapper) response;
        } else {
            return new ContentCachingResponseWrapper(response);
        }
    }
}