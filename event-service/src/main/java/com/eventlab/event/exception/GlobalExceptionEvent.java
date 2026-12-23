package com.eventlab.event.exception;

import com.eventlab.event.Dto.ErrorResponseDto;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;

@RestControllerAdvice
public class GlobalExceptionEvent {


	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponseDto> handleGeneric(
			Exception ex,
			WebRequest request) {

		return buildResponse(
				HttpStatus.INTERNAL_SERVER_ERROR,
				"Si è verificato un errore interno del server",
				request
		);
	}

	@ExceptionHandler(EntityNotFoundException.class)
	public ResponseEntity<ErrorResponseDto> handleNotFound(
			EntityNotFoundException ex,
			WebRequest request) {

		return buildResponse(
				HttpStatus.NOT_FOUND,
				ex.getMessage(),
				request
		);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ErrorResponseDto> handleValidation(
			MethodArgumentNotValidException ex,
			WebRequest request) {

		String message = ex.getBindingResult()
				.getFieldErrors()
				.stream()
				.map(error -> error.getField() + ": " + error.getDefaultMessage())
				.findFirst()
				.orElse("Dati inseriti non validi");

		return buildResponse(
				HttpStatus.BAD_REQUEST,
				message,
				request
		);
	}
	@ExceptionHandler(DuplicateEventException.class)
	public ResponseEntity<ErrorResponseDto> handleDuplicateEvent(
			DuplicateEventException ex,
			WebRequest request) {

		return buildResponse(
				HttpStatus.CONFLICT,
				ex.getMessage(),
				request
		);
	}

	private ResponseEntity<ErrorResponseDto> buildResponse(
			HttpStatus status,
			String message,
			WebRequest request) {

		ErrorResponseDto error = new ErrorResponseDto(
				LocalDateTime.now(),
				status.value(),
				status.getReasonPhrase(),
				message,
				request.getDescription(false).replace("uri=", "")
		);

		return ResponseEntity.status(status).body(error);
	}

	@ExceptionHandler(InvalidCapacityException.class)
	public ResponseEntity<ErrorResponseDto> handleInvalidCapacity(
			InvalidCapacityException ex,
			WebRequest request) {

		return buildResponse(
				HttpStatus.CONFLICT,
				ex.getMessage(),
				request
		);
	}

	@ExceptionHandler(BookingServiceUnavailableException.class)
	public ResponseEntity<ErrorResponseDto> handleBookingUnavailable(
			BookingServiceUnavailableException ex,
			WebRequest request) {

		return buildResponse(
				HttpStatus.SERVICE_UNAVAILABLE,
				ex.getMessage(),
				request
		);
	}

	@ExceptionHandler(BookingServiceException.class)
	public ResponseEntity<ErrorResponseDto> handleBookingServiceError(
			BookingServiceException ex,
			WebRequest request) {

		return buildResponse(
				HttpStatus.BAD_GATEWAY,
				ex.getMessage(),
				request
		);
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ErrorResponseDto> handleIllegalArgument(
			IllegalArgumentException ex,
			WebRequest request) {

		return buildResponse(
				HttpStatus.BAD_REQUEST,
				ex.getMessage(),
				request
		);
	}

}
