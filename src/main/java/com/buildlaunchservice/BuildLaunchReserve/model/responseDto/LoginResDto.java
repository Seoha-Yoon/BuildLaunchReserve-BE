package com.buildlaunchservice.BuildLaunchReserve.model.responseDto;

import com.buildlaunchservice.BuildLaunchReserve.util.JwtUtil;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LoginResDto {

	private String accessToken;

	private Boolean isFirst;

	private String clientDeviceId;

	public String getAccessToken(){ return accessToken;}

	public Boolean getFirst() {
		return isFirst;
	}
}
