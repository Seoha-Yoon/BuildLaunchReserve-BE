package com.buildlaunchservice.BuildLaunchReserve.model.responseDto;

import com.fasterxml.jackson.annotation.JsonProperty;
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
public class RetrieveThingReserveStatusResDto {

	@JsonProperty(value = "isFree")
	private boolean isFree;

	@JsonProperty(value = "isReserveAvailTime")
	private boolean isReserveAvailTime;
}
