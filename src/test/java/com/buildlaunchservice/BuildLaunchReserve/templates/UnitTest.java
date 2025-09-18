package com.buildlaunchservice.BuildLaunchReserve.templates;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;

import org.junit.Ignore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.ActiveProfiles;

import com.buildlaunchservice.BuildLaunchReserve.entity.Center;
import com.buildlaunchservice.BuildLaunchReserve.entity.Member;
import com.buildlaunchservice.BuildLaunchReserve.entity.Policy;
import com.buildlaunchservice.BuildLaunchReserve.entity.Reservation;
import com.buildlaunchservice.BuildLaunchReserve.entity.Team;
import com.buildlaunchservice.BuildLaunchReserve.entity.Thing;
import com.buildlaunchservice.BuildLaunchReserve.entity.VacancyAlarm;
import com.buildlaunchservice.BuildLaunchReserve.enums.Status;

@ActiveProfiles("test")
@ExtendWith(MockitoExtension.class)
@Ignore
public class UnitTest {

	protected Center buildCenter;
	protected Center launchCenter;
	protected Member buildMember;
	protected Member launchMember;
	protected Team buildTeam;
	protected Team launchTeam;
	protected Policy policy;
	protected Thing thing;
	protected HashMap<String, Reservation> buildMemberReservation = new LinkedHashMap<>();
	protected HashMap<String, Reservation> launchMemberReservation = new LinkedHashMap<>();
	protected List<VacancyAlarm> buildVacancyAlarms = new ArrayList<>();
	protected List<VacancyAlarm> launchVacancyAlarms = new ArrayList<>();

	@BeforeEach
	protected void baseInit() {

		// Center 더미 데이터 생성
		this.buildCenter = Center.builder()
			.id(1L)
			.name(Center.CenterName.BUILD)
			.status(Center.Status.ACTIVE)
			.build();

		this.launchCenter = Center.builder()
			.id(2L)
			.name(Center.CenterName.LAUNCH)
			.status(Center.Status.ACTIVE)
			.build();

		// Team 더미 데이터 생성
		this.buildTeam = Team.builder()
			.id(1L)
			.name("빌드팀")
			.status(Team.Status.ACTIVE)
			.center(this.buildCenter)
			.build();

		this.launchTeam = Team.builder()
			.id(2L)
			.name("론치팀")
			.status(Team.Status.ACTIVE)
			.center(this.launchCenter)
			.build();

		// Member 더미 데이터 생성
		this.buildMember = Member.builder()
			.id(1L)
			.email("kiyoonBuild@lgcns.com")
			.nickname("Build(김기윤)")
			.center(this.buildCenter)
			.team(buildTeam)
			.build();

		this.launchMember = Member.builder()
			.id(2L)
			.email("kiyoonLaunch@lgcns.com")
			.nickname("Launch(김기윤)")
			.center(this.launchCenter)
			.team(launchTeam)
			.build();

		// Policy 더미 데이터 생성
		this.policy = Policy.builder()
			.id(1L)
			.availEndTime(LocalTime.of(6, 0))
			.availEndTime(LocalTime.of(21, 0))
			.availDayCode(Policy.AvailDayCode.ALL)
			.availReserveDayBefore(7)
			.intervalMin(30)
			.availCountPerDay(1)
			.status(Policy.Status.ACTIVE)
			.build();

		// Thing 더미 데이터 생성
		this.thing = Thing.builder()
			.id(1L)
			.name("테스트 예약대상")
			.description("테스트 예약대상 설명")
			.imageUrl("test image url")
			.status(Thing.Status.ACTIVE)
			.policy(this.policy).build();


		// 예약내역 더미 데이터
		LocalDate nowDate = LocalDate.now(); // 현재날짜
		// 현재로부터 하루 뒤
		LocalDate nowPlus1DayDate = nowDate.plusDays(1);
		// 현재로부터 5일 뒤
		LocalDate nowPlus5DayDate = nowDate.plusDays(5);
		// 당월 초 (1일, 2일)
		LocalDate day1OfThisMonth = LocalDate.of(nowDate.getYear(), nowDate.getMonth(), 1);
		LocalDate day2OfThisMonth = LocalDate.of(nowDate.getYear(), nowDate.getMonth(), 2);

		// 오전
		LocalTime startTime1 = LocalTime.of(10, 0);
		LocalTime endTime1 = LocalTime.of(10, 30);

		// 점심
		LocalTime startTime2 = LocalTime.of(13, 0);
		LocalTime endTime2 = LocalTime.of(13, 30);

		// 저녁
		LocalTime startTime3 = LocalTime.of(17, 30);
		LocalTime endTime3 = LocalTime.of(18, 0);


		// buildMember 예약 내역 더미 데이터
		// 1. buildMember 당월 1일 오전
		this.buildMemberReservation.put("1/10:00-10:30", Reservation.builder()
				.id(1L)
			.reservationDate(day1OfThisMonth)
			.reservationStartTime(startTime1)
			.reservationEndTime(endTime1)
			.status(Reservation.Status.COMPLETE)
			.notiStatus(Reservation.NotiStatus.END)
			.thing(this.thing)
			.member(buildMember)
			.build());

		// 2 . buildMember 당월 2일 저녁
		this.buildMemberReservation.put("2/17:30-18:00", Reservation.builder()
				.id(2L)
			.reservationDate(day2OfThisMonth)
			.reservationStartTime(startTime3)
			.reservationEndTime(endTime3)
			.status(Reservation.Status.COMPLETE)
			.notiStatus(Reservation.NotiStatus.END)
			.thing(this.thing)
			.member(buildMember)
			.build());

		// 3. buildMember 하루 뒤에 점심에 예정된 예약
		this.buildMemberReservation.put("now+1d/13:00-13:30", Reservation.builder()
				.id(3L)
			.reservationDate(nowPlus1DayDate)
			.reservationStartTime(startTime2)
			.reservationEndTime(endTime2)
			.status(Reservation.Status.COMPLETE)
			.notiStatus(Reservation.NotiStatus.END)
			.thing(this.thing)
			.member(buildMember)
			.build());

		// 4. buildMember 5일 뒤에 오전에 예정된 예약
		this.buildMemberReservation.put("now+5d/10:00-10:30", Reservation.builder()
				.id(4L)
			.reservationDate(nowPlus5DayDate)
			.reservationStartTime(startTime1)
			.reservationEndTime(endTime1)
			.status(Reservation.Status.COMPLETE)
			.notiStatus(Reservation.NotiStatus.END)
			.thing(this.thing)
			.member(buildMember)
			.build());


		// launchMember 예약 내역 더미 데이터
		// 1. launchMember 당월 1일 점심
		this.launchMemberReservation.put("1/13:00-13:30", Reservation.builder()
				.id(5L)
			.reservationDate(day1OfThisMonth)
			.reservationStartTime(startTime2)
			.reservationEndTime(endTime2)
			.status(Reservation.Status.COMPLETE)
			.notiStatus(Reservation.NotiStatus.END)
			.thing(this.thing)
			.member(launchMember)
			.build());

		// 2 . buildMember 당월 2일 아침
		this.launchMemberReservation.put("2/10:00-10:30", Reservation.builder()
				.id(6L)
			.reservationDate(day2OfThisMonth)
			.reservationStartTime(startTime1)
			.reservationEndTime(endTime1)
			.status(Reservation.Status.COMPLETE)
			.notiStatus(Reservation.NotiStatus.END)
			.thing(this.thing)
			.member(launchMember)
			.build());

		// 3. buildMember 하루 뒤에 오전에 예정된 예약
		this.launchMemberReservation.put("now+1d/10:00-10:30", Reservation.builder()
				.id(7L)
			.reservationDate(nowPlus1DayDate)
			.reservationStartTime(startTime1)
			.reservationEndTime(endTime1)
			.status(Reservation.Status.COMPLETE)
			.notiStatus(Reservation.NotiStatus.END)
			.thing(this.thing)
			.member(launchMember)
			.build());

		this.buildVacancyAlarms.add(VacancyAlarm.builder()
				.id(1L)
			.groupId(1L)
			.member(buildMember)
			.thing(thing)
			.status(Status.ACTIVE)
			.vacancyStartTime(LocalTime.of(16, 0, 0))
			.vacancyEndTime(LocalTime.of(16,30,0))
			.dayOfWeek(DayOfWeek.MONDAY)
			.build());

		this.buildVacancyAlarms.add(VacancyAlarm.builder()
				.id(2L)
			.groupId(1L)
			.member(buildMember)
			.thing(thing)
			.status(Status.ACTIVE)
			.vacancyStartTime(LocalTime.of(16, 0, 0))
			.vacancyEndTime(LocalTime.of(16,30,0))
			.dayOfWeek(DayOfWeek.WEDNESDAY)
			.build());

		this.buildVacancyAlarms.add(VacancyAlarm.builder()
				.id(3L)
			.groupId(1L)
			.member(buildMember)
			.thing(thing)
			.status(Status.ACTIVE)
			.vacancyStartTime(LocalTime.of(16, 0, 0))
			.vacancyEndTime(LocalTime.of(16,30,0))
			.dayOfWeek(DayOfWeek.FRIDAY)
			.build());

		this.launchVacancyAlarms.add(VacancyAlarm.builder()
			.id(4L)
			.groupId(4L)
			.member(launchMember)
			.thing(thing)
			.status(Status.ACTIVE)
			.vacancyStartTime(LocalTime.of(16, 0, 0))
			.vacancyEndTime(LocalTime.of(16,30,0))
			.dayOfWeek(DayOfWeek.FRIDAY)
			.build());

		this.launchVacancyAlarms.add(VacancyAlarm.builder()
			.id(5L)
			.groupId(5L)
			.member(launchMember)
			.thing(thing)
			.status(Status.ACTIVE)
			.vacancyStartTime(LocalTime.of(13, 0, 0))
			.vacancyEndTime(LocalTime.of(13,30,0))
			.dayOfWeek(DayOfWeek.MONDAY)
			.build());

		this.launchVacancyAlarms.add(VacancyAlarm.builder()
			.id(6L)
			.groupId(6L)
			.member(launchMember)
			.thing(thing)
			.status(Status.ACTIVE)
			.vacancyStartTime(LocalTime.of(14, 0, 0))
			.vacancyEndTime(LocalTime.of(14,30,0))
			.dayOfWeek(DayOfWeek.TUESDAY)
			.build());
	}

}
