//package com.epam.edai.run8.team14.exception;
//
//import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.http.converter.HttpMessageNotReadableException;
//import org.springframework.validation.FieldError;
//import org.springframework.web.bind.MethodArgumentNotValidException;
//import org.springframework.web.bind.annotation.ExceptionHandler;
//import org.springframework.web.bind.annotation.RestControllerAdvice;
//import com.epam.edai.run8.team14.exception.CustomExceptions.UnauthorizedAccessException;
//import java.time.LocalDateTime;
//import java.util.*;
//
//@RestControllerAdvice
//public class GlobalExceptionHandler {
//
//    @ExceptionHandler(ValidationException.class)
//    public ResponseEntity<Map<String, Object>> handleValidationException(ValidationException ex) {
//        Map<String, Object> response = new HashMap<>();
//        response.put("status", 400);
//        response.put("errors", ex.getErrors());
//        response.put("timestamp", System.currentTimeMillis());
//        return ResponseEntity.badRequest().body(response);
//    }
//
//    @ExceptionHandler(IllegalArgumentException.class)
//    public ResponseEntity<?> handleIllegalArgumentException(IllegalArgumentException ex) {
//        Map<String, String> errorResponse = new HashMap<>();
//        errorResponse.put("error", ex.getMessage());
//        return ResponseEntity.status(400).body(errorResponse);
//    }
//
//
////    @ExceptionHandler(MethodArgumentNotValidException.class)
////    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
////        Map<String, String> errors = new HashMap<>();
////
////        ex.getBindingResult().getAllErrors().forEach(error -> {
////            String fieldName = ((FieldError) error).getField();
////            String errorMessage = error.getDefaultMessage();
////            errors.put(fieldName, errorMessage);
////        });
////        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
////    }
//
//
//
//        // Validation Exception Handling: @Valid failures
//        @ExceptionHandler(MethodArgumentNotValidException.class)
//        public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
//            // Extract field errors
//            List<FieldError> fieldErrors = ex.getBindingResult().getFieldErrors();
//
//            // Focus on the _first_ validation error (deep focus for formatted response)
//            String message = fieldErrors.isEmpty()
//                    ? "Validation failed"
//                    : fieldErrors.get(0).getDefaultMessage(); // Retrieve specific message for the first error
//
//            // Return response with only one key: "message"
//            Map<String, String> response = Collections.singletonMap("message", message);
//            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
//        }
//
//        // Default Exception Handling: For uncaught exceptions
//        @ExceptionHandler(Exception.class)
//        public ResponseEntity<Map<String, String>> handleAllExceptions(Exception ex) {
//            String message = "An unexpected error occurred: " + ex.getMessage();
//            Map<String, String> response = Collections.singletonMap("message", message);
//            return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
//        }
//
//
//    public static class ErrorResponse {
//
//        //private final LocalDateTime timestamp;
//        private final int status;
//        //private final String error;
//        private final String message;
//
//        public ErrorResponse(HttpStatus status, String message) {
//           // this.timestamp = LocalDateTime.now();
//            this.status = status.value();
//            //this.error = status.getReasonPhrase();
//            this.message = message;
//        }
//
//       // public LocalDateTime getTimestamp() {
//        //    return timestamp;
//        //}
//
//        public int getStatus() {
//            return status;
//        }
//
//        //public String getError() {
//         //   return error;
//        //}
//
//        public String getMessage() {
//            return message;
//        }
//    }
//
//    @ExceptionHandler(CustomExceptions.ResourceNotFoundException.class)
//    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(CustomExceptions.ResourceNotFoundException ex) {
//        ErrorResponse errorResponse = new ErrorResponse(HttpStatus.NOT_FOUND, ex.getMessage());
//        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);
//    }
//
//    @ExceptionHandler(CustomExceptions.SlotAlreadyReservedException.class)
//    public ResponseEntity<ErrorResponse> handleSlotAlreadyReservedException(CustomExceptions.SlotAlreadyReservedException ex) {
//        ErrorResponse errorResponse = new ErrorResponse(HttpStatus.CONFLICT, ex.getMessage());
//        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
//    }
//
//    @ExceptionHandler(CustomExceptions.ResourceBusyException.class)
//    public ResponseEntity<ErrorResponse> handleResourceBusyException(CustomExceptions.ResourceBusyException ex) {
//        ErrorResponse errorResponse = new ErrorResponse(HttpStatus.CONFLICT, ex.getMessage());
//        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);
//    }
//
//    @ExceptionHandler(CustomExceptions.InvalidRequestException.class)
//    public ResponseEntity<ErrorResponse> handleInvalidRequestException(CustomExceptions.InvalidRequestException ex) {
//        ErrorResponse errorResponse = new ErrorResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
//        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);
//    }
//
////    @ExceptionHandler(Exception.class)
////    public ResponseEntity<ErrorResponse> handleAllExceptions(Exception ex) {
////        ErrorResponse errorResponse = new ErrorResponse(
////                HttpStatus.INTERNAL_SERVER_ERROR,
////                "An unexpected error occurred: " + ex.getMessage()
////        );
////        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);
////    }
//
//    @ExceptionHandler(UnauthorizedAccessException.class)
//    public ResponseEntity<Map<String, String>> handleUnauthorizedAccessException(UnauthorizedAccessException ex) {
//        Map<String, String> errorResponse = new HashMap<>();
//        errorResponse.put("message", "Missing Authorization token");
//        return ResponseEntity.status(401).body(errorResponse);
//    }
//
//    @ExceptionHandler(HttpMessageNotReadableException.class)
//    public ResponseEntity<Map<String,String>> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
//        Throwable cause = ex.getCause();
//        Map<String, String> errorResponse = new HashMap<>();
//        if (cause instanceof UnrecognizedPropertyException unrecognizedPropertyException) {
//            errorResponse.put("message", "Unknown field " +unrecognizedPropertyException.getPropertyName()+" in the request.");
//            return ResponseEntity.status(400).body(errorResponse);
//        }
//        errorResponse.put("message", ex.getMessage());
//        return ResponseEntity.status(400).body(errorResponse);
//    }
//}

// Final samana code

package com.epam.edai.run8.team14.exception;

import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;

import org.springframework.http.HttpStatus;

import org.springframework.http.ResponseEntity;

import org.springframework.http.converter.HttpMessageNotReadableException;

import org.springframework.validation.FieldError;

import org.springframework.web.bind.MethodArgumentNotValidException;

import org.springframework.web.bind.annotation.ExceptionHandler;

import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.epam.edai.run8.team14.exception.CustomExceptions.UnauthorizedAccessException;

import java.time.LocalDateTime;

import java.util.*;

@RestControllerAdvice

public class GlobalExceptionHandler {

    @ExceptionHandler(ValidationException.class)

    public ResponseEntity<Map<String, Object>> handleValidationException(ValidationException ex) {

        Map<String, Object> response = new HashMap<>();

        response.put("status", 400);

        response.put("errors", ex.getErrors());

        response.put("timestamp", System.currentTimeMillis());

        return ResponseEntity.badRequest().body(response);

    }

    @ExceptionHandler(IllegalArgumentException.class)

    public ResponseEntity<?> handleIllegalArgumentException(IllegalArgumentException ex) {

        Map<String, String> errorResponse = new HashMap<>();

        errorResponse.put("error", ex.getMessage());

        return ResponseEntity.status(400).body(errorResponse);

    }


//    @ExceptionHandler(MethodArgumentNotValidException.class)

//    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {

//        Map<String, String> errors = new HashMap<>();

//

//        ex.getBindingResult().getAllErrors().forEach(error -> {

//            String fieldName = ((FieldError) error).getField();

//            String errorMessage = error.getDefaultMessage();

//            errors.put(fieldName, errorMessage);

//        });

//        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);

//    }


    // Validation Exception Handling: @Valid failures

    @ExceptionHandler(MethodArgumentNotValidException.class)

    public ResponseEntity<Map<String, String>> handleValidationExceptions(MethodArgumentNotValidException ex) {

        // Extract field errors

        List<FieldError> fieldErrors = ex.getBindingResult().getFieldErrors();

        // Focus on the _first_ validation error (deep focus for formatted response)

        String message = fieldErrors.isEmpty()

                ? "Validation failed"

                : fieldErrors.get(0).getDefaultMessage(); // Retrieve specific message for the first error

        // Return response with only one key: "message"

        Map<String, String> response = Collections.singletonMap("message", message);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);

    }


    public static class ErrorResponse {

        //private final LocalDateTime timestamp;

//        private final int status;

        //private final String error;

        private final String message;

        public ErrorResponse(String message) {

            // this.timestamp = LocalDateTime.now();

//            this.status = status.value();

            //this.error = status.getReasonPhrase();

            this.message = message;

        }

        // public LocalDateTime getTimestamp() {

        //    return timestamp;

        //}


        //public String getError() {

        //   return error;

        //}

        public String getMessage() {

            return message;

        }

    }

    @ExceptionHandler(CustomExceptions.ResourceNotFoundException.class)

    public ResponseEntity<ErrorResponse> handleResourceNotFoundException(CustomExceptions.ResourceNotFoundException ex) {

        ErrorResponse errorResponse = new ErrorResponse(ex.getMessage());

        return new ResponseEntity<>(errorResponse, HttpStatus.NOT_FOUND);

    }

    @ExceptionHandler(CustomExceptions.SlotAlreadyReservedException.class)

    public ResponseEntity<ErrorResponse> handleSlotAlreadyReservedException(CustomExceptions.SlotAlreadyReservedException ex) {

        ErrorResponse errorResponse = new ErrorResponse(ex.getMessage());

        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);

    }

    @ExceptionHandler(CustomExceptions.ResourceBusyException.class)

    public ResponseEntity<ErrorResponse> handleResourceBusyException(CustomExceptions.ResourceBusyException ex) {

        ErrorResponse errorResponse = new ErrorResponse(ex.getMessage());

        return new ResponseEntity<>(errorResponse, HttpStatus.CONFLICT);

    }

    @ExceptionHandler(CustomExceptions.InvalidRequestException.class)

    public ResponseEntity<ErrorResponse> handleInvalidRequestException(CustomExceptions.InvalidRequestException ex) {

        ErrorResponse errorResponse = new ErrorResponse(ex.getMessage());

        return new ResponseEntity<>(errorResponse, HttpStatus.BAD_REQUEST);

    }

//    @ExceptionHandler(Exception.class)

//    public ResponseEntity<ErrorResponse> handleAllExceptions(Exception ex) {

//        ErrorResponse errorResponse = new ErrorResponse(

//                HttpStatus.INTERNAL_SERVER_ERROR,

//                "An unexpected error occurred: " + ex.getMessage()

//        );

//        return new ResponseEntity<>(errorResponse, HttpStatus.INTERNAL_SERVER_ERROR);

//    }

    @ExceptionHandler(UnauthorizedAccessException.class)

    public ResponseEntity<Map<String, String>> handleUnauthorizedAccessException(UnauthorizedAccessException ex) {

        Map<String, String> errorResponse = new HashMap<>();

        errorResponse.put("message", "Missing Authorization token");

        return ResponseEntity.status(401).body(errorResponse);

    }

    @ExceptionHandler(HttpMessageNotReadableException.class)

    public ResponseEntity<Map<String,String>> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {

        Throwable cause = ex.getCause();

        Map<String, String> errorResponse = new HashMap<>();

        if (cause instanceof UnrecognizedPropertyException unrecognizedPropertyException) {

            errorResponse.put("message", "Unknown field " +unrecognizedPropertyException.getPropertyName()+" in the request.");

            return ResponseEntity.status(400).body(errorResponse);

        }

        errorResponse.put("message", ex.getMessage());

        return ResponseEntity.status(400).body(errorResponse);

    }

    // Default Exception Handling: For uncaught exceptions

    @ExceptionHandler(Exception.class)

    public ResponseEntity<Map<String, String>> handleAllExceptions(Exception ex) {

        String message = "An unexpected error occurred: " + ex.getMessage();

        Map<String, String> response = Collections.singletonMap("message", message);

        return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);

    }

}

