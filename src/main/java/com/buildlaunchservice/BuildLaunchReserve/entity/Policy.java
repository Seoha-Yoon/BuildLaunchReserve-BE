package com.buildlaunchservice.BuildLaunchReserve.entity;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "policy")
@Builder
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class Policy extends BaseAuditingEntity {

	@Id
	@Column(name = "policy_id")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "avail_start_time")
	@Temporal(TemporalType.TIME)
	private LocalTime availStartTime;

	@Column(name = "avail_end_time")
	@Temporal(TemporalType.TIME)
	private LocalTime availEndTime;

	@Column(name = "avail_day_code")
	@Enumerated(EnumType.STRING)
	private AvailDayCode availDayCode;

	@Column(name = "avail_reserve_day_before")
	private int availReserveDayBefore;

	@Column(name = "interval_min")
	private int intervalMin;

	@Column(name = "avail_count_per_day")
	private int availCountPerDay;

	@Column(name = "status")
	@Enumerated(EnumType.STRING)
	private Status status;

	@Builder.Default
	@OneToMany(mappedBy = "policy")
	private List<Thing> thingList = new ArrayList<>();

	public enum Status {
		INACTIVE, ACTIVE
	}

	@Getter
	public enum AvailDayCode {
		ALL("전일"), WEEKDAYS("평일"), WEEKEND("주말");

		private String label;

		AvailDayCode(String label){
			this.label = label;
		}
	}
}
