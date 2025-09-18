package com.buildlaunchservice.BuildLaunchReserve.model.requestDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReissueAccessTokenReqDto {

	private String clientDeviceId;

}
