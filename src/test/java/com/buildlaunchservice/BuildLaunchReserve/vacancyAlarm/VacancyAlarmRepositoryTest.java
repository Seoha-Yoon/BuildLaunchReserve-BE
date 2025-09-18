package com.buildlaunchservice.BuildLaunchReserve.vacancyAlarm;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

import org.assertj.core.api.Assertions;
import org.junit.Before;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.buildlaunchservice.BuildLaunchReserve.entity.Member;
import com.buildlaunchservice.BuildLaunchReserve.entity.Thing;
import com.buildlaunchservice.BuildLaunchReserve.entity.VacancyAlarm;
import com.buildlaunchservice.BuildLaunchReserve.enums.Status;
import com.buildlaunchservice.BuildLaunchReserve.repository.MemberRepository;
import com.buildlaunchservice.BuildLaunchReserve.repository.ThingRepository;
import com.buildlaunchservice.BuildLaunchReserve.repository.VacancyAlarmRepository;
import com.buildlaunchservice.BuildLaunchReserve.templates.RepositoryTest;

public class VacancyAlarmRepositoryTest extends RepositoryTest {

	@Autowired
	private VacancyAlarmRepository vacancyAlarmRepository;

	@Autowired
	private MemberRepository memberRepository;

	@Autowired
	private ThingRepository thingRepository;

	private Member member;
	private Thing thing;


	private VacancyAlarm vacancyAlarm1;
	private VacancyAlarm vacancyAlarm2;
	private VacancyAlarm vacancyAlarm3;

	@BeforeEach
	public void init() {
		this.member = memberRepository.save(Member.builder()
			.email("kiyoonBuild@lgcns.com")
			.nickname("Build(김기윤)")
			.build());

		this.thing = thingRepository.save(Thing.builder()
			.name("testThing")
			.status(Thing.Status.ACTIVE)
			.description("desc")
			.build());

		this.vacancyAlarm1 = vacancyAlarmRepository.save(VacancyAlarm.builder()
				.member(member)
				.thing(thing)
				.status(Status.ACTIVE)
				.vacancyStartTime(LocalTime.of(16, 0, 0))
				.vacancyEndTime(LocalTime.of(16,30,0))
				.dayOfWeek(DayOfWeek.MONDAY)
			.build());

		this.vacancyAlarm2 = VacancyAlarm.builder()
			.groupId(vacancyAlarm1.getGroupId())
			.member(member)
			.thing(thing)
			.status(Status.ACTIVE)
			.vacancyStartTime(LocalTime.of(16, 0, 0))
			.vacancyEndTime(LocalTime.of(16,30,0))
			.dayOfWeek(DayOfWeek.WEDNESDAY)
			.build();

		this.vacancyAlarm3 = VacancyAlarm.builder()
			.groupId(vacancyAlarm1.getGroupId())
			.member(member)
			.thing(thing)
			.status(Status.ACTIVE)
			.vacancyStartTime(LocalTime.of(16, 0, 0))
			.vacancyEndTime(LocalTime.of(16,30,0))
			.dayOfWeek(DayOfWeek.FRIDAY)
			.build();

		vacancyAlarmRepository.saveAll(List.of(vacancyAlarm1, vacancyAlarm2, vacancyAlarm3));
	}

	@DisplayName("[SUCCESS] save - 빈자리 알림 등록 (일요일 == 0)")
	@Test
	void save_SUNDAY_success() {

		//given

		// when
		VacancyAlarm vacancyAlarm = vacancyAlarmRepository.findAllByDayOfWeek(DayOfWeek.MONDAY).get(0);

		// then
		Assertions.assertThat(vacancyAlarm.getDayOfWeek()).isEqualTo(DayOfWeek.MONDAY);
	}

	@DisplayName("[SUCCESS] findAllByDayOfWeekInAndVacancyStartTimeAndVacancyEndTimeAndStatus")
	@Test
	void findAllByMemberAndStatus_sucess() {

		// given

		// when
		List<VacancyAlarm> vacancyAlarms = vacancyAlarmRepository.findAllByMemberAndStatus(member, Status.ACTIVE);

		// then
		Assertions.assertThat(vacancyAlarms.size()).isEqualTo(3);

	}

	@DisplayName("[SUCCESS] findAllByMemberAndGroupIdAndStatus")
	@Test
	void findAllByMemberAndGroupIdAndStatus_success() {

		// given
		Long groupId = vacancyAlarm1.getGroupId();

		// when
		List<VacancyAlarm> vacancyAlarms = vacancyAlarmRepository.findAllByMemberAndGroupIdAndStatus(
			member, groupId, Status.ACTIVE);

		// then
		Assertions.assertThat(vacancyAlarms.size()).isEqualTo(3);

	}




}
