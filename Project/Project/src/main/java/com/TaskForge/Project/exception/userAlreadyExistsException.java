package com.TaskForge.Project.exception;
public class userAlreadyExistsException extends RuntimeException {

    public userAlreadyExistsException(String message) {
        super(message);
    }
}
