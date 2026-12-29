package SpringAOP;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

//五种通知执行顺序（正常情况）
/*@Around 前 → @Before → 目标方法 → @AfterReturning → @After → @Around 后*/


/*
五种通知执行顺序（异常情况下）
@Around 前 → @Before → 目标方法抛异常 → @AfterThrowing → @After → @Around 后
*/

@Aspect
@Component
public class AopTemplate {

    // 统一定义切点，方便复用
    @Pointcut("execution(* com.example.service..*.*(..))")
    public void pointcut() {}

    // ==================== 1. 前置通知 @Before ====================
    // 执行时机：目标方法执行之前
    // 参数：JoinPoint 可选，需要获取方法信息时才加
    @Before("pointcut()")
    public void before(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        System.out.println("【@Before】方法执行前：" + methodName);
    }

    // ==================== 2. 后置通知 @After ====================
    // 执行时机：目标方法执行之后（无论正常返回还是抛异常，都会执行）
    // 参数：JoinPoint 可选
    @After("pointcut()")
    public void after(JoinPoint joinPoint) {
        System.out.println("【@After】方法执行后（无论是否异常）");
    }

    // ==================== 3. 返回通知 @AfterReturning ====================
    // 执行时机：目标方法正常返回之后（抛异常则不会执行）
    // 参数：Object result 可选，需要获取返回值时才加，名字要和 returning 一致
    @AfterReturning(pointcut = "pointcut()", returning = "result")
    public void afterReturning(JoinPoint joinPoint, Object result) {
        System.out.println("【@AfterReturning】返回值：" + result);
    }

    // ==================== 4. 异常通知 @AfterThrowing ====================
    // 执行时机：目标方法抛出异常之后（正常返回则不会执行）
    // 参数：Exception ex 可选，需要获取异常信息时才加，名字要和 throwing 一致
    @AfterThrowing(pointcut = "pointcut()", throwing = "ex")
    public void afterThrowing(JoinPoint joinPoint, Exception ex) {
        System.out.println("【@AfterThrowing】异常信息：" + ex.getMessage());
    }

    // ==================== 5. 环绕通知 @Around ====================
    // 执行时机：目标方法执行前后都能拦截（功能最强大，也最常用）
    // 参数：ProceedingJoinPoint 必须加，必须调用 proceed()，否则目标方法不会执行
    @Around("pointcut()")
    public Object around(ProceedingJoinPoint joinPoint) throws Throwable {
        System.out.println("【@Around】方法执行前");

        // 必须调用，否则目标方法不会执行
        Object result = joinPoint.proceed();

        System.out.println("【@Around】方法执行后，返回值：" + result);
        return result;
    }
}