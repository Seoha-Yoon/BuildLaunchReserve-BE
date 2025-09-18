package com.buildlaunchservice.BuildLaunchReserve.model.responseDto;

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
public class RetrieveThingInfoResDto {

	private Long thingId;
	private String name;
	private String imageUrl;
	private String description;

}
