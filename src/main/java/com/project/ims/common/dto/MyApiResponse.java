package com.project.ims.common.dto;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Setter
@Getter
public class MyApiResponse<T> {
    // Getters and Setters
    private boolean success;
    private String message;
    private T data;
    private List<String> errors;

    public MyApiResponse() {}

    public MyApiResponse(boolean success, String message, T data) {
        this.success = success;
        this.message = message;
        this.data = data;
    }

    public static <T> MyApiResponse<T> success(T data) {
        return new MyApiResponse<>(true, "Success", data);
    }

    public static <T> MyApiResponse<T> success(String message, T data) {
        return new MyApiResponse<>(true, message, data);
    }

    public static <T> MyApiResponse<T> error(String message) {
        MyApiResponse<T> response = new MyApiResponse<>();
        response.setSuccess(false);
        response.setMessage(message);
        return response;
    }

    public static <T> MyApiResponse<T> error(String message, List<String> errors) {
        MyApiResponse<T> response = new MyApiResponse<>();
        response.setSuccess(false);
        response.setMessage(message);
        response.setErrors(errors);
        return response;
    }

}
