package com.buildlaunchservice.BuildLaunchReserve.model.requestDto;

import com.buildlaunchservice.BuildLaunchReserve.entity.Team;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateMemberTeamAtSignInReqDto {
	private String name;

	public UpdateMemberTeamAtSignInReqDto(Team team) {
		this.name = team.getName();
	}
}
