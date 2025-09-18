package com.buildlaunchservice.BuildLaunchReserve.auth;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import com.buildlaunchservice.BuildLaunchReserve.model.requestDto.UpdateMemberTeamAtSignInReqDto;
import com.buildlaunchservice.BuildLaunchReserve.templates.IntegrationTest;
import com.buildlaunchservice.BuildLaunchReserve.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;

public class AuthIntegrationTest extends IntegrationTest {
	@Autowired
	private JwtUtil jwtUtil;

	private final String BASE_URL = "/auth";

	private final String updateMemberTeamAtSignInUrl = "/enroll/team";

	private final Long memberId = 1L;
	private String accessToken;
	private String authorizationHeaderValue;

	@BeforeEach
	void createAccessToken() throws Exception {
		this.accessToken = jwtUtil.createAccessToken(memberId, false);
		this.authorizationHeaderValue = new StringBuilder().append("Bearer ").append(accessToken).toString();
	}

	@DisplayName("updateMemberTeamAtSignIn - 추가 정보 기입 API가 정상 작동 확인")
	@Test
	void updateMemberTeamAtSignInSuccessTest() throws Exception {

		//given
		String teamName = "AWS데브옵스팀";

		//when
		String requestBody = mapper.writeValueAsString(UpdateMemberTeamAtSignInReqDto.builder().name(teamName).build());

		//then
		mockMvc.perform(MockMvcRequestBuilders.put(BASE_URL + updateMemberTeamAtSignInUrl)
			.header("AUTHORIZATION", authorizationHeaderValue)
			.accept(MediaType.APPLICATION_JSON)
			.characterEncoding(StandardCharsets.UTF_8)
					.contentType(MediaType.APPLICATION_JSON)
					.content(requestBody)
				)
			.andExpect(MockMvcResultMatchers.status().isOk())
			.andExpect(MockMvcResultMatchers.jsonPath("$.successOrNot").value(true))
			.andExpect(MockMvcResultMatchers.jsonPath("$.statusCode").value("S101"));

	}

}
