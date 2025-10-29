package utils;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
public class LoggingAspect {
    private static final Logger LOGGER = LogManager.getLogger(LoggingAspect.class);

    @Before("execution(* utils.ValidationAdvice.*(..)) || execution(* repositories..*(..)) || execution(* controllers..*(..))")
    public void logBefore(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();
        if (args.length > 0) {
            LOGGER.info("Call '{}' with arguments: {}", methodName, Arrays.toString(args));
        } else {
            LOGGER.info("Call '{}'", methodName);
        }
    }

    @AfterReturning(pointcut = "execution(* utils.ValidationAdvice.*(..)) || execution(* repositories..*(..)) || execution(* controllers..*(..))", returning = "result")
    public void logAfter(JoinPoint joinPoint, Object result) {
        String methodName = joinPoint.getSignature().getName();
        if (result == null) {
            LOGGER.info("End '{}'", methodName);
        }
        else {
            LOGGER.info("End '{}', returned: {}", methodName, result);
        }

    }
}
