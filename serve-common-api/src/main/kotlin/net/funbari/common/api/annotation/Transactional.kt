package net.funbari.common.api.annotation

import jakarta.ws.rs.NameBinding
import java.lang.annotation.Inherited

@Inherited
@NameBinding
@Retention(AnnotationRetention.RUNTIME)
@Target(AnnotationTarget.CLASS, AnnotationTarget.FUNCTION)
annotation class Transactional
