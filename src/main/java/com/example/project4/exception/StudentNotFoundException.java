package com.example.project4.exception;

/** RuntimeException because it is a unchecked exception, compiler does not force us to try-catch or throw.
 * In springboot normally we use RuntimeException as we don't need try catch and we can maintain a clean code.
 */
public class StudentNotFoundException extends RuntimeException
{
    public StudentNotFoundException(String message)
    {
        super(message);
    }
}