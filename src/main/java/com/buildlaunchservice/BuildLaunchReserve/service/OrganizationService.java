package com.buildlaunchservice.BuildLaunchReserve.service;

import static com.buildlaunchservice.BuildLaunchReserve.constant.ErrorCode.*;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.buildlaunchservice.BuildLaunchReserve.entity.Center;
import com.buildlaunchservice.BuildLaunchReserve.entity.Team;
import com.buildlaunchservice.BuildLaunchReserve.exception.RestApiException;
import com.buildlaunchservice.BuildLaunchReserve.model.responseDto.RetrieveTeamsResDto;
import com.buildlaunchservice.BuildLaunchReserve.repository.CenterRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrganizationService {

	private final CenterRepository centerRepository;

	public List<RetrieveTeamsResDto> retrieveTeamByCenter(String center) {

		Center centerEntity = centerRepository.findCenterByName(Center.CenterName.valueOfCode(center))
												.orElseThrow(() -> new RestApiException(CENTER_NOT_FOUND));

		return centerEntity.getTeamList()
			.stream()
			.filter(el -> el.getStatus().equals(Team.Status.ACTIVE))
			.map(RetrieveTeamsResDto::new)
			.collect(Collectors.toList());

	}
}
