package com.buildlaunchservice.BuildLaunchReserve.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RedisRefreshTokenDataDto {
	private Long memberId;
	private String clientDeviceId;
}
