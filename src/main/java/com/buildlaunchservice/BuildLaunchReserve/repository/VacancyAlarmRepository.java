package com.buildlaunchservice.BuildLaunchReserve.repository;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.buildlaunchservice.BuildLaunchReserve.entity.Member;
import com.buildlaunchservice.BuildLaunchReserve.entity.VacancyAlarm;
import com.buildlaunchservice.BuildLaunchReserve.enums.Status;

@Repository
public interface VacancyAlarmRepository extends JpaRepository<VacancyAlarm, Long>, QVacancyAlarmRepository {

	List<VacancyAlarm> findAllByDayOfWeek(DayOfWeek dayOfWeek);
	List<VacancyAlarm> findAllByDayOfWeekInAndVacancyStartTimeAndVacancyEndTimeAndStatus(List<DayOfWeek> dayOfWeeks, LocalTime vacancyStartTime, LocalTime vacancyEndTime, Status status);
	List<VacancyAlarm> findAllByMemberAndGroupIdAndStatus(Member member, Long groupId, Status status);
	List<VacancyAlarm> findAllByGroupIdAndStatus(Long groupId, Status status);
	List<VacancyAlarm> findAllByMemberAndStatus(Member member, Status status);
}
