package com.buildlaunchservice.BuildLaunchReserve.controller;

import java.net.URI;
import java.net.URISyntaxException;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.buildlaunchservice.BuildLaunchReserve.constant.ErrorCode;
import com.buildlaunchservice.BuildLaunchReserve.constant.SuccessResponseStatus;
import com.buildlaunchservice.BuildLaunchReserve.exception.RestApiException;
import com.buildlaunchservice.BuildLaunchReserve.model.requestDto.LogoutReqDto;
import com.buildlaunchservice.BuildLaunchReserve.model.requestDto.ReissueAccessTokenReqDto;
import com.buildlaunchservice.BuildLaunchReserve.model.responseDto.ReissueJwtTokenResDto;
import com.buildlaunchservice.BuildLaunchReserve.model.responseDto.LoginResDto;
import com.buildlaunchservice.BuildLaunchReserve.model.ResponseDto;

import org.springframework.web.bind.annotation.PutMapping;

import com.buildlaunchservice.BuildLaunchReserve.model.requestDto.UpdateMemberTeamAtSignInReqDto;
import com.buildlaunchservice.BuildLaunchReserve.service.AuthService;
import com.buildlaunchservice.BuildLaunchReserve.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "회원 인증과 인가", description = "회원 인증/인가 관련 API")
public class AuthController {
	private final AuthService authService;

	@Operation(summary = "OAuth Redirect Url", description = "센터에 따른 redirectUrl 반환")
	@GetMapping("/redirect-slack")
	public ResponseEntity<Object> redirectUrl(@RequestParam @NotEmpty String center) throws URISyntaxException {
		URI redirectUrl = authService.redirectUrl(center);
		HttpHeaders httpHeaders = new HttpHeaders();
		httpHeaders.setLocation(redirectUrl);
		return new ResponseEntity<>(httpHeaders, HttpStatus.SEE_OTHER);
	}

	@Operation(summary = "OAuth 로그인", description = "OAuth 로그인 API")
	@GetMapping("/login")
	public ResponseEntity<ResponseDto<LoginResDto>> login(HttpServletRequest request, HttpServletResponse response,
		@RequestParam @NotEmpty String code) {
		LoginResDto tokenSet = authService.login(code, response);
		return ResponseUtil.createSuccessResponse(SuccessResponseStatus.SUCCESS, tokenSet);
	}

	@Operation(summary = "추가 정보 기입", description = "회원가입 시 센터 정보 추가 기입")
	@PutMapping("/enroll/team")
	public ResponseEntity updateMemberTeamAtSignIn(HttpServletRequest request,
		@RequestBody UpdateMemberTeamAtSignInReqDto updateMemberTeamAtSignInReqDto) {
		Long memberId = Long.parseLong(request.getAttribute("memberId").toString());
		authService.updateMemberTeamAtSignIn(memberId, updateMemberTeamAtSignInReqDto.getName());
		return ResponseUtil.createSuccessResponse(SuccessResponseStatus.SUCCESS);
	}

	@Operation(summary = "로그아웃", description = "로그아웃")
	@PostMapping("/logout")
	public ResponseEntity logout(HttpServletRequest request, HttpServletResponse response,
		@RequestBody LogoutReqDto logoutReqDto) throws Exception {

		Long memberId = Long.parseLong(request.getAttribute("memberId").toString());

		Cookie[] cookies = request.getCookies();

		if (cookies == null) {
			throw new RestApiException(ErrorCode.INVALID_PARAMETER);
		}

		for (Cookie cookie : cookies) {
			if (cookie.getName().equals("rtk")) {
				authService.logout(cookie.getValue(), memberId, logoutReqDto.getClientDeviceId());
				break;
			}
		}

		ResponseCookie cookie = ResponseCookie
				.from("rtk", null)
				.httpOnly(true)
				.secure(true)
				.maxAge(0)
				.sameSite("None")
				.path("/auth/")
				.build();

		response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

		return ResponseUtil.createSuccessResponse();

	}

	@Operation(summary = "access token 재발급", description = "access token 만료시, refresh token을 통한 access token 재밝급")
	@PostMapping("/reissue")
	public ResponseEntity reissueAccessToken(HttpServletResponse response, HttpServletRequest request,
		@RequestBody ReissueAccessTokenReqDto reissueAccessTokenReqDto) throws Exception {

		String refreshToken = (String) request.getAttribute("rtk");

		if (refreshToken == null) {
			throw new RestApiException(ErrorCode.RTK_NOT_EXIST);
		}

		ReissueJwtTokenResDto reissueAccessTokenResDto = authService.reissueAccessToken(response,
			refreshToken, reissueAccessTokenReqDto.getClientDeviceId());

		return ResponseUtil.createSuccessResponse(reissueAccessTokenResDto);
	}

}
