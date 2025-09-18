package com.buildlaunchservice.BuildLaunchReserve.model.requestDto;

import java.time.LocalDate;
import java.time.LocalTime;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateReservationReqDto {
	private LocalDate reserveDate;
	private LocalTime startTime;
	private LocalTime endTime;
}
