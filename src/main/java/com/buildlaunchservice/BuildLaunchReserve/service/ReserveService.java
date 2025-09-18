package com.buildlaunchservice.BuildLaunchReserve.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.buildlaunchservice.BuildLaunchReserve.constant.ErrorCode;
import com.buildlaunchservice.BuildLaunchReserve.entity.Member;
import com.buildlaunchservice.BuildLaunchReserve.entity.Policy;
import com.buildlaunchservice.BuildLaunchReserve.entity.Reservation;
import com.buildlaunchservice.BuildLaunchReserve.entity.Thing;
import com.buildlaunchservice.BuildLaunchReserve.exception.RestApiException;
import com.buildlaunchservice.BuildLaunchReserve.model.ReserveStatusDto;
import com.buildlaunchservice.BuildLaunchReserve.model.requestDto.CreateReservationReqDto;
import com.buildlaunchservice.BuildLaunchReserve.model.requestDto.DeleteReserveReqDto;
import com.buildlaunchservice.BuildLaunchReserve.model.responseDto.CreateReservationResDto;
import com.buildlaunchservice.BuildLaunchReserve.model.responseDto.RetrieveReserveStatusAnonymousResDto;
import com.buildlaunchservice.BuildLaunchReserve.model.responseDto.RetrieveReserveStatusResDto;
import com.buildlaunchservice.BuildLaunchReserve.repository.MemberRepository;
import com.buildlaunchservice.BuildLaunchReserve.repository.ReservationRepository;
import com.buildlaunchservice.BuildLaunchReserve.repository.ThingRepository;
import com.buildlaunchservice.BuildLaunchReserve.util.AwsSnsUtil;
import lombok.RequiredArgsConstructor;
import software.amazon.awssdk.services.sns.SnsClient;

@Service
@RequiredArgsConstructor
public class ReserveService {

	private final ReservationRepository reservationRepository;

	private final MemberRepository memberRepository;

	private final ThingRepository thingRepository;

	private final AwsSnsUtil awsSnsUtil;

	@Value("${redis.lock.prefix.reserve}")
	private String lockKeyPrefix;

	public RetrieveReserveStatusResDto retrieveReserveStatus(Long thingId, LocalDate targetDate) {
		Thing thing = thingRepository.findById(thingId)
			.orElseThrow(() -> new RestApiException(ErrorCode.RESERVE_THING_NOT_FOUND));

		List<ReserveStatusDto> reservationCompleteList = reservationRepository.findByThingAndReservationDateAndStatus(
			thing, targetDate, Reservation.Status.COMPLETE);
		List<ReserveStatusDto> reservationWaitList = reservationRepository.findByThingAndReservationDateAndStatus(
			thing, targetDate, Reservation.Status.WAIT);

		return new RetrieveReserveStatusResDto(thingId, targetDate, reservationCompleteList, reservationWaitList);
	}

	public RetrieveReserveStatusAnonymousResDto retrieveReserveStatusAnonymous(Long thingId, LocalDate targetDate) {
		Thing thing = thingRepository.findById(thingId)
			.orElseThrow(() -> new RestApiException(ErrorCode.RESERVE_THING_NOT_FOUND));

		List<ReserveStatusDto> reservationCompleteList = reservationRepository.findByThingAndReservationDateAndStatus(
			thing, targetDate, Reservation.Status.COMPLETE);

		return new RetrieveReserveStatusAnonymousResDto(thingId, targetDate, reservationCompleteList);

	}

	@Transactional(rollbackFor = {Exception.class}, propagation = Propagation.REQUIRES_NEW)
	public CreateReservationResDto createReservation(Long thingId, Long memberId,
		CreateReservationReqDto createReservationReqDto) {

		Thing thing = thingRepository.findByIdWithFetchJoin(thingId)
			.orElseThrow(() -> new RestApiException(ErrorCode.RESERVE_THING_NOT_FOUND));

		Member member = memberRepository.findById(memberId)
			.orElseThrow(() -> new RestApiException(ErrorCode.RESERVE_MEMBER_NOT_FOUND));

		// 예약 마감 시간 10분 전이 지난 후, 예약 하는 경우 Validate
		if (LocalDateTime.now()
			.isAfter(
				LocalDateTime.of(createReservationReqDto.getReserveDate(), createReservationReqDto.getEndTime()).minusMinutes(10))) {
			throw new RestApiException(ErrorCode.RESERVE_AFTER_END_TIME);
		}

		// 예약 요청 파라미터가 예약 대상의 예약 정책에 부합하는지 Validate
		checkThingPolicy(member, thing, createReservationReqDto);

		Optional<Reservation> existedReservation = reservationRepository.findByThingAndReservationDateAndReservationStartTimeAndReservationEndTimeAndStatus(
			thing, createReservationReqDto.getReserveDate(),
			createReservationReqDto.getStartTime(), createReservationReqDto.getEndTime(),
			Reservation.Status.COMPLETE);

		if (existedReservation.isPresent()) {
			throw new RestApiException(ErrorCode.RESERVE_ALREADY_EXIST);
		}

		// 예약 진행
		Reservation reserve = Reservation.builder()
			.member(member)
			.thing(thing)
			.reservationDate(createReservationReqDto.getReserveDate())
			.reservationStartTime(createReservationReqDto.getStartTime())
			.reservationEndTime(createReservationReqDto.getEndTime())
			.status(Reservation.Status.COMPLETE)
			.notiStatus(Reservation.NotiStatus.COMPLETE)
			.build();

		reservationRepository.saveAndFlush(reserve);

		// 알림 전송
		awsSnsUtil.publishReserveCompleteMessage(member.getCenter().getName().code(), member.getEmail(),
			member.getNickname(), member.getSlackUserId(), thing.getName(), thing.getId(),
			createReservationReqDto.getReserveDate(), createReservationReqDto.getStartTime(),
			createReservationReqDto.getEndTime());

		return new CreateReservationResDto(member.getNickname(), createReservationReqDto.getReserveDate(),
			createReservationReqDto.getStartTime(), createReservationReqDto.getEndTime());

	}

	@Transactional(rollbackFor = {Exception.class})
	public void deleteReserve(Long thingId, Long memberId, DeleteReserveReqDto deleteReserveReqDto) {
		Thing thing = thingRepository.findById(thingId)
			.orElseThrow(() -> new RestApiException(ErrorCode.RESERVE_THING_NOT_FOUND));
		Member member = memberRepository.findById(memberId)
			.orElseThrow(() -> new RestApiException(ErrorCode.RESERVE_MEMBER_NOT_FOUND));

		Reservation reservation = reservationRepository.findByThingAndMemberAndReservationDateAndReservationStartTimeAndReservationEndTimeAndStatus(
				thing, member, deleteReserveReqDto.getReserveDate(), deleteReserveReqDto.getStartTime(),
				deleteReserveReqDto.getEndTime(), Reservation.Status.COMPLETE)
			.orElseThrow(() -> new RestApiException(ErrorCode.RESERVE_NOT_FOUND));

		reservation.cancel();
		reservationRepository.flush();

		awsSnsUtil.publishReserveCancelMessage(member.getCenter().getName().code(), member.getEmail(),
			member.getNickname(), member.getSlackUserId(),
			thing.getName(), reservation.getReservationDate(), reservation.getReservationStartTime(),
			reservation.getReservationEndTime(), "본인 취소");

	}

	private void checkThingPolicy(Member member, Thing thing, CreateReservationReqDto dto) throws RestApiException {
		Policy policy = thing.getPolicy();

		// 예약 시간 interval이 올바른지 확인
		int intervalMin = policy.getIntervalMin();
		if (ChronoUnit.MINUTES.between(dto.getStartTime(), dto.getEndTime()) != intervalMin) {
			throw new RestApiException(ErrorCode.RESERVE_INTERVAL_MIN_NOT_MATCHED);
		}

		// 현재 서버시간이 예약 가능한 날짜에 있는지 확인
		LocalDate reserveDate = dto.getReserveDate();
		int availReserveDayBefore = policy.getAvailReserveDayBefore();
		LocalDate now = LocalDate.now();
		LocalDate availStartDate = reserveDate.minusDays(availReserveDayBefore);

		if (availReserveDayBefore != -1) {
			// 예약 가
			if (now.isAfter(availStartDate) == false && now.isEqual(availStartDate) == false) {
				throw new RestApiException(ErrorCode.RESERVE_NOT_AVAIL_DURATION);
			}
		}

		// 예약 가능 시간 내, 예약하였는지 validate
		LocalTime availStartTime = policy.getAvailStartTime();
		LocalTime availEndTime = policy.getAvailEndTime();

		if (availEndTime.compareTo(availStartTime) != 0) {

			if (availStartTime.compareTo(availEndTime) < 0) {
				// 예약 가능 시작 시간 < 예약 가능 마감 시간 인 경우 ex. 13시 ~ 20시
				if (dto.getStartTime().compareTo(availStartTime) < 0
					|| dto.getStartTime().compareTo(availEndTime) > 0) {
					throw new RestApiException(ErrorCode.RESERVE_NOT_AVAIL_TIME);
				}
			} else {
				// 예약 가능 시작 시간 > 예약 가능 마감 시간 인 경우 ex. 21시 ~ 1시
				if (dto.getStartTime().compareTo(availEndTime) > 0 && dto.getStartTime().compareTo(availStartTime) < 0) {
					throw new RestApiException(ErrorCode.RESERVE_NOT_AVAIL_TIME);
				}
			}

		}

		// 예약 가능 요일 내에 예약하였는지 validate
		Policy.AvailDayCode availDayCode = policy.getAvailDayCode();
		DayOfWeek reserveDayOfWeek = dto.getReserveDate().getDayOfWeek();

		if (availDayCode.equals(Policy.AvailDayCode.WEEKDAYS)) {
			if (reserveDayOfWeek == DayOfWeek.SATURDAY || reserveDayOfWeek == DayOfWeek.SUNDAY) {
				throw new RestApiException(ErrorCode.RESERVE_NOT_AVAIL_DAY);
			}
		} else if (availDayCode.equals(Policy.AvailDayCode.WEEKEND)) {
			if (!(reserveDayOfWeek == DayOfWeek.SATURDAY || reserveDayOfWeek == DayOfWeek.SUNDAY)) {
				throw new RestApiException(ErrorCode.RESERVE_NOT_AVAIL_DAY);
			}
		}

		// 당일 최대 예약 건수를 지켰는지 확인
		int availCountPerDay = policy.getAvailCountPerDay();
		if (reservationRepository.countByThingAndMemberAndReservationDateAndStatus(thing, member, dto.getReserveDate(),
			Reservation.Status.COMPLETE)
			>= (long)availCountPerDay) {
			throw new RestApiException(ErrorCode.RESERVE_AVAIL_COUNT_PER_DAY_EXCEED);
		}
	}
}
