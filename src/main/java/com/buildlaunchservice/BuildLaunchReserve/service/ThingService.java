package com.buildlaunchservice.BuildLaunchReserve.service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;

import com.buildlaunchservice.BuildLaunchReserve.constant.ErrorCode;
import com.buildlaunchservice.BuildLaunchReserve.entity.Policy;
import com.buildlaunchservice.BuildLaunchReserve.entity.Reservation;
import com.buildlaunchservice.BuildLaunchReserve.entity.Thing;
import com.buildlaunchservice.BuildLaunchReserve.exception.RestApiException;
import com.buildlaunchservice.BuildLaunchReserve.model.responseDto.RetrieveThingInfoResDto;
import com.buildlaunchservice.BuildLaunchReserve.model.responseDto.RetrieveThingPolicyResDto;
import com.buildlaunchservice.BuildLaunchReserve.model.responseDto.RetrieveThingReserveStatusResDto;
import com.buildlaunchservice.BuildLaunchReserve.model.responseDto.RetrieveThingsInfoResDto;
import com.buildlaunchservice.BuildLaunchReserve.repository.PolicyRepository;
import com.buildlaunchservice.BuildLaunchReserve.repository.ReservationRepository;
import com.buildlaunchservice.BuildLaunchReserve.repository.ThingRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ThingService {

	private final ThingRepository thingRepository;
	private final ReservationRepository reservationRepository;

	public RetrieveThingPolicyResDto retrieveThingPolicy(Long thingId) {
		Thing thing = thingRepository.findById(thingId).orElseThrow(() -> new RestApiException(ErrorCode.THING_NOT_FOUND));

		return new RetrieveThingPolicyResDto(thingId, thing.getPolicy());
	}

	public RetrieveThingInfoResDto retrieveThingInfo(Long thingId) {
		Thing thing = thingRepository.findById(thingId)
			.orElseThrow(() -> new RestApiException(ErrorCode.THING_NOT_FOUND));

		return RetrieveThingInfoResDto.builder()
			.thingId(thing.getId())
			.name(thing.getName())
			.imageUrl(thing.getImageUrl())
			.description(thing.getDescription())
			.build();
	}

	public List<RetrieveThingsInfoResDto> retrieveThingsInfoList(){
		List<Thing> thingsList = thingRepository.findAllByStatusEquals(Thing.Status.ACTIVE);
		List<RetrieveThingsInfoResDto> thingsInfoList = new ArrayList<>();
		thingsList.forEach( thingInfo -> thingsInfoList.add(new RetrieveThingsInfoResDto(thingInfo)));
		return thingsInfoList;
	}

	public RetrieveThingReserveStatusResDto retrieveThingReserveStatus(Long thingId) {

		Thing thing = thingRepository.findById(thingId).orElseThrow(() -> new RestApiException(ErrorCode.THING_NOT_FOUND));

		LocalTime nowTime = LocalTime.now();
		DayOfWeek nowDayOfWeek = LocalDateTime.now().getDayOfWeek();
		LocalTime availStartTime = thing.getPolicy().getAvailStartTime();
		LocalTime availEndTime = thing.getPolicy().getAvailEndTime();
		Policy.AvailDayCode availDayCode = thing.getPolicy().getAvailDayCode();

		Boolean isReserveAvailTime = true;

		if (availStartTime.compareTo(availEndTime) < 0) {
			// 예약 가능 시작 시간 < 예약 가능 마감 시간 인 경우 ex. 13시 ~ 20시
			if (nowTime.compareTo(availStartTime) < 0
					|| nowTime.compareTo(availEndTime) > 0) {
					isReserveAvailTime = false;
				}
		} else {
			// 예약 가능 시작 시간 > 예약 가능 마감 시간 인 경우 ex. 21시 ~ 1시
			if (nowTime.compareTo(availEndTime) > 0 && nowTime.compareTo(availStartTime) < 0) {
					isReserveAvailTime = false;
				}
		}

		if (availDayCode.equals(Policy.AvailDayCode.WEEKDAYS)) {
			if (nowDayOfWeek.equals(DayOfWeek.SATURDAY )|| nowDayOfWeek.equals(DayOfWeek.SUNDAY)) {
				isReserveAvailTime = false;
			}
		} else if (availDayCode.equals(Policy.AvailDayCode.WEEKEND)) {
			if (!nowDayOfWeek.equals(DayOfWeek.SATURDAY) || !nowDayOfWeek.equals(DayOfWeek.SUNDAY)) {
				isReserveAvailTime = false;
			}
		}


		boolean useYn = reservationRepository.existsByThingAndReservationDateAndReservationStartTimeLessThanAndReservationEndTimeGreaterThanAndAndStatus(
			thing,
			LocalDate.now(), LocalTime.now(), LocalTime.now(), Reservation.Status.COMPLETE);

		return RetrieveThingReserveStatusResDto.builder()
			.isFree(useYn==true ? false : true)
			.isReserveAvailTime(isReserveAvailTime)
			.build();

	}

}
