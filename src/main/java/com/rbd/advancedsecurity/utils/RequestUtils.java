package com.rbd.advancedsecurity.utils;
public class RequestUtils {}
/*
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rbd.advancedsecurity.exception.ApiException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.catalina.connector.Response;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;

import java.util.Map;
import java.util.function.BiConsumer;

import static java.time.LocalTime.now;
import static java.util.Collections.emptyMap;
import static org.apache.commons.lang3.exception.ExceptionUtils.getRootCauseMessage;
import static org.apache.logging.log4j.util.Strings.EMPTY;

public class RequestUtils {
    private static final BiConsumer<HttpServletResponse, Response> writeResponse =(httpServletResponse, response) -> {
        try {

        var outputStream = httpServletResponse.getOutputStream();
        new ObjectMapper().writeValue(outputStream, response);
        outputStream.flush();
    } catch (Exception exception) {

     throw new ApiException(exception.getMessage());}};

    public static Response getResponse(HttpServletRequest request, Map<?, ?> data, String message, HttpStatus status) {

        return new Response(now().toString(), status.value(), request.getRequestURI(), HttpStatus.valueOf(status.value()), message, EMPTY, data);
    }


       public static void handleErrorResponse(HttpServletRequest request, HttpServletResponse response, Exception exception) {
        if (exception instanceof AccessDeniedException) {
            var apiResponse = getErrorResponse (request, response, exception, FORBIDDEN);
            writeResponse.accept(response, apiResponse);
        }
    }

        private static Response getErrorResponse(HttpServletRequest request, HttpServletResponse response, Exception exception, HttpStatus status) { response.setContentType (APPLICATION_JSON_VALUE)
            {
                response.setStatus(status.value());
                return new Response(now().toString(), status.value(), request.getRequestURI(), HttpStatus.valueOf(status.value()), message:
                null, getRootCauseMessage(exception), emptyMap());
            }}


 */