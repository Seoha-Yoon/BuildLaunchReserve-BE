package com.buildlaunchservice.BuildLaunchReserve.model.responseDto;

import com.buildlaunchservice.BuildLaunchReserve.entity.Team;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RetrieveTeamsResDto {

	private Long id;
	private String name;

	public RetrieveTeamsResDto(Team team) {
		this.id = team.getId();
		this.name = team.getName();
	}
}
