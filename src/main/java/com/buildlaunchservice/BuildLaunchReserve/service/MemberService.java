package com.buildlaunchservice.BuildLaunchReserve.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.buildlaunchservice.BuildLaunchReserve.constant.ErrorCode;
import com.buildlaunchservice.BuildLaunchReserve.entity.Member;
import com.buildlaunchservice.BuildLaunchReserve.entity.Team;
import com.buildlaunchservice.BuildLaunchReserve.exception.RestApiException;
import com.buildlaunchservice.BuildLaunchReserve.model.responseDto.RetrieveMemberInfoResDto;
import com.buildlaunchservice.BuildLaunchReserve.repository.MemberRepository;

import static com.buildlaunchservice.BuildLaunchReserve.constant.ErrorCode.*;

import java.time.LocalDate;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import com.buildlaunchservice.BuildLaunchReserve.entity.Reservation;
import com.buildlaunchservice.BuildLaunchReserve.model.MypageInfoResDto;
import com.buildlaunchservice.BuildLaunchReserve.model.responseDto.MypageReservationsResDto;
import com.buildlaunchservice.BuildLaunchReserve.repository.ReservationRepository;

import com.buildlaunchservice.BuildLaunchReserve.repository.TeamRepository;
import com.buildlaunchservice.BuildLaunchReserve.util.DateTimeUtil;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class MemberService {

	private final MemberRepository memberRepository;
	private final TeamRepository teamRepository;
	private final ReservationRepository reservationRepository;

	@Transactional
	public RetrieveMemberInfoResDto retrieveMemberInfo(Long memberId) {

		Member member = memberRepository.findByIdWithCenter(memberId).orElseThrow(() -> new RestApiException(
			ErrorCode.MEMBER_NOT_EXIST));

		// 회원 가입 시, 팀 입력 전의 경우 고려
		RetrieveMemberInfoResDto.Team team = null;
		if(member.getTeam() != null) {
			team = RetrieveMemberInfoResDto.Team.builder()
				.teamId(member.getTeam().getId())
				.teamName(member.getTeam().getName())
				.build();
		}

		return RetrieveMemberInfoResDto.builder()
			.email(member.getEmail())
			.nickName(member.getNickname())
			.profileImgUrl(member.getProfileImageUrl())
			.center(RetrieveMemberInfoResDto.Center.builder()
				.centerId(member.getCenter().getId())
				.centerName(member.getCenter().getName().code())
				.build())
			.team(team)
			.isFirst(member.getTeam() == null ? Boolean.TRUE : Boolean.FALSE)
			.build();

	}

	@Transactional()
	public void updateMemberInfo(Long memberId, String nickname, Long teamId) {

		Member member = memberRepository.findById(memberId).orElseThrow(() -> new RestApiException(
			ErrorCode.MEMBER_NOT_EXIST));

		Team newTeam = teamRepository.findByIdAndStatus(teamId, Team.Status.ACTIVE)
			.orElseThrow(() -> new RestApiException(
				TEAM_NOT_FOUND));

		member.updateInfo(nickname, newTeam);

	}

	public MypageInfoResDto getMypageInfo(Long memberId){
		Member member = memberRepository.findById(memberId).orElseThrow(() -> new RestApiException(RESOURCE_NOT_FOUND));
		LocalDate today = LocalDate.now();
		LocalTime currentTime = LocalTime.now();

		List<Reservation> monthlyList = reservationRepository.findAllByMemberIdAndStatusEqualsAndReservationDateBetweenOrderByReservationDate(memberId, Reservation.Status.COMPLETE,
			DateTimeUtil.getStartDateOfMonth(today), DateTimeUtil.getEndDateOfMonth(today));
		List<Reservation> scheduledList= reservationRepository.findAllByMemberIdAndStatusEqualsAndReservationDateEqualsAndReservationStartTimeIsGreaterThanOrderByReservationDate(memberId, Reservation.Status.COMPLETE, today, currentTime);
		scheduledList.addAll(reservationRepository.findAllByMemberIdAndStatusEqualsAndReservationDateIsGreaterThanOrderByReservationDate(memberId, Reservation.Status.COMPLETE, today));
		List<MypageReservationsResDto> monthlyReserveList = new ArrayList<>();
		monthlyList.forEach(reservation -> {
				MypageReservationsResDto mypageReservationsResDto = new MypageReservationsResDto(reservation);
				if(reservation.getReservationDate().isAfter(LocalDate.now())){
					mypageReservationsResDto.setReservationLabel("SCHEDULED");
				}else if(reservation.getReservationDate().isBefore(LocalDate.now())){
					mypageReservationsResDto.setReservationLabel("COMPLETED");
				}else if(reservation.getReservationDate().equals(LocalDate.now())){
					if(reservation.getReservationEndTime().isBefore(LocalTime.now())){
						mypageReservationsResDto.setReservationLabel("COMPLETED");
					}else if(reservation.getReservationStartTime().isBefore(LocalTime.now()) && reservation.getReservationEndTime().isAfter(LocalTime.now())){
						mypageReservationsResDto.setReservationLabel("INPROGRESS");
					}else{
						mypageReservationsResDto.setReservationLabel("SCHEDULED");
					}
				}
				monthlyReserveList.add(mypageReservationsResDto);
			}
		);

		List<MypageReservationsResDto> scheduledReservationList = new ArrayList<>();
		scheduledList.forEach(reservation -> scheduledReservationList.add(new MypageReservationsResDto(reservation)));

		MypageInfoResDto mypageInfoRes = MypageInfoResDto.builder()
						.monthlyReservation(monthlyReserveList)
						.scheduledReservation(scheduledReservationList)
						.build();

		return mypageInfoRes;

	}

}
