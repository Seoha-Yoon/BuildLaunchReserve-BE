package com.buildlaunchservice.BuildLaunchReserve.model.responseDto;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import com.buildlaunchservice.BuildLaunchReserve.model.ReserveStatusDto;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Data
@Builder
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class RetrieveReserveStatusResDto {

	private Long thingId;
	private String date;
	private List<ReservedDto> reservedDtoList = new ArrayList<>();
	private List<WaitDto> waitDtoList = new ArrayList<>();

	public RetrieveReserveStatusResDto(Long thingId, LocalDate targetDate, List<ReserveStatusDto> reservationCompleteList, List<ReserveStatusDto> reservationWaitList){
		this.thingId = thingId;
		this.date = targetDate.toString();

		DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

		if(reservationCompleteList != null){
			reservationCompleteList.forEach(r -> this.reservedDtoList.add(new ReservedDto(r.getNickname(), r.getProfileImageUrl(),
				r.getStartTime().format(dateTimeFormatter), r.getEndTime().format(dateTimeFormatter))));
		}

		if(reservationWaitList != null){
			reservationWaitList.forEach(r ->
				this.waitDtoList.add(new WaitDto(r.getNickname(), r.getProfileImageUrl(),
						r.getStartTime().format(dateTimeFormatter), r.getEndTime().format(dateTimeFormatter))
				));
		}

	}

	@Getter
	@NoArgsConstructor
	@AllArgsConstructor
	public class ReservedDto {

		private String nickname;
		private String profileImageUrl;
		private String startTime;
		private String endTime;

	}

	@Getter
	@AllArgsConstructor
	@NoArgsConstructor
	public class WaitDto {

		private String nickname;
		private String profileImageUrl;
		private String startTime;
		private String endTime;

	}
}
