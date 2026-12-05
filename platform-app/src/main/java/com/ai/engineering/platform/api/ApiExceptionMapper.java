package com.ai.engineering.platform.api;

import com.ai.engineering.platform.common.ApiError;
import com.ai.engineering.platform.exception.ConflictException;
import com.ai.engineering.platform.exception.NotFoundException;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

@Provider
public class ApiExceptionMapper implements ExceptionMapper<Exception> {

    @Override
    public Response toResponse(Exception exception) {
        if (exception instanceof NotFoundException) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(ApiError.of("RESOURCE_NOT_FOUND", exception.getMessage())).build();
        }
        if (exception instanceof ConflictException) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(ApiError.of("RESOURCE_CONFLICT", exception.getMessage())).build();
        }
        if (exception instanceof ConstraintViolationException) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(ApiError.of("VALIDATION_ERROR", exception.getMessage())).build();
        }
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(ApiError.of("INTERNAL_ERROR", "An unexpected error occurred")).build();
    }
}
