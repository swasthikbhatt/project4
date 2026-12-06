package com.example.project4.exception;

public class ParentNotFoundException extends  RuntimeException
{
    public ParentNotFoundException(String message)
    {
        super(message);
    }
}