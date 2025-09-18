package com.buildlaunchservice.BuildLaunchReserve.model.responseDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RetrieveMemberInfoResDto {

	private String nickName;
	private String email;
	private String profileImgUrl;
	private Center center;
	private Team team;
	private boolean isFirst;

	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class Center {
		private Long centerId;
		private String centerName;
	}

	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class Team {
		private Long teamId;
		private String teamName;
	}

}
