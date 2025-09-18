package com.buildlaunchservice.BuildLaunchReserve.exception;

import java.util.NoSuchElementException;

import com.buildlaunchservice.BuildLaunchReserve.constant.ErrorCode;
import com.buildlaunchservice.BuildLaunchReserve.model.ResponseDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

	@ExceptionHandler(RestApiException.class)
	public <T> ResponseEntity<ResponseDto<T>> handleCustomException(final RestApiException e) {
		final ErrorCode errorCode = e.getErrorCode();
		e.printStackTrace();
		ResponseDto<T> dto = ResponseDto.<T>builder()
			.successOrNot(false)
			.statusCode(errorCode.getStatusCode().toString())
			.message(e.getMessage())
			.data(null)
			.build();
		return new ResponseEntity<>(dto, errorCode.getHttpStatus());
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public <T> ResponseEntity<ResponseDto<T>> handleIllegalArgument(final IllegalArgumentException e) {
		final ErrorCode errorCode = ErrorCode.INVALID_PARAMETER;
		e.printStackTrace();
		ResponseDto<T> dto = ResponseDto.<T>builder()
			.successOrNot(false)
			.statusCode(errorCode.getStatusCode())
			.message(errorCode.getMessage())
			.data(null)
			.build();
		return new ResponseEntity<>(dto, errorCode.getHttpStatus());
	}

	@ExceptionHandler(NoSuchElementException.class)
	public <T> ResponseEntity<ResponseDto<T>> handleNoSuchElement(final NoSuchElementException e) {
		final ErrorCode errorCode = ErrorCode.RESOURCE_NOT_FOUND;
		e.printStackTrace();
		ResponseDto<T> dto = ResponseDto.<T>builder()
			.successOrNot(false)
			.statusCode(errorCode.getStatusCode())
			.message(errorCode.getMessage())
			.data(null)
			.build();
		return new ResponseEntity<>(dto, errorCode.getHttpStatus());
	}

	@ExceptionHandler({Exception.class})
	public <T> ResponseEntity<ResponseDto<T>> handleAllException(final Exception ex) {
		final ErrorCode errorCode = ErrorCode.INTERNAL_SERVER_ERROR;
		ex.printStackTrace();
		ResponseDto<T> dto = ResponseDto.<T>builder()
			.successOrNot(false)
			.statusCode(errorCode.getStatusCode().toString())
			.message(errorCode.getMessage())
			.data(null)
			.build();
		return new ResponseEntity<>(dto, errorCode.getHttpStatus());
	}
}