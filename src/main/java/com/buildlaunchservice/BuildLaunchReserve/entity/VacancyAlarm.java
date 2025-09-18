package com.buildlaunchservice.BuildLaunchReserve.entity;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

import com.buildlaunchservice.BuildLaunchReserve.enums.Status;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "vacancy_alarm")
@Builder
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class VacancyAlarm extends BaseAuditingEntity{

	@Id
	@Column(name = "vacancy_alarm_id")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "vacancy_alarm_group_id")
	@Setter
	private Long groupId;

	@ManyToOne(fetch = FetchType.LAZY)
	@NotNull
	@JoinColumn(name = "thing_id")
	private Thing thing;

	@ManyToOne(fetch = FetchType.LAZY)
	@NotNull
	@JoinColumn(name = "member_id")
	private Member member;

	@Column(name = "status", length = 20)
	@NotNull
	private Status status;

	@Column(name = "day_of_week")
	@NotNull
	private DayOfWeek dayOfWeek;

	@Column(name = "vacancy_start_time")
	@NotNull
	@Temporal(TemporalType.TIME)
	private LocalTime vacancyStartTime;

	@Column(name = "vacancy_end_time")
	@Temporal(TemporalType.TIME)
	private LocalTime vacancyEndTime;

	public static VacancyAlarm ofActive(Thing thing, Member member, DayOfWeek dayOfWeek, LocalTime vacancyStartTime, LocalTime vacancyEndTime) {
		return VacancyAlarm.builder()
			.thing(thing)
			.member(member)
			.dayOfWeek(dayOfWeek)
			.vacancyStartTime(vacancyStartTime)
			.vacancyEndTime(vacancyEndTime)
			.status(Status.ACTIVE)
			.build();
	}

	public boolean isTimeDuplicate(LocalTime vacancyStartTime, LocalTime vacancyEndTime) {

		return vacancyStartTime.equals(this.vacancyStartTime) && vacancyEndTime.equals(this.vacancyEndTime);

	}

	public void createGroup(List<VacancyAlarm> targets) {
		targets.forEach(e -> e.setGroupId(this.getId()));
	}
}
