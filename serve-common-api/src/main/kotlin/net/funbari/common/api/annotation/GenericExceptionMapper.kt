package net.funbari.common.api.annotation

import jakarta.ws.rs.WebApplicationException
import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import jakarta.ws.rs.ext.ExceptionMapper
import jakarta.ws.rs.ext.Provider
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger

@Provider
open class GenericExceptionMapper : ExceptionMapper<Throwable> {
    companion object {
        private val logger: Logger = LogManager.getLogger(GenericExceptionMapper::class.java)
    }

    override fun toResponse(exception: Throwable): Response {
        if (exception is WebApplicationException) {
            return exception.response
        }

        logger.error("Unhandled Exception: {}", exception.message, exception)
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
            .entity("{\"error\": \"Internal Server Error\"}")
            .type("${MediaType.APPLICATION_JSON};charset=UTF-8")
            .build()
    }
}
