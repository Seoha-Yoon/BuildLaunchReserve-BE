package com.buildlaunchservice.BuildLaunchReserve.service;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.buildlaunchservice.BuildLaunchReserve.model.responseDto.RetrieveVacancyAlarmResDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.buildlaunchservice.BuildLaunchReserve.constant.ErrorCode;
import com.buildlaunchservice.BuildLaunchReserve.entity.Member;
import com.buildlaunchservice.BuildLaunchReserve.entity.Thing;
import com.buildlaunchservice.BuildLaunchReserve.entity.VacancyAlarm;
import com.buildlaunchservice.BuildLaunchReserve.enums.Status;
import com.buildlaunchservice.BuildLaunchReserve.exception.RestApiException;
import com.buildlaunchservice.BuildLaunchReserve.repository.MemberRepository;
import com.buildlaunchservice.BuildLaunchReserve.repository.ThingRepository;
import com.buildlaunchservice.BuildLaunchReserve.repository.VacancyAlarmRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class VacancyAlarmService {

	private static final Integer MAX_REGISTER_COUNT = 3;

	private final VacancyAlarmRepository vacancyAlarmRepository;
	private final MemberRepository memberRepository;
	private final ThingRepository thingRepository;

	@Transactional
	public Long createVacancyAlarm(Long memberId, Long thingId, List<DayOfWeek> days, LocalTime startTime, LocalTime endTime) {

		Member member = memberRepository.findById(memberId)
			.orElseThrow(() -> new RestApiException(ErrorCode.VACANCY_ALARM_MEMBER_NOT_EXIST));
		Thing thing = thingRepository.findByIdAndStatus(thingId, Thing.Status.ACTIVE)
			.orElseThrow(() -> new RestApiException(ErrorCode.VACANCY_ALARM_THING_NOT_EXIST));

		List<VacancyAlarm> savedVacancyAlarms = vacancyAlarmRepository.findAllByMemberAndStatus(member,
			Status.ACTIVE);
		Map<Long, List<VacancyAlarm>> savedVacancyAlarmsGroupMap = savedVacancyAlarms.stream()
			.collect(Collectors.groupingBy(VacancyAlarm::getGroupId));

		checkDuplicate(savedVacancyAlarms, startTime, endTime);
		checkMaxCount(savedVacancyAlarmsGroupMap);

		List<VacancyAlarm> vacancyAlarms = days.stream()
			.map(day -> VacancyAlarm.ofActive(thing, member, day, startTime, endTime))
			.collect(Collectors.toList());

		VacancyAlarm savedFirstVacancyAlarm = vacancyAlarmRepository.save(vacancyAlarms.get(0));
		savedFirstVacancyAlarm.createGroup(vacancyAlarms);

		vacancyAlarmRepository.saveAll(vacancyAlarms);

		return savedFirstVacancyAlarm.getGroupId();

	}

	private void checkDuplicate(List<VacancyAlarm> savedVacancyAlarms, LocalTime startTime, LocalTime endTime) {

		savedVacancyAlarms.forEach(e -> {
			if(e.isTimeDuplicate(startTime, endTime)) {
				StringBuilder sb = new StringBuilder();
				sb.append("(")
					.append(startTime)
					.append("~")
					.append(endTime)
					.append(")");
				throw new RestApiException(ErrorCode.VACANCY_ALARM_TIME_ALREADY_EXIST, sb.toString());
			}
		});

	}

	private void checkMaxCount(Map<Long, List<VacancyAlarm>> savedVacancyAlarmsGroupMap) {

		if(savedVacancyAlarmsGroupMap.entrySet().size() + 1 > MAX_REGISTER_COUNT) throw new RestApiException(ErrorCode.VACANCY_ALARM_MAX_EXCEED);

	}

	@Transactional
	public void deleteVacancyAlarm(Long memberId, Long vacancyAlarmGroupId) {

		Member member = memberRepository.findById(memberId)
			.orElseThrow(() -> new RestApiException(ErrorCode.VACANCY_ALARM_MEMBER_NOT_EXIST));

		List<VacancyAlarm> vacancyAlarms = vacancyAlarmRepository.findAllByMemberAndGroupIdAndStatus(
			member, vacancyAlarmGroupId, Status.ACTIVE);

		if(vacancyAlarms.isEmpty()) {
			throw new RestApiException(ErrorCode.VACANCY_ALARM_NOT_EXIST);
		}

		vacancyAlarmRepository.deleteAll(vacancyAlarms);

	}

	@Transactional
	public List<RetrieveVacancyAlarmResDto> retrieveVacancyAlarm(Long memberId) {

		Member member = memberRepository.findById(memberId)
				.orElseThrow(() -> new RestApiException(ErrorCode.VACANCY_ALARM_MEMBER_NOT_EXIST));

		List<VacancyAlarm> vacancyAlarms =  vacancyAlarmRepository.findAllByMemberAndStatus(
				member, Status.ACTIVE);

		Map<Long, List<VacancyAlarm>> groupedByGroupId = vacancyAlarms.stream()
				.collect(Collectors.groupingBy(VacancyAlarm::getGroupId));
		return RetrieveVacancyAlarmResDto.ofGroupingAlarms(groupedByGroupId);
	}


}
