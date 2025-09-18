package com.buildlaunchservice.BuildLaunchReserve.entity;

import com.buildlaunchservice.BuildLaunchReserve.model.requestDto.CreateReservationReqDto;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Date;

@Entity
@Table(name = "reservation")
@Builder
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class Reservation extends BaseAuditingEntity {

	@Id
	@Column(name = "reservation_id")
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(name = "reservation_date")
	@Temporal(TemporalType.DATE)
	private LocalDate reservationDate;

	@Column(name = "reservation_start_time")
	@Temporal(TemporalType.TIME)
	private LocalTime reservationStartTime;

	@Column(name = "reservation_end_time")
	@Temporal(TemporalType.TIME)
	private LocalTime reservationEndTime;

	@Column(name = "status")
	@Enumerated(EnumType.STRING)
	private Status status;

	@Column(name = "noti_status")
	@Enumerated(EnumType.STRING)
	private NotiStatus notiStatus;

	@Column(name = "wait_priority")
	@Enumerated(EnumType.ORDINAL)
	private WaitPriority waitPriority;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "thing_id")
	private Thing thing;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "member_id")
	private Member member;

	public enum Status {
		WAIT, COMPLETE, CANCEL
	}

	public enum NotiStatus {
		COMPLETE, START_IMMINENT, END_IMMINENT, END, CANCEL
	}

	public enum WaitPriority {
		FIRST, SECOND
	}

	public void cancel() {
		this.status = Status.CANCEL;
		this.notiStatus = NotiStatus.CANCEL;
	}
}
