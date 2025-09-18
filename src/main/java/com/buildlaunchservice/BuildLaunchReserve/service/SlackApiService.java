package com.buildlaunchservice.BuildLaunchReserve.service;

import static com.buildlaunchservice.BuildLaunchReserve.constant.ErrorCode.*;

import java.util.Collections;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import com.buildlaunchservice.BuildLaunchReserve.exception.RestApiException;
import com.buildlaunchservice.BuildLaunchReserve.model.SlackTokenDto;
import com.buildlaunchservice.BuildLaunchReserve.model.SlackUserInfoDto;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SlackApiService {

	@Value("${auth.slack.build.clientId}")
	private String buildClientId;
	@Value("${auth.slack.build.secretId}")
	private String buildSecretId;
	@Value("${auth.slack.launch.clientId}")
	private String launchClientId;
	@Value("${auth.slack.launch.secretId}")
	private String launchSecretId;
	@Value("${auth.slack.build.loginUrl}")
	private String buildRedirectUrl;
	@Value("${auth.slack.launch.loginUrl}")
	private String launchRedirectUrl;
	@Value("${auth.slack.redirectUrl}")
	private String redirectUrl;
	@Value("${auth.slack.userInfoUrl}")
	private String userInfoUrl;
	@Value("${auth.slack.accessUrl}")
	private String accessUrl;

	public SlackTokenDto getSlackSccessToken(final String code, String center) {
		try {
			RestTemplate restTemplate = new RestTemplate();

			MultiValueMap<String, String> parameters = new LinkedMultiValueMap<>();
			parameters.add("client_id", center.equals("build") ? buildClientId : launchClientId);
			parameters.add("client_secret", center.equals("build") ? buildSecretId : launchSecretId);
			parameters.add("redirect_uri", redirectUrl);
			parameters.add("code", code);

			HttpHeaders headers = new HttpHeaders();
			headers.add("Content-type", "application/x-www-form-urlencoded;charset=utf-8");

			headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
			headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

			HttpEntity<MultiValueMap<String, String>> httpEntity = new HttpEntity<>(parameters, headers);
			return restTemplate.postForObject(accessUrl, httpEntity, SlackTokenDto.class);
		}catch(Exception e){
			throw new RestApiException(SLACK_CONNECTION_ERROR);
		}
	}

	public SlackUserInfoDto getSlackConnectUserInfo(final String token) {
		try {
			RestTemplate restTemplate = new RestTemplate();

			HttpHeaders headers = new HttpHeaders();
			headers.setBearerAuth(token);
			headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
			headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));

			HttpEntity<MultiValueMap<String, String>> httpEntity = new HttpEntity<>(headers);

			return restTemplate.postForObject(userInfoUrl, httpEntity, SlackUserInfoDto.class);
		}catch(Exception e) {
			throw new RestApiException(SLACK_CONNECTION_ERROR);
		}
	}

}
