package com.buildlaunchservice.BuildLaunchReserve.model.responseDto;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.buildlaunchservice.BuildLaunchReserve.entity.Reservation;
import com.buildlaunchservice.BuildLaunchReserve.model.ReserveStatusDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@Builder
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class RetrieveReserveStatusAnonymousResDto {

	private Long thingId;
	private String date;
	private List<ReservedDto> reservedDtoList = new ArrayList<>();

	@Builder
	@Getter
	@Setter
	@NoArgsConstructor
	@AllArgsConstructor
	public static class ReservedDto {
		private String startTime;
		private String endTime;
	}

	public RetrieveReserveStatusAnonymousResDto(Long thingId, LocalDate targetDate, List<ReserveStatusDto> reservationCompleteList) {
		this.thingId = thingId;
		this.date = targetDate.toString();

		DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

		if(reservationCompleteList != null) {
			List<ReservedDto> reservedDtoList = reservationCompleteList.stream().map(e -> ReservedDto.builder()
					.startTime(e.getStartTime().format(dateTimeFormatter))
					.endTime(e.getEndTime().format(dateTimeFormatter))
					.build())
				.collect(Collectors.toList());
			this.reservedDtoList = reservedDtoList;
		}

	}
}
