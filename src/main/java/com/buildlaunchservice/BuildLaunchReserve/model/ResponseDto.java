package com.buildlaunchservice.BuildLaunchReserve.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResponseDto<T> {

	private boolean successOrNot;
	private String statusCode;
	private String message;
	private T data;

}
