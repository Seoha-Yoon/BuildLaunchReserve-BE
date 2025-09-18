package com.buildlaunchservice.BuildLaunchReserve.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.buildlaunchservice.BuildLaunchReserve.model.responseDto.RetrieveMemberInfoResDto;
import com.buildlaunchservice.BuildLaunchReserve.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/health-check")
@RequiredArgsConstructor
@Tag(name = "회원 인증과 인가", description = "회원 인증/인가 관련 API")
public class HealthCheckController {

	@Operation(summary = "Health Check", description = "HealthCheck")
	@GetMapping("")
	public ResponseEntity retrieveMemberInfo(HttpServletRequest request) {
		return ResponseUtil.createSuccessResponse();
	}
}
