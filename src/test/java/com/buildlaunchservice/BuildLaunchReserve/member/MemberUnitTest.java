package com.buildlaunchservice.BuildLaunchReserve.member;

import static org.assertj.core.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;

import com.buildlaunchservice.BuildLaunchReserve.entity.Reservation;
import com.buildlaunchservice.BuildLaunchReserve.model.MypageInfoResDto;
import com.buildlaunchservice.BuildLaunchReserve.model.responseDto.MypageReservationsResDto;
import com.buildlaunchservice.BuildLaunchReserve.model.responseDto.RetrieveMemberInfoResDto;
import com.buildlaunchservice.BuildLaunchReserve.repository.MemberRepository;
import com.buildlaunchservice.BuildLaunchReserve.repository.ReservationRepository;
import com.buildlaunchservice.BuildLaunchReserve.service.MemberService;
import com.buildlaunchservice.BuildLaunchReserve.templates.UnitTest;

public class MemberUnitTest extends UnitTest {

	@InjectMocks
	private MemberService memberService;

	@Mock
	private MemberRepository memberRepository;

	@Mock
	private ReservationRepository reservationRepository;

	private List<Reservation> buildMonthlyReservations = new ArrayList<>();
	private List<Reservation> buildScheduledReservations = new ArrayList<>();

	private List<Reservation> launchMonthlyReservations = new ArrayList<>();
	private List<Reservation> launchScheduledReservations = new ArrayList<>();
	@BeforeEach
	public void init() {

		// 월 예약 내역, 예정된 예약 내역 리스트 Mock return 데이터
		buildMonthlyReservations.addAll(buildMemberReservation.values().stream().toList());
		buildScheduledReservations.addAll(List.of(buildMemberReservation.get("now+1d/13:00-13:30"), buildMemberReservation.get("now+5d/10:00-10:30")));

		launchMonthlyReservations.addAll(launchMemberReservation.values().stream().toList());
		launchScheduledReservations.addAll(List.of(launchMemberReservation.get("now+1d/10:00-10:30")));


	}

	@DisplayName("[SUCCESS] retrieveMemberInfo - 빌드 센터원 정보가 정상 조회되는지 확인한다")
	@Test
	void retrieveBuildMemberInfo() {

		// given
		Mockito.when(memberRepository.findByIdWithCenter(Mockito.any(Long.class))).thenReturn(Optional.of(buildMember));

		// when
		RetrieveMemberInfoResDto retrieveMemberInfoResDto = memberService.retrieveMemberInfo(1L);

		// then
		assertThat(retrieveMemberInfoResDto.getEmail()).isEqualTo(buildMember.getEmail());
		assertThat(retrieveMemberInfoResDto.getNickName()).isEqualTo(buildMember.getNickname());
		assertThat(retrieveMemberInfoResDto.getCenter()).isEqualTo(buildMember.getCenter().getName().code());

	}

	@DisplayName("[SUCCESS] retrieveMemberInfo - 론치 센터원 정보가 정상 조회되는지 확인한다")
	@Test
	void retrieveLaunchMemberInfo() {

		// given
		Mockito.when(memberRepository.findByIdWithCenter(Mockito.any(Long.class))).thenReturn(Optional.of(launchMember));

		// when
		RetrieveMemberInfoResDto retrieveMemberInfoResDto = memberService.retrieveMemberInfo(2L);

		// then
		assertThat(retrieveMemberInfoResDto.getEmail()).isEqualTo(launchMember.getEmail());
		assertThat(retrieveMemberInfoResDto.getNickName()).isEqualTo(launchMember.getNickname());
		assertThat(retrieveMemberInfoResDto.getCenter()).isEqualTo(launchMember.getCenter().getName().code());

	}

	@DisplayName("[SUCCESS] getMypageInfo - 빌드 센터원 마이페이지 정보가 정상 조회되는지 확인한다")
	@Test
	void retrieveBuildMemberMypageInfo() {

		// given
		Reservation reservation1 = buildMemberReservation.get("1/10:00-10:30");
		MypageReservationsResDto expectedReservation1 = MypageReservationsResDto.builder()
			.thingId(reservation1.getThing().getId())
			.reservationDate(reservation1.getReservationDate())
			.reservationStartTime(reservation1.getReservationStartTime())
			.reservationEndTime(reservation1.getReservationEndTime())
			.thingImageUrl(reservation1.getThing().getImageUrl())
			.build();

		Reservation reservation2 = buildMemberReservation.get("2/17:30-18:00");
		MypageReservationsResDto expectedReservation2 = MypageReservationsResDto.builder()
			.thingId(reservation2.getThing().getId())
			.reservationDate(reservation2.getReservationDate())
			.reservationStartTime(reservation2.getReservationStartTime())
			.reservationEndTime(reservation2.getReservationEndTime())
			.thingImageUrl(reservation2.getThing().getImageUrl())
			.build();

		Reservation reservation3 = buildMemberReservation.get("now+1d/13:00-13:30");
		MypageReservationsResDto expectedReservation3 = MypageReservationsResDto.builder()
			.thingId(reservation3.getThing().getId())
			.reservationDate(reservation3.getReservationDate())
			.reservationStartTime(reservation3.getReservationStartTime())
			.reservationEndTime(reservation3.getReservationEndTime())
			.thingImageUrl(reservation3.getThing().getImageUrl())
			.build();

		Reservation reservation4 = buildMemberReservation.get("now+5d/10:00-10:30");
		MypageReservationsResDto expectedReservation4 = MypageReservationsResDto.builder()
			.thingId(reservation4.getThing().getId())
			.reservationDate(reservation4.getReservationDate())
			.reservationStartTime(reservation4.getReservationStartTime())
			.reservationEndTime(reservation4.getReservationEndTime())
			.thingImageUrl(reservation4.getThing().getImageUrl())
			.build();

		Mockito.when(memberRepository.findById(Mockito.any(Long.class))).thenReturn(Optional.of(buildMember));
		Mockito.when(reservationRepository.findAllByMemberIdAndStatusEqualsAndReservationDateBetweenOrderByReservationDate(Mockito.any(Long.class), Mockito.any(Reservation.Status.class), Mockito.any(LocalDate.class), Mockito.any(LocalDate.class))).thenReturn(buildMonthlyReservations);
		Mockito.when(reservationRepository.findAllByMemberIdAndStatusEqualsAndReservationDateEqualsAndReservationStartTimeIsGreaterThanOrderByReservationDate(Mockito.any(Long.class), Mockito.any(Reservation.Status.class), Mockito.any(LocalDate.class), Mockito.any(LocalTime.class))).thenReturn(buildScheduledReservations);

		// when
		MypageInfoResDto mypageInfo = memberService.getMypageInfo(2L);

		// then
		List<MypageReservationsResDto> monthlyReservation = mypageInfo.getMonthlyReservation();
		List<MypageReservationsResDto> scheduledReservation = mypageInfo.getScheduledReservation();
		assertThat(monthlyReservation).usingRecursiveFieldByFieldElementComparator()
			.containsExactly(expectedReservation1, expectedReservation2, expectedReservation3, expectedReservation4);
		assertThat(scheduledReservation).usingRecursiveFieldByFieldElementComparator()
			.containsExactly(expectedReservation3, expectedReservation4);

	}
}
