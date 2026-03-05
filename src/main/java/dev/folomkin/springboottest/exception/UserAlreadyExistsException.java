package dev.folomkin.springboottest.exception;

public class UserAlreadyExistsException extends RuntimeException {

    public UserAlreadyExistsException(String message) {
        super(message);
    }

    // Опционально: конструктор с причиной
    public UserAlreadyExistsException(String message, Throwable cause) {
        super(message, cause);
    }

    // Или даже более конкретный:
    // public UserAlreadyExistsException(String email) {
    //     super("User with email " + email + " already exists");
    // }
}