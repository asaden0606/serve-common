package net.funbari.common.api.annotation

import jakarta.ws.rs.container.ContainerRequestContext
import jakarta.ws.rs.container.ContainerResponseContext
import jakarta.ws.rs.container.ContainerResponseFilter
import jakarta.ws.rs.ext.Provider
import java.io.IOException

@VoidTo200
@Provider
open class VoidTo200Filter : ContainerResponseFilter {

    @Throws(IOException::class)
    override fun filter(
        requestContext: ContainerRequestContext,
        responseContext: ContainerResponseContext
    ) {
        if (responseContext.status == 204) {
            responseContext.status = 200
        }
    }
}
