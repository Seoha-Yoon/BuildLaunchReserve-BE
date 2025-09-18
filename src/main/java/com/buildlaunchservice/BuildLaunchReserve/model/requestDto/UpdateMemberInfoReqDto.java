package com.buildlaunchservice.BuildLaunchReserve.model.requestDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Generated;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Setter
@Getter
public class UpdateMemberInfoReqDto {

	private String nickname;
	private Long teamId;

}
