package com.buildlaunchservice.BuildLaunchReserve.templates;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import org.junit.Ignore;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.runner.RunWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;

import com.buildlaunchservice.BuildLaunchReserve.entity.Center;
import com.buildlaunchservice.BuildLaunchReserve.entity.Member;
import com.buildlaunchservice.BuildLaunchReserve.entity.Policy;
import com.buildlaunchservice.BuildLaunchReserve.entity.Reservation;
import com.buildlaunchservice.BuildLaunchReserve.entity.Team;
import com.buildlaunchservice.BuildLaunchReserve.entity.Thing;
import com.buildlaunchservice.BuildLaunchReserve.entity.VacancyAlarm;
import com.buildlaunchservice.BuildLaunchReserve.enums.Status;
import com.buildlaunchservice.BuildLaunchReserve.repository.CenterRepository;
import com.buildlaunchservice.BuildLaunchReserve.repository.MemberRepository;
import com.buildlaunchservice.BuildLaunchReserve.repository.PolicyRepository;
import com.buildlaunchservice.BuildLaunchReserve.repository.ReservationRepository;
import com.buildlaunchservice.BuildLaunchReserve.repository.TeamRepository;
import com.buildlaunchservice.BuildLaunchReserve.repository.ThingRepository;
import com.buildlaunchservice.BuildLaunchReserve.repository.VacancyAlarmRepository;
import com.buildlaunchservice.BuildLaunchReserve.util.JwtUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.transaction.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@ExtendWith(MockitoExtension.class)
// @Transactional
@Ignore
public class IntegrationTest {
	@Autowired
	protected ObjectMapper mapper;

	@Autowired
	protected MockMvc mockMvc;

	@Autowired
	protected JwtUtil jwtUtil;

	@Autowired
	protected CenterRepository centerRepository;
	@Autowired
	protected MemberRepository memberRepository;
	@Autowired
	protected PolicyRepository policyRepository;

	@Autowired
	protected ThingRepository thingRepository;

	@Autowired
	protected TeamRepository teamRepository;

	@Autowired
	protected ReservationRepository reservationRepository;

	@Autowired
	protected VacancyAlarmRepository vacancyAlarmRepository;

	protected Center buildCenter;
	protected Center launchCenter;
	protected Member buildMember;
	protected Member launchMember;
	protected Team buildTeam;
	protected Team launchTeam;
	protected Policy policy;
	protected Thing thing;
	protected HashMap<String, Reservation> buildMemberReservation = new HashMap<>();
	protected HashMap<String, Reservation> launchMemberReservation = new HashMap<>();
	protected List<VacancyAlarm> vacancyAlarms = new ArrayList<>();

	protected String buildMemberAccessToken;

	protected String launchMemberAccessToken;

	protected String buildMemberAuthHeaderValue;

	protected String launchMemberAuthHeaderValue;

	@BeforeEach
	protected void baseInit() throws Exception {

		// Reservation 더미데이터 삭제
		reservationRepository.deleteAll();

		// VacancyAlarm 더미데이터 삭제
		vacancyAlarmRepository.deleteAll();

		// Member 더미데이터 삭제
		memberRepository.deleteAll();

		// Team 더미데이터 삭제
		teamRepository.deleteAll();

		// Center 더미데이터 삭제
		centerRepository.deleteAll();

		// Thing 더미데이터 삭제
		thingRepository.deleteAll();

		// Policy 더미데이터 삭제
		policyRepository.deleteAll();


		// Center 더미 데이터 생성
		this.buildCenter = centerRepository.save(Center.builder()
			.name(Center.CenterName.BUILD)
			.status(Center.Status.ACTIVE)
			.build());

		this.launchCenter = centerRepository.save(Center.builder()
			.name(Center.CenterName.LAUNCH)
			.status(Center.Status.ACTIVE)
			.build());

		// Team 더미 데이터 생성
		this.buildTeam = teamRepository.save(Team.builder()
			.name("빌드팀")
			.status(Team.Status.ACTIVE)
			.center(this.buildCenter)
			.build());

		this.launchTeam = teamRepository.save(Team.builder()
			.name("론치팀")
			.status(Team.Status.ACTIVE)
			.center(this.launchCenter)
			.build());

		// Member 더미 데이터 생성
		this.buildMember = memberRepository.save(Member.builder()
			.email("kiyoonBuild@lgcns.com")
			.nickname("Build(김기윤)")
			.center(this.buildCenter)
			.team(buildTeam)
			.build());

		this.launchMember = memberRepository.save(Member.builder()
			.email("kiyoonLaunch@lgcns.com")
			.nickname("Launch(김기윤)")
			.center(this.launchCenter)
			.team(launchTeam)
			.build());

		// 각 멤버 더미 ATK 생성
		this.buildMemberAccessToken = jwtUtil.createAccessToken(buildMember.getId(), false);
		this.buildMemberAuthHeaderValue = new StringBuilder().append("Bearer ").append(buildMemberAccessToken).toString();
		this.launchMemberAccessToken = jwtUtil.createAccessToken(launchMember.getId(), false);
		this.launchMemberAuthHeaderValue = new StringBuilder().append("Bearer ").append(launchMemberAccessToken).toString();

		// Policy 더미 데이터 생성
		this.policy = policyRepository.save(Policy.builder()
			.availEndTime(LocalTime.of(6, 0))
			.availEndTime(LocalTime.of(21, 0))
			.availDayCode(Policy.AvailDayCode.ALL)
			.availReserveDayBefore(7)
			.intervalMin(30)
			.availCountPerDay(1)
			.status(Policy.Status.ACTIVE)
			.build());

		// Thing 더미 데이터 생성
		this.thing = thingRepository.save(Thing.builder()
			.name("테스트 예약대상")
			.description("테스트 예약대상 설명")
			.imageUrl("test image url")
			.status(Thing.Status.ACTIVE)
			.policy(this.policy).build());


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
		LocalTime startTime1 = LocalTime.of(10, 00);
		LocalTime endTime1 = LocalTime.of(10, 30);

		// 점심
		LocalTime startTime2 = LocalTime.of(13, 00);
		LocalTime endTime2 = LocalTime.of(13, 30);

		// 저녁
		LocalTime startTime3 = LocalTime.of(17, 30);
		LocalTime endTime3 = LocalTime.of(18, 0);


		// buildMember 예약 내역 더미 데이터
		// 1. buildMember 당월 1일 오전
		this.buildMemberReservation.put("1/10:00-10:30", reservationRepository.save(Reservation.builder()
			.reservationDate(day1OfThisMonth)
			.reservationStartTime(startTime1)
			.reservationEndTime(endTime1)
			.status(Reservation.Status.COMPLETE)
			.notiStatus(Reservation.NotiStatus.END)
			.thing(this.thing)
			.member(buildMember)
			.build()));

		// 2 . buildMember 당월 2일 저녁
		this.buildMemberReservation.put("2/17:30-18:00", reservationRepository.save(Reservation.builder()
			.reservationDate(day2OfThisMonth)
			.reservationStartTime(startTime3)
			.reservationEndTime(endTime3)
			.status(Reservation.Status.COMPLETE)
			.notiStatus(Reservation.NotiStatus.END)
			.thing(this.thing)
			.member(buildMember)
			.build()));

		// 3. buildMember 하루 뒤에 점심에 예정된 예약
		this.buildMemberReservation.put("now+1d/13:00-13:30", reservationRepository.save(Reservation.builder()
			.reservationDate(nowPlus1DayDate)
			.reservationStartTime(startTime2)
			.reservationEndTime(endTime2)
			.status(Reservation.Status.COMPLETE)
			.notiStatus(Reservation.NotiStatus.END)
			.thing(this.thing)
			.member(buildMember)
			.build()));

		// 4. buildMember 5일 뒤에 오전에 예정된 예약
		this.buildMemberReservation.put("now+5d/10:00-10:30", reservationRepository.save(Reservation.builder()
			.reservationDate(nowPlus5DayDate)
			.reservationStartTime(startTime1)
			.reservationEndTime(endTime1)
			.status(Reservation.Status.COMPLETE)
			.notiStatus(Reservation.NotiStatus.END)
			.thing(this.thing)
			.member(buildMember)
			.build()));


		// launchMember 예약 내역 더미 데이터
		// 1. launchMember 당월 1일 점심
		this.launchMemberReservation.put("1/13:00-13:30", reservationRepository.save(Reservation.builder()
			.reservationDate(day1OfThisMonth)
			.reservationStartTime(startTime2)
			.reservationEndTime(endTime2)
			.status(Reservation.Status.COMPLETE)
			.notiStatus(Reservation.NotiStatus.END)
			.thing(this.thing)
			.member(launchMember)
			.build()));

		// 2 . buildMember 당월 2일 아침
		this.launchMemberReservation.put("2/10:00-10:30", reservationRepository.save(Reservation.builder()
			.reservationDate(day2OfThisMonth)
			.reservationStartTime(startTime1)
			.reservationEndTime(endTime1)
			.status(Reservation.Status.COMPLETE)
			.notiStatus(Reservation.NotiStatus.END)
			.thing(this.thing)
			.member(launchMember)
			.build()));

		// 3. buildMember 하루 뒤에 오전에 예정된 예약
		this.launchMemberReservation.put("now+1d/10:00-10:30", reservationRepository.save(Reservation.builder()
			.reservationDate(nowPlus1DayDate)
			.reservationStartTime(startTime1)
			.reservationEndTime(endTime1)
			.status(Reservation.Status.COMPLETE)
			.notiStatus(Reservation.NotiStatus.END)
			.thing(this.thing)
			.member(launchMember)
			.build()));

		// vacancyAlarm 더미 데이터
		// 월,화,수 9:00 ~ 9:30 빈자리 알림
		VacancyAlarm savedVacancyAlarm = vacancyAlarmRepository.save(VacancyAlarm.builder()
			.dayOfWeek(DayOfWeek.MONDAY)
			.vacancyStartTime(LocalTime.of(9, 0, 0))
			.vacancyEndTime(LocalTime.of(9, 30, 0))
			.status(Status.ACTIVE)
			.member(buildMember)
			.thing(thing)
			.build());
		Long groupId = savedVacancyAlarm.getId();
		savedVacancyAlarm.setGroupId(groupId);

		vacancyAlarms.add(vacancyAlarmRepository.save(savedVacancyAlarm));
		vacancyAlarms.add(vacancyAlarmRepository.save(VacancyAlarm.builder()
			.groupId(groupId)
			.dayOfWeek(DayOfWeek.TUESDAY)
			.vacancyStartTime(LocalTime.of(9, 0, 0))
			.vacancyEndTime(LocalTime.of(9, 30, 0))
			.status(Status.ACTIVE)
			.member(buildMember)
			.thing(thing)
			.build()));
		vacancyAlarms.add(vacancyAlarmRepository.save(VacancyAlarm.builder()
			.groupId(groupId)
			.dayOfWeek(DayOfWeek.WEDNESDAY)
			.vacancyStartTime(LocalTime.of(9, 0, 0))
			.vacancyEndTime(LocalTime.of(9, 30, 0))
			.status(Status.ACTIVE)
			.member(buildMember)
			.thing(thing)
			.build()));

	}

	// @AfterEach
	// void end() {
	//
	// 	// Reservation 더미데이터 삭제
	// 	reservationRepository.deleteAll(buildMemberReservation.values().stream().toList());
	// 	reservationRepository.deleteAll(launchMemberReservation.values().stream().toList());
	//
	// 	// Member 더미데이터 삭제
	// 	memberRepository.deleteAll(List.of(buildMember, launchMember));
	//
	// 	// Team 더미데이터 삭제
	// 	teamRepository.deleteAll(List.of(buildTeam, launchTeam));
	//
	// 	// Center 더미데이터 삭제
	// 	centerRepository.deleteAll(List.of(buildCenter, launchCenter));
	//
	// 	// Thing 더미데이터 삭제
	// 	thingRepository.deleteAll(List.of(thing));
	//
	// 	// Policy 더미데이터 삭제
	// 	policyRepository.deleteAll(List.of(policy));
	//
	// }
}
