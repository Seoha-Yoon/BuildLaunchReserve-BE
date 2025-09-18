package com.buildlaunchservice.BuildLaunchReserve.member;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import com.buildlaunchservice.BuildLaunchReserve.entity.Reservation;
import com.buildlaunchservice.BuildLaunchReserve.repository.MemberRepository;
import com.buildlaunchservice.BuildLaunchReserve.repository.ReservationRepository;
import com.buildlaunchservice.BuildLaunchReserve.repository.ThingRepository;
import com.buildlaunchservice.BuildLaunchReserve.templates.IntegrationTest;
import com.buildlaunchservice.BuildLaunchReserve.util.JwtUtil;

public class MemberIntegrationTest extends IntegrationTest {

	private final String BASE_URL = "/member";
	private final String retrieveMemberInfoUrl = "/info";
	private final String retrieveMypageInfoUrl = "/mypage";
	@BeforeEach
	void init() throws Exception {

	}

	public enum MemberCenterEnum {
		BUILD, LAUNCH
	}

	private ResultActions requestRetrieveMemberInfo(MemberCenterEnum memberCenter) throws Exception {
		return mockMvc.perform(MockMvcRequestBuilders.get(BASE_URL + retrieveMemberInfoUrl)
			.header("AUTHORIZATION", memberCenter.equals(MemberCenterEnum.BUILD) ? buildMemberAuthHeaderValue : launchMemberAuthHeaderValue)
			.contentType(MediaType.APPLICATION_JSON)
			.accept(MediaType.APPLICATION_JSON)
			.characterEncoding(StandardCharsets.UTF_8))
			.andDo(System.out::println);
	}

	private ResultActions requestRetrieveMemberInfo(String accessToken) throws Exception {
		return mockMvc.perform(MockMvcRequestBuilders.get(BASE_URL + retrieveMemberInfoUrl)
			.header("AUTHORIZATION", accessToken)
			.contentType(MediaType.APPLICATION_JSON)
			.accept(MediaType.APPLICATION_JSON)
			.characterEncoding(StandardCharsets.UTF_8))
			.andDo(System.out::println);
	}

	private ResultActions retrieveMypageInfo(MemberCenterEnum memberCenter) throws Exception {
		return mockMvc.perform(MockMvcRequestBuilders.get(BASE_URL + retrieveMypageInfoUrl)
			.header("AUTHORIZATION", memberCenter.equals(MemberCenterEnum.BUILD) ? buildMemberAuthHeaderValue : launchMemberAuthHeaderValue)
			.contentType(MediaType.APPLICATION_JSON)
			.accept(MediaType.APPLICATION_JSON)
			.characterEncoding(StandardCharsets.UTF_8))
			.andDo(System.out::println);
	}

	@DisplayName("[SUCCESS] retrieveMemberInfo - 센터원 정보 정상 조회 확인")
	@Test
	void retrieveMemberInfoSuccessTest() throws Exception {

		// given
		String nickname = buildMember.getNickname();
		String email = buildMember.getEmail();

		// when
		ResultActions resultActions = this.requestRetrieveMemberInfo(MemberCenterEnum.BUILD);

		// then
		resultActions
			.andExpect(MockMvcResultMatchers.status().isOk())
			.andExpect(MockMvcResultMatchers.jsonPath("$.successOrNot").value(true))
			.andExpect(MockMvcResultMatchers.jsonPath("$.statusCode").value("S101"))
			.andExpect(MockMvcResultMatchers.jsonPath("$.data.nickName").value(nickname))
			.andExpect(MockMvcResultMatchers.jsonPath("$.data.email").value(email));

	}

	@DisplayName("[FAIL] retrieveMemberInfo - access token이 유효하지 않은 경우")
	@Test
	void retrieveMemberInfoFailTest1() throws Exception {

		// given
		String invalidAccessToken = "Bearer eyJ0eXAiOiJKV1QiLCJhbGciOiJUzUxMiJ9.eyJpc3MiOiJCdWlsZExhdW5jaFJlc2VydmUiLCJpYXQiOjE2OTQ1MjY4OTAsImV4cCI6MTY5NDUzNzY5MCwic3ViIjoiQVRLIiwiaWQiOjEsImFkbWluIjpmYWxzZX0.DEgmQELWYjGj9VfjojFUBhlJsDWvlpJBlX4VB8RejwyVTjbb-EExka3TB0SsukfCo0WUzmPquLj-DIaPw9f9-w";

		// when
		ResultActions resultActions = this.requestRetrieveMemberInfo(invalidAccessToken);

		// then
		resultActions
			.andExpect(MockMvcResultMatchers.status().isUnauthorized())
			.andExpect(MockMvcResultMatchers.jsonPath("$.successOrNot").value(false))
			.andExpect(MockMvcResultMatchers.jsonPath("$.statusCode").value("F103"));

	}
	
	@DisplayName("[FAIL] retrieveMemeberInfo - memberId가 유효하지 않은 경우")
	@Test
	void retrieveMemberInfoFailTest2() throws Exception {
		
		// given
		String falseAccessToken = jwtUtil.createAccessToken(1000L, false);
		String falseCookie = new StringBuilder().append("Bearer ").append(falseAccessToken).toString();

		// when
		ResultActions resultActions = this.requestRetrieveMemberInfo(falseCookie);

		// then
		resultActions
			.andExpect(MockMvcResultMatchers.status().is4xxClientError())
			.andExpect(MockMvcResultMatchers.jsonPath("$.successOrNot").value(false))
			.andExpect(MockMvcResultMatchers.jsonPath("$.statusCode").value("F107"));

	}

	@DisplayName("[SUCCESS] retrieveMypageInfo - 마이페이지 정상 조회 확인 (빌드센터원)")
	@Test
	void retrieveMypageInfoSuccessTest() throws Exception {

		// given

		// when
		ResultActions resultActions = this.retrieveMypageInfo(MemberCenterEnum.BUILD);

		// then
		resultActions
			.andExpect(MockMvcResultMatchers.status().is2xxSuccessful())
			.andExpect(MockMvcResultMatchers.jsonPath("$.successOrNot").value(true))
			.andExpect(MockMvcResultMatchers.jsonPath("$.statusCode").value("S101"))
			.andExpect(MockMvcResultMatchers.jsonPath("$.data.monthlyReservation").exists());
			// 하위에 성공 response 정의 필요

	}

}
