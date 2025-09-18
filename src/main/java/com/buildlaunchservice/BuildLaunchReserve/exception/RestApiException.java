package com.buildlaunchservice.BuildLaunchReserve.exception;

import com.buildlaunchservice.BuildLaunchReserve.constant.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
@Getter
@RequiredArgsConstructor
public class RestApiException extends RuntimeException {

	private ErrorCode errorCode;

	public RestApiException(ErrorCode e) {
		super(e.getMessage());
		this.errorCode = e;
	}

	public RestApiException(ErrorCode e, String additionalMessage) {
		super(e.getMessage() + " " + additionalMessage);
		this.errorCode = e;
	}

}