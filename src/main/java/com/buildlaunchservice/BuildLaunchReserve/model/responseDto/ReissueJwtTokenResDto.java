package com.buildlaunchservice.BuildLaunchReserve.model.responseDto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReissueJwtTokenResDto {

	private String accessToken;

}
