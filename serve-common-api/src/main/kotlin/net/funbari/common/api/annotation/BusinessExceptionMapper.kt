package net.funbari.common.api.annotation

import jakarta.ws.rs.core.MediaType
import jakarta.ws.rs.core.Response
import jakarta.ws.rs.ext.ExceptionMapper
import jakarta.ws.rs.ext.Provider
import net.funbari.common.exceptions.BusinessException
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger

@Provider
open class BusinessExceptionMapper : ExceptionMapper<BusinessException> {
    companion object {
        private val logger: Logger = LogManager.getLogger(BusinessExceptionMapper::class.java)
    }

    override fun toResponse(exception: BusinessException): Response {
        logger.warn("Business Exception: {}", exception.message)
        return Response.status(Response.Status.BAD_REQUEST)
            .entity(exception.message)
            .type("${MediaType.TEXT_PLAIN};charset=UTF-8")
            .build()
    }
}
