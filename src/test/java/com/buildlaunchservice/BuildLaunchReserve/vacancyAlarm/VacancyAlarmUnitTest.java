package com.buildlaunchservice.BuildLaunchReserve.vacancyAlarm;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import com.buildlaunchservice.BuildLaunchReserve.exception.RestApiException;
import com.buildlaunchservice.BuildLaunchReserve.repository.MemberRepository;
import com.buildlaunchservice.BuildLaunchReserve.repository.ThingRepository;
import com.buildlaunchservice.BuildLaunchReserve.repository.VacancyAlarmRepository;
import com.buildlaunchservice.BuildLaunchReserve.service.VacancyAlarmService;
import com.buildlaunchservice.BuildLaunchReserve.templates.UnitTest;

public class VacancyAlarmUnitTest extends UnitTest {

	@InjectMocks
	private VacancyAlarmService vacancyAlarmService;

	@Mock
	private MemberRepository memberRepository;

	@Mock
	private ThingRepository thingRepository;

	@Mock
	private VacancyAlarmRepository vacancyAlarmRepository;

	@DisplayName("[SUCCESS] createVacancyAlarm")
	@Test
	void createVacancyAlarm_success() {

		// given
		Long memberId = buildMember.getId();
		Long thingId = thing.getId();
		List<DayOfWeek> days = List.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY);
		LocalTime startTime = LocalTime.of(16, 0, 0);
		LocalTime endTime = LocalTime.of(16, 30, 0);

		Mockito.when(memberRepository.findById(Mockito.any(Long.class))).thenReturn(Optional.of(buildMember));
		Mockito.when(thingRepository.findByIdAndStatus(Mockito.any(), Mockito.any())).thenReturn(Optional.of(thing));
		Mockito.when(vacancyAlarmRepository.findAllByMemberAndStatus(Mockito.any(), Mockito.any()))
			.thenReturn(List.of());
		Mockito.when(vacancyAlarmRepository.save(Mockito.any())).thenReturn(buildVacancyAlarms.get(0));
		Mockito.when(vacancyAlarmRepository.saveAll(Mockito.anyList())).thenReturn(buildVacancyAlarms);

		// when
		Long vacancyAlarmGroupId = vacancyAlarmService.createVacancyAlarm(memberId, thingId, days, startTime, endTime);

		// then
		Assertions.assertThat(vacancyAlarmGroupId).isEqualTo(buildVacancyAlarms.get(0).getGroupId());

	}

	@DisplayName("[FAIL] createVacancyAlarm - 이미 등록된 빈자리 알림이 있는 경우")
	@Test
	void createVacancyAlarm_fail1() {

		// given
		Long memberId = buildMember.getId();
		Long thingId = thing.getId();
		List<DayOfWeek> days = List.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY);
		LocalTime startTime = LocalTime.of(16, 0, 0);
		LocalTime endTime = LocalTime.of(16, 30, 0);

		Mockito.when(memberRepository.findById(Mockito.any(Long.class))).thenReturn(Optional.of(buildMember));
		Mockito.when(thingRepository.findByIdAndStatus(Mockito.any(), Mockito.any())).thenReturn(Optional.of(thing));
		Mockito.when(vacancyAlarmRepository.findAllByMemberAndStatus(Mockito.any(), Mockito.any()))
			.thenReturn(buildVacancyAlarms);

		// when then
		Assertions.assertThatThrownBy(() -> {
			vacancyAlarmService.createVacancyAlarm(memberId, thingId, days, startTime, endTime);
			}).isExactlyInstanceOf(RestApiException.class)
				.hasMessage("이미 등록된 빈자리 알림 시간대가 있습니다. (16:00~16:30)");

	}

	@DisplayName("[FAIL] createVacancyAlarm - 등록 가능한 빈자리 알림개수 초과시")
	@Test
	void createVacancyAlarm_fail2() {

		// given
		Long memberId = launchMember.getId();
		Long thingId = thing.getId();
		List<DayOfWeek> days = List.of(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY);
		LocalTime startTime = LocalTime.of(15, 0, 0);
		LocalTime endTime = LocalTime.of(15, 30, 0);

		Mockito.when(memberRepository.findById(Mockito.any(Long.class))).thenReturn(Optional.of(buildMember));
		Mockito.when(thingRepository.findByIdAndStatus(Mockito.any(), Mockito.any())).thenReturn(Optional.of(thing));
		Mockito.when(vacancyAlarmRepository.findAllByMemberAndStatus(Mockito.any(), Mockito.any()))
			.thenReturn(launchVacancyAlarms);

		// when then
		Assertions.assertThatThrownBy(() -> {
				vacancyAlarmService.createVacancyAlarm(memberId, thingId, days, startTime, endTime);
			}).isExactlyInstanceOf(RestApiException.class)
			.hasMessage("최대 등록 가능 빈자리 알림 수를 초과했습니다.");

	}
}
