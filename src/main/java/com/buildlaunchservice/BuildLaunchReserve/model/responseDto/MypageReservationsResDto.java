package com.buildlaunchservice.BuildLaunchReserve.model.responseDto;

import java.time.LocalDate;
import java.time.LocalTime;

import com.buildlaunchservice.BuildLaunchReserve.entity.Reservation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MypageReservationsResDto {

	private Long thingId;
	private LocalDate reservationDate;
	private LocalTime reservationStartTime;
	private LocalTime reservationEndTime;
	private String thingImageUrl;
	private String reservationLabel;

	public MypageReservationsResDto(Reservation reservation){
		this.thingId = reservation.getThing().getId();
		this.reservationDate = reservation.getReservationDate();
		this.reservationStartTime = reservation.getReservationStartTime();
		this.reservationEndTime = reservation.getReservationEndTime();
		this.thingImageUrl = reservation.getThing().getImageUrl();
	}
}