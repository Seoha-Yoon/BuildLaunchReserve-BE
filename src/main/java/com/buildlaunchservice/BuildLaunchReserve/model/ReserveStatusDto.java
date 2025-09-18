package com.buildlaunchservice.BuildLaunchReserve.model;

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
public class ReserveStatusDto {

	private String nickname;
	private String profileImageUrl;
	private LocalTime startTime;
	private LocalTime endTime;
}
