package com.example.jwt_authentication;

public class InvalidRefreshTokenException  extends  RuntimeException{
    public InvalidRefreshTokenException(String message) {
        super(message);
    }

}
