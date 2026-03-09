package com.iglesia;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * Aspecto para logging automático de métodos en controladores.
 * Implementa AOP para separar el logging del código de negocio.
 */
@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Loggear antes de ejecutar cualquier método en controladores de persona.
     */
    @Before("execution(* com.iglesia.PersonController.*(..))")
    public void logBefore(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        
        logger.info("[AOP] Antes de ejecutar: {}.{}()", className, methodName);
        
        // Loggear argumentos (solo si hay parámetros)
        Object[] args = joinPoint.getArgs();
        if (args != null && args.length > 0) {
            try {
                logger.debug("[AOP] Argumentos: {}", objectMapper.writeValueAsString(args));
            } catch (Exception e) {
                logger.debug("[AOP] No se pudieron serializar los argumentos");
            }
        }
    }

    /**
     * Loggear después de ejecutar cualquier método en controladores de persona.
     */
    @AfterReturning(pointcut = "execution(* com.iglesia.PersonController.*(..))", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        
        logger.info("[AOP] Después de ejecutar: {}.{}()", className, methodName);
        
        // Loggear resultado (si no es null)
        if (result != null) {
            try {
                logger.debug("[AOP] Resultado: {}", objectMapper.writeValueAsString(result));
            } catch (Exception e) {
                logger.debug("[AOP] No se pudo serializar el resultado");
            }
        }
    }
}

