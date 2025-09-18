package com.buildlaunchservice.BuildLaunchReserve.model.responseDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateVacancyAlarmResDto {

	private Long vacancyAlarmGroupId;

}
