package com.buildlaunchservice.BuildLaunchReserve.auth;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletResponse;

import com.buildlaunchservice.BuildLaunchReserve.model.RedisRefreshTokenDataDto;
import com.buildlaunchservice.BuildLaunchReserve.model.responseDto.ReissueJwtTokenResDto;
import com.buildlaunchservice.BuildLaunchReserve.repository.RedisRepository;
import com.buildlaunchservice.BuildLaunchReserve.service.AuthService;
import com.buildlaunchservice.BuildLaunchReserve.util.JwtUtil;

@SpringBootTest
public class AuthServiceTest {

	@Autowired
	private AuthService authService;
	@Autowired
	private RedisRepository redisRepository;
	@Autowired
	private JwtUtil jwtUtil;

	private Long memberId = 1L;
	private String clientDeviceId = "asfasdjkkfjadhadsfas-adfdasf-asdfasdfa";

	@DisplayName("refreshToken을 생성하고 Redis에 저장한다.")
	@Test
	public void refreshTokenTest() throws Exception {

		String accessToken = jwtUtil.createAccessToken(memberId, false);
		String refreshToken = authService.createInitialRefreshToken(memberId, clientDeviceId);
		System.out.printf(refreshToken);
		RedisRefreshTokenDataDto redisRefreshTokenDataDto = redisRepository.findMemberIdByToken(refreshToken).get();

		Assertions.assertThat(redisRefreshTokenDataDto.getMemberId()).isEqualTo(memberId);
		Assertions.assertThat(redisRefreshTokenDataDto.getClientDeviceId()).isEqualTo(clientDeviceId);
		redisRepository.deleteRefreshToken(refreshToken);
	}

	@DisplayName("atk,rtk를 받아 rtk를 조회하고 atk를 재발급한다.")
	@Test
	public void reissueAccessTokenTest() throws Exception {

		String accessToken = jwtUtil.createAccessToken(memberId, false);
		String refreshToken = authService.createInitialRefreshToken(memberId, clientDeviceId);
		MockHttpServletResponse response = new MockHttpServletResponse();
		ReissueJwtTokenResDto reissueJwtTokenResDto = authService.reissueAccessToken(response, refreshToken, clientDeviceId);

		// RedisRefreshTokenDataDto redisRefreshTokenDataDto = redisRepository.findMemberIdByToken(reissueJwtTokenResDto.getRefreshToken()).get();

		System.out.println("accessToken " + reissueJwtTokenResDto.getAccessToken());
		// System.out.println("refreshToken " + reissueJwtTokenResDto.getRefreshToken());
		// Assertions.assertThat(redisRefreshTokenDataDto.getMemberId()).isEqualTo(memberId);
		// Assertions.assertThat(redisRefreshTokenDataDto.getClientDeviceId()).isEqualTo(clientDeviceId);
		// // redisRepository.deleteRefreshToken(reissueJwtTokenResDto.getRefreshToken());
	}



}
