package com.buildlaunchservice.BuildLaunchReserve.model.responseDto;

import com.buildlaunchservice.BuildLaunchReserve.entity.Thing;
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
public class RetrieveThingsInfoResDto {
	private Long thingId;
	private String name;
	private String imageUrl;

	public RetrieveThingsInfoResDto(Thing thing){
		this.thingId = thing.getId();
		this.name = thing.getName();
		this.imageUrl = thing.getImageUrl();
	}
}
