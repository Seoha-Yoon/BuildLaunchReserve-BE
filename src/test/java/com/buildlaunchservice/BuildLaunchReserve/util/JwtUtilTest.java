package com.buildlaunchservice.BuildLaunchReserve.util;

import static org.assertj.core.api.Assertions.*;
import static org.assertj.core.api.FactoryBasedNavigableListAssert.*;

import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.UUID;

import javax.swing.plaf.basic.BasicInternalFrameTitlePane;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.buildlaunchservice.BuildLaunchReserve.exception.RestApiException;
import com.buildlaunchservice.BuildLaunchReserve.service.AuthService;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@SpringBootTest
public class JwtUtilTest {

	@Autowired
	private JwtUtil jwtUtil;

	@Autowired
	private AuthService authService;

	@DisplayName("Access 토큰을 생성한다.")
	@Test
	public void createAccessTokenTest() {
		Long memberId = 1L;
		boolean isAdmin = false;

		String accessToken = jwtUtil.createAccessToken(memberId, isAdmin);
		System.out.printf(accessToken);
	}

	@DisplayName("Refresh 토큰을 생성한다.")
	@Test
	public void createRefreshTokenTest() {
		Long memberId = 1L;
		String clientDeviceId = UUID.randomUUID().toString();

		String refreshToken = authService.createInitialRefreshToken(memberId, clientDeviceId);

		System.out.println("clientDeviceId : " +  clientDeviceId);
		System.out.println("refreshToken : " + refreshToken);
	}

	@DisplayName("생성된 토큰 정보로 payload를 조회한다.")
	@Test
	void getPayloadByValidToken() {

		Long memberId = 2L;
		boolean isAdmin = false;

		String token = jwtUtil.createAccessToken(memberId, isAdmin);
		System.out.println(token);
		System.out.println(jwtUtil.getPayload(token));
		System.out.println(jwtUtil.validateAccessToken(token).equals(memberId));
		assertThat(jwtUtil.getPayload(token).get("admin")).isEqualTo(isAdmin);

	}

	@DisplayName("유효하지 않은 토큰 형식의 토큰으로 payload를 조회할 경우 예외가 발생한다.")
	@Test
	void getPayloadByInvalidToken() {
		assertThatExceptionOfType(RestApiException.class)
			.isThrownBy(() -> jwtUtil.getPayload(null));
	}

}
