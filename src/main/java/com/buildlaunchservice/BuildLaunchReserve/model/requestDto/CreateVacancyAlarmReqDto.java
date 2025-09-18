package com.buildlaunchservice.BuildLaunchReserve.model.requestDto;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateVacancyAlarmReqDto {

	@NotNull private Long thingId;
	@NotNull private List<DayOfWeek> days;
	@NotNull private LocalTime startTime;
	@NotNull private LocalTime endTime;

}
