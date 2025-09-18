package com.buildlaunchservice.BuildLaunchReserve.model.responseDto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import com.buildlaunchservice.BuildLaunchReserve.model.requestDto.CreateReservationReqDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateReservationResDto {

	private String nickName;
	private String reserveDate;
	private String startTime;
	private String endTime;

	public CreateReservationResDto(String nickName, LocalDate reserveDate, LocalTime startTime, LocalTime endTime) {
		this.nickName = nickName;

		DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
		DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

		this.reserveDate = reserveDate.format(dateFormatter);
		this.startTime = startTime.format(timeFormatter);
		this.endTime = endTime.format(timeFormatter);
	}
}
