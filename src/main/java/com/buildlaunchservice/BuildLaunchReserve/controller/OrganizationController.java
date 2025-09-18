package com.buildlaunchservice.BuildLaunchReserve.controller;

import java.util.List;

import com.buildlaunchservice.BuildLaunchReserve.constant.ErrorCode;
import com.buildlaunchservice.BuildLaunchReserve.entity.Center;
import com.buildlaunchservice.BuildLaunchReserve.exception.RestApiException;
import com.buildlaunchservice.BuildLaunchReserve.model.responseDto.RetrieveTeamsResDto;
import com.buildlaunchservice.BuildLaunchReserve.service.OrganizationService;
import com.buildlaunchservice.BuildLaunchReserve.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/organization")
@RequiredArgsConstructor
@Tag(name = "조직/팀 관리", description = "센터 정보 및 센터 소속 팀 정보 관련 API")
public class OrganizationController {

	private final OrganizationService organizationService;

	@Operation(summary = "팀 목록 조회", description = "추가 정보 기입시, 소속 팀 목로 조회")
	@GetMapping("/teams")
	public ResponseEntity retrieveTeams(@Parameter(description = "center code (빌드센터 : build / 론치센터 : launch)", in=ParameterIn.QUERY) @RequestParam("center") String center) {

		if (!center.equals(Center.CenterName.BUILD.code()) && !center.equals(Center.CenterName.LAUNCH.code())) {
			throw new RestApiException(ErrorCode.INVALID_PARAMETER);
		}

		List<RetrieveTeamsResDto> retrieveTeamsResDtos = organizationService.retrieveTeamByCenter(center);
		return ResponseUtil.createSuccessResponse(retrieveTeamsResDtos);

	}
}
