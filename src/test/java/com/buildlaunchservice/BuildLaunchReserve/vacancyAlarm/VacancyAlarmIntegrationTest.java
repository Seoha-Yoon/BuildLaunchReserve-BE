package com.buildlaunchservice.BuildLaunchReserve.vacancyAlarm;

import java.nio.charset.StandardCharsets;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import com.buildlaunchservice.BuildLaunchReserve.constant.ErrorCode;
import com.buildlaunchservice.BuildLaunchReserve.entity.VacancyAlarm;
import com.buildlaunchservice.BuildLaunchReserve.enums.Status;
import com.buildlaunchservice.BuildLaunchReserve.model.requestDto.CreateVacancyAlarmReqDto;
import com.buildlaunchservice.BuildLaunchReserve.templates.IntegrationTest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

public class VacancyAlarmIntegrationTest extends IntegrationTest {

	private final String BASE_URL = "/vacancy-alarm";
	private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

	private String validAuthorizationValue;
	private String invalidAuthorizationValue;


	@BeforeEach
	void init() throws Exception {
		this.validAuthorizationValue ="Bearer" + jwtUtil.createAccessToken(buildMember.getId(), false);
		this.invalidAuthorizationValue = "Bearer" + jwtUtil.createAccessToken(Long.MAX_VALUE, false);
	}

	private ResultActions requestCreateVacancyAlarm(String authorizationValue, CreateVacancyAlarmReqDto requestBody) throws  Exception {

		return mockMvc.perform(MockMvcRequestBuilders.post(BASE_URL)
			.header("AUTHORIZATION", authorizationValue)
			.contentType(MediaType.APPLICATION_JSON)
			.accept(MediaType.APPLICATION_JSON)
			.characterEncoding(StandardCharsets.UTF_8)
			.content(objectMapper.writeValueAsString(requestBody)))
			.andDo(System.out::println);

	}

	private ResultActions requestDeleteVacancyAlarm(String authorizationValue, Long vacancyAlarmGroupId) throws Exception {

		return mockMvc.perform(MockMvcRequestBuilders.delete(BASE_URL + "/" + vacancyAlarmGroupId)
			.header("AUTHORIZATION", authorizationValue)
			.contentType(MediaType.APPLICATION_JSON)
			.accept(MediaType.APPLICATION_JSON)
			.characterEncoding(StandardCharsets.UTF_8))
			.andDo(System.out::println);
	}

	@DisplayName("[SUCCESS] createVacancyAlarm - 빈자리 알림 생성 확인")
	@Test
	void createVacancyAlarmSuccessTest() throws Exception {

		// given
		CreateVacancyAlarmReqDto requestBody = CreateVacancyAlarmReqDto.builder()
			.thingId(thing.getId())
			.days(List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY))
			.startTime(LocalTime.of(16, 0, 0))
			.endTime(LocalTime.of(16, 30, 0))
			.build();

		// when
		ResultActions resultActions = requestCreateVacancyAlarm(validAuthorizationValue, requestBody);

		// then
		resultActions
			.andExpect(MockMvcResultMatchers.status().is2xxSuccessful())
			.andExpect(MockMvcResultMatchers.jsonPath("$.data.vacancyAlarmGroupId").value(vacancyAlarmRepository.findAllByDayOfWeekInAndVacancyStartTimeAndVacancyEndTimeAndStatus(List.of(
				DayOfWeek.MONDAY, DayOfWeek.TUESDAY), LocalTime.of(16,0,0), LocalTime.of(16,30,0), Status.ACTIVE).get(0).getGroupId()));
	}

	@DisplayName("[FAIL] createVacancyAlarm - 유효한 member가 아닌 경우")
	@Test
	void createVacancyAlarmFailTest1() throws Exception {

		// given
		CreateVacancyAlarmReqDto requestBody = CreateVacancyAlarmReqDto.builder()
			.thingId(thing.getId())
			.days(List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY))
			.startTime(LocalTime.of(16, 0, 0))
			.endTime(LocalTime.of(16, 30, 0))
			.build();

		// when
		ResultActions resultActions = requestCreateVacancyAlarm(invalidAuthorizationValue, requestBody);

		// then
		resultActions
			.andExpect(MockMvcResultMatchers.status().is4xxClientError())
			.andExpect(MockMvcResultMatchers.jsonPath("$.statusCode").value(ErrorCode.VACANCY_ALARM_MEMBER_NOT_EXIST.getStatusCode()));
	}

	@DisplayName("[FAIL] createVacancyAlarm - 유효한 thing이 아닌 경우")
	@Test
	void createVacancyAlarmFailTest2() throws Exception {

		// given
		CreateVacancyAlarmReqDto requestBody = CreateVacancyAlarmReqDto.builder()
			.thingId(Long.MAX_VALUE)
			.days(List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY))
			.startTime(LocalTime.of(16, 0, 0))
			.endTime(LocalTime.of(16, 30, 0))
			.build();

		// when
		ResultActions resultActions = requestCreateVacancyAlarm(validAuthorizationValue, requestBody);

		// then
		resultActions
			.andExpect(MockMvcResultMatchers.status().is4xxClientError())
			.andExpect(MockMvcResultMatchers.jsonPath("$.statusCode").value(ErrorCode.VACANCY_ALARM_THING_NOT_EXIST.getStatusCode()));
	}

	@DisplayName("[FAIL] createVacancyAlarm - 등록할 빈자리 알림 중 중복이 있는 경우")
	@Test
	void createVacancyAlarmFailTest3() throws Exception {

		// given
		// 중복 데이터 저장
		vacancyAlarmRepository.save(VacancyAlarm.builder()
				.id(1L)
				.groupId(1L)
			.dayOfWeek(DayOfWeek.MONDAY)
			.vacancyStartTime(LocalTime.of(16, 0, 0))
			.vacancyEndTime(LocalTime.of(16, 30, 0))
			.status(Status.ACTIVE)
			.member(buildMember)
			.thing(thing)
			.build());

		CreateVacancyAlarmReqDto requestBody = CreateVacancyAlarmReqDto.builder()
			.thingId(thing.getId())
			.days(List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY))
			.startTime(LocalTime.of(16, 0, 0))
			.endTime(LocalTime.of(16, 30, 0))
			.build();

		// when
		ResultActions resultActions = requestCreateVacancyAlarm(validAuthorizationValue, requestBody);

		// then
		resultActions
			.andExpect(MockMvcResultMatchers.status().is4xxClientError())
			.andExpect(MockMvcResultMatchers.jsonPath("$.statusCode").value(ErrorCode.VACANCY_ALARM_TIME_ALREADY_EXIST.getStatusCode()));
	}

	@DisplayName("[FAIL] createVacancyAlarm - 최대 등록 가능 빈자리 알림 수를 초과한 경우")
	@Test
	void createVacancyAlarmFailTest4() throws Exception {

		// given
		// 중복 데이터 저장
		vacancyAlarmRepository.save(VacancyAlarm.builder()
			.id(1L)
			.groupId(1L)
			.dayOfWeek(DayOfWeek.MONDAY)
			.vacancyStartTime(LocalTime.of(16, 0, 0))
			.vacancyEndTime(LocalTime.of(16, 30, 0))
			.status(Status.ACTIVE)
			.member(buildMember)
			.thing(thing)
			.build());

		vacancyAlarmRepository.save(VacancyAlarm.builder()
			.id(2L)
			.groupId(2L)
			.dayOfWeek(DayOfWeek.MONDAY)
			.vacancyStartTime(LocalTime.of(15, 0, 0))
			.vacancyEndTime(LocalTime.of(15, 30, 0))
			.status(Status.ACTIVE)
			.member(buildMember)
			.thing(thing)
			.build());

		vacancyAlarmRepository.save(VacancyAlarm.builder()
			.id(3L)
			.groupId(3L)
			.dayOfWeek(DayOfWeek.MONDAY)
			.vacancyStartTime(LocalTime.of(12, 0, 0))
			.vacancyEndTime(LocalTime.of(12, 30, 0))
			.status(Status.ACTIVE)
			.member(buildMember)
			.thing(thing)
			.build());

		CreateVacancyAlarmReqDto requestBody = CreateVacancyAlarmReqDto.builder()
			.thingId(thing.getId())
			.days(List.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY))
			.startTime(LocalTime.of(17, 0, 0))
			.endTime(LocalTime.of(17, 30, 0))
			.build();

		// when
		ResultActions resultActions = requestCreateVacancyAlarm(validAuthorizationValue, requestBody);

		// then
		resultActions
			.andExpect(MockMvcResultMatchers.status().is4xxClientError())
			.andExpect(MockMvcResultMatchers.jsonPath("$.statusCode").value(ErrorCode.VACANCY_ALARM_MAX_EXCEED.getStatusCode()));
	}

	@DisplayName("[SUCCESS] deleteVacancyAlarm - 빈자리 알림 삭제 확인")
	@Test
	void deleteVacancyAlarmSuccessTest() throws Exception {

		// given
		Long groupId = vacancyAlarms.get(0).getGroupId();

		// when
		ResultActions resultActions = requestDeleteVacancyAlarm(validAuthorizationValue, groupId);
		List<VacancyAlarm> vacancyAlarms = vacancyAlarmRepository.findAllByGroupIdAndStatus(groupId,
			Status.ACTIVE);
		// then
		resultActions
			.andExpect(MockMvcResultMatchers.status().is2xxSuccessful());
		Assertions.assertThat(vacancyAlarms.size()).isEqualTo(0);

	}

	@DisplayName("[FAIL] deleteVacancyAlarm - 빈자리 알림 삭제 Member가 유효하지 않은 경우")
	@Test
	void deleteVacancyAlarmFailTest1() throws Exception {

		// given
		Long groupId = vacancyAlarms.get(0).getGroupId();

		// when
		ResultActions resultActions = requestDeleteVacancyAlarm(invalidAuthorizationValue, groupId);

		// then
		resultActions
			.andExpect(MockMvcResultMatchers.status().is4xxClientError())
			.andExpect(MockMvcResultMatchers.jsonPath("$.statusCode").value(ErrorCode.VACANCY_ALARM_MEMBER_NOT_EXIST.getStatusCode()));

	}

	@DisplayName("[FAIL] deleteVacancyAlarm - 빈자리 알림이 존재하지 않는 경우")
	@Test
	void deleteVacancyAlarmFailTest2() throws Exception {

		// given
		Long groupId = Long.MAX_VALUE;

		// when
		ResultActions resultActions = requestDeleteVacancyAlarm(validAuthorizationValue, groupId);

		// then
		resultActions
			.andExpect(MockMvcResultMatchers.status().is4xxClientError())
			.andExpect(MockMvcResultMatchers.jsonPath("$.statusCode").value(ErrorCode.VACANCY_ALARM_NOT_EXIST.getStatusCode()));

	}


}
