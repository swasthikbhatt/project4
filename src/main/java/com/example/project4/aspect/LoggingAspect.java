package com.example.project4.aspect;

import com.example.project4.entity.Student;
import com.example.project4.exception.StudentNotFoundException;
import jakarta.annotation.PostConstruct;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Order(1)      // lower number runs first (outermost)
public class LoggingAspect // Here LoggingAspect is called proxy and StudentService called Target as we intercept Target using the proxy.
{
    @PostConstruct
    public void init()
    {
        System.out.println(">>> LoggingAspect bean created");
    }

    @Before("execution(* com.example.project4.service.*.*(..))")
    public void logBeforeAllServiceMethodExecution(JoinPoint jp)
    {
        // Pointcut is the rule you write, and it says where. Join point is the actual moment at runtime when the advice runs.
        // "execution(* com.example.project4.service.*.*(..))" -> When you write this, you attach the advice to a pointcut. You don't list individual methods.
        // when the app is running and some method is called, Spring checks the rule and finds a match. That specific call to getStudentById() is the join point, and the advice runs there.
        System.out.println(">>> Intercepting " + jp.getSignature().getDeclaringTypeName() + "." + jp.getSignature().getName());
    }

    // Use (..), which means "any arguments".
    // Either write the full package name (for example: com.example.project4.entity.Student) or use * for the return type.
    @Before("execution(* com.example.project4.service.StudentService.getStudentById(..))")
    public void logBeforeMethodExecution(JoinPoint jp)
    {
        Object[] args = jp.getArgs();      // an array of Objects
        Long id = (Long) args[0];          // you must pick the item and cast it yourself
        System.out.println("Searching student with id " + id);
        System.out.println(">>> Aspect is intercepting StudentService.getStudentById()");
    }

    @Pointcut("execution(* com.example.project4.service.StudentService.get*(..)) || execution(* com.example.project4.service.StudentService.update*(..))")
    public void writeOperations() {}

    // Reuse a name
    @Before("writeOperations()")
    public void logWrite(JoinPoint jp)
    {
        System.out.println(">>> WRITE: " + jp.getSignature().getName());
    }

    /* within selects methods by the class or package they belong to, and nothing else. It cannot look at the method name, arguments or return type.
       Eg: within(com.example.project4.service..*)
       This reads as: "any method inside any class in the service package or its sub-packages".

       execution: filter by the method's signature
       execution can check the class and the method's return type, name, parameters and modifier.
       Eg: execution(* com.example.project4.service.StudentService.get*(..))
       This reads as: "any return type, in StudentService, name starting with get, any arguments".
     */
    @Pointcut("within(com.example.project4.service..*)")
    public void serviceLayer() {}

    @Pointcut("execution(* com.example.project4.service.StudentService.get*(..))")
    public void readOperations() {}

    // Combine names
    @Before("serviceLayer() && !readOperations()")
    public void logNonReads(JoinPoint jp)
    {
        System.out.println(">>> NON-READ: " + jp.getSignature().getName());
    }

    /* There are two parts connected by one name:
       args(id) in the pointcut says: "this method has one argument. Call it id."
       Long id in the advice method says: "give me that argument here, as a Long."
       Spring matches them by name, so id in the pointcut and id in the parameter list must be spelled the same.
     */
    @Before("execution(* com.example.project4.service.StudentService.getStudentById(..)) && args(id)")
    public void logId(Long id)
    {
        System.out.println(">>> Fetching student with id " + id);
    }

    // Read the return value
    // returning = "result" tells Spring: "after the method finishes successfully, take the value it returned and give it to my advice method under the name result."
    @AfterReturning(pointcut = "readOperations()", returning = "result")
    public void logResult(JoinPoint jp, Student result)
    {
        System.out.println(">>> RESULT: " + result);
        System.out.println(">>> RESULT: " + result.getFirstName());
        System.out.println(">>> " + jp.getSignature().getName() + " returned a result");
        // Controller -> AOP -> SERVICE
        // Even if you modify the return from service and return in aop, controller get the return from service only, AOP can't modify it.
    }

    // Read the exception : StudentNotFoundException case u can test.
    @AfterThrowing(pointcut = "serviceLayer()", throwing = "ex")
    public void logError(JoinPoint jp, Exception ex)
    {
        System.out.println(">>> " + jp.getSignature().getName() + " failed: " + ex.getMessage());
    }

    @Pointcut("execution(* com.example.project4.service.StudentService.getStudentById(..))")
    public void getById() {}

    // This like a finally block, once exception comes @AfterThrowing will get called then @After will get called.
    @After("getById()")
    public void always(JoinPoint jp)
    {
        System.out.println(">>> After: finished " + jp.getSignature().getName());
    }


    // ProceedingJpointPoint is a child class of JointPoint class.
    @Around("execution(* com.example.project4.service.StudentService.getStudentById(..))")
    public Student logUsingAround(ProceedingJoinPoint proceedingJoinPoint) throws Throwable
    {
        Object[] args = proceedingJoinPoint.getArgs();      // an array of Objects
        Long id = (Long) args[0];          // you must pick the item and cast it yourself
        System.out.println("Searching student with id " + id);
        System.out.println(">>> Around before is intercepting StudentService.getStudentById()");
        Student s;
        try
        {
            s = (Student) proceedingJoinPoint.proceed();
            s.setLastName(s.getLastName() + " Modified using @Around @Aspect in LoggingAspect.java");
            System.out.println(">>> Around after is intercepting StudentService.getStudentById()");
            return s;

        }
        catch (Exception e)
        {
            System.out.println(">>> Exception: " + e.getMessage());
            throw e;
        }
        finally
        {
            System.out.println(">>> Finally");
        }

        // roceedingJoinPoint.proceed(); if we just do like this around will consume the output from service and won't retur anything to controller so u will not get any output in postman.
        // So take the output store it and then return it to controller.
        // NOTE U CAN MODIFY THE RETURN FROM SERVICE USING AROUND UNLIKE AFTER & AFTERRETURNING AND GIVE IT TO CONTROLLER.
    }

    @Around("serviceLayer()")
    public Object timeIt(ProceedingJoinPoint pjp) throws Throwable
    {
        long start = System.currentTimeMillis();
        try
        {
            return pjp.proceed();            // runs the real method; skip this and it never runs
        }
        finally
        {
            System.out.println(">>> " + pjp.getSignature().getName() + " took " + (System.currentTimeMillis() - start) + " ms");
        }
    }

    // @annotation() – Pointcut Designator
    // Meaning: @annotation() matches method executions where the method has a particular annotation.
    // @annotation() checks whether the method being executed has the specified annotation.
    // Here, Spring AOP checks whether the method has @Transactional.
    // - If present → Execute the advice.
    // - If absent → Don't execute the advice.
    @Before("@annotation(org.springframework.transaction.annotation.Transactional)")
    public void logBefore()
    {
        System.out.println(">> Aspect: Before @annotation() – Pointcut Designator : Transactional method is executing!");
    }

    @Around("@annotation(retryOperation)")
    public Object retry(ProceedingJoinPoint pjp, RetryOperation retryOperation) throws Throwable
    {
        int maxAttempts = retryOperation.maxAttempts();
        for (int attempt = 1; attempt <= maxAttempts; attempt++)
        {
            try
            {
                System.out.println("Attempt: " + attempt);
                return pjp.proceed();
            }
            catch (StudentNotFoundException e)
            {
                System.out.println("Attempt " + attempt + " failed: " + e.getMessage());
                if (attempt == maxAttempts) throw e;
            }
        }
        throw new IllegalStateException("Retry failed");
    }

    // Method level
    // Definition: args() is a Pointcut Designator that matches method executions based on the actual runtime types of the arguments passed to the method.
    @Before("execution(* com.example.project4.service..*(..)) && args(java.lang.Long)")
    public void logLongArguments()
    {
        System.out.println(">>> Method received a Long argument");
    }

    // Method level
    // I will intercept if a method has a parameter and that prameter has this annotaion
    // Here method legacyProjectInfo(LegacyProject legacyProject) has parameter LegacyProject and that parameter LegacyProject has @Deprecated annotation.
    @Before("execution(* com.example.project4.service..*(..)) && @args(java.lang.Deprecated)")
    public void logDeprecatedArgument()
    {
        System.out.println(">>> Deprecated argument received!");
    }

    // this() pointcut designators
    // this() checks the Spring AOP proxy object.
    // This matches when the Spring AOP proxy is an instance of StudentService.
    @Before("this(com.example.project4.service.StudentService)")
    public void checkProxy()
    {
        System.out.println(">>> Proxy implements StudentService");
    }

    // target() pointcut designators
    // target() checks the actual target object (your original Spring bean).
    // This matches method executions where the actual target object is an instance of StudentServiceImpl.
    @Before("target(com.example.project4.service.impl.StudentServiceImpl)")
    public void checkTarget()
    {
        System.out.println(">>> Actual target is StudentServiceImpl");
    }
}