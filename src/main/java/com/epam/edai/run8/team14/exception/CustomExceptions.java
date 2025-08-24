package com.epam.edai.run8.team14.exception;

/**

 * Collection of custom exceptions used throughout the application

 */

public class CustomExceptions {

    /**

     * Exception for when a requested resource is not found

     */

    public static class ResourceNotFoundException extends RuntimeException {

        public ResourceNotFoundException(String message) {

            super(message);

        }

    }

    /**

     * Exception for when a time slot is already reserved

     */

    public static class SlotAlreadyReservedException extends RuntimeException {

        public SlotAlreadyReservedException(String message) {

            super(message);

        }

    }

    /**

     * Exception for when a user is not authorized to access a resource

     */

    public static class UnauthorizedAccessException extends RuntimeException {

        public UnauthorizedAccessException(String message) {

            super(message);

        }

    }

    /**

     * Exception for when a resource is busy or not available

     */

    public static class ResourceBusyException extends RuntimeException {

        public ResourceBusyException(String message) {

            super(message);

        }

    }

    /**

     * Exception for when a request has invalid parameters

     */

    public static class InvalidRequestException extends RuntimeException {

        public InvalidRequestException(String message) {

            super(message);

        }

    }

}

