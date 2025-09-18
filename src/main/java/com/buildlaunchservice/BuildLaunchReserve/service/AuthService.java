package com.buildlaunchservice.BuildLaunchReserve.service;

import static com.buildlaunchservice.BuildLaunchReserve.constant.ErrorCode.*;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Collections;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import com.buildlaunchservice.BuildLaunchReserve.constant.ErrorCode;
import com.buildlaunchservice.BuildLaunchReserve.entity.Center;
import com.buildlaunchservice.BuildLaunchReserve.entity.Member;
import com.buildlaunchservice.BuildLaunchReserve.exception.RestApiException;
import com.buildlaunchservice.BuildLaunchReserve.model.responseDto.LoginResDto;
import com.buildlaunchservice.BuildLaunchReserve.model.RedisRefreshTokenDataDto;
import com.buildlaunchservice.BuildLaunchReserve.model.responseDto.ReissueJwtTokenResDto;
import com.buildlaunchservice.BuildLaunchReserve.model.SlackTokenDto;
import com.buildlaunchservice.BuildLaunchReserve.model.SlackUserInfoDto;
import com.buildlaunchservice.BuildLaunchReserve.repository.CenterRepository;
import com.buildlaunchservice.BuildLaunchReserve.repository.MemberRepository;
import com.buildlaunchservice.BuildLaunchReserve.repository.RedisRepository;
import com.buildlaunchservice.BuildLaunchReserve.util.JwtUtil;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import com.buildlaunchservice.BuildLaunchReserve.entity.Team;
import com.buildlaunchservice.BuildLaunchReserve.repository.TeamRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

	private final JwtUtil jwtUtil;
	private final MemberRepository memberRepository;
	private final RedisRepository redisRepository;
	private final CenterRepository centerRepository;
	private final TeamRepository teamRepository;

	private final SlackApiService slackApiService;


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



	public URI redirectUrl(String center) throws URISyntaxException {
		if(center.equals("build")){
			URI buildLoginUrl = new URI(buildRedirectUrl);
			return buildLoginUrl;
		}else if(center.equals("launch")){
			URI launchLoginUrl = new URI(launchRedirectUrl);
			return launchLoginUrl;
		}else{
			throw new RestApiException(ErrorCode.CENTER_NOT_FOUND);
		}
	}

	@Transactional
	public LoginResDto login(String code, HttpServletResponse response){

		// request 시에 param으로 ?code=6372596670691.6455455928231.0a7f7c1e56466c6a9118a88dad72bc571 와 같이 넘어오는 경우, 센터 구분
		String center = code.split("\\.")[0].equals(buildClientId.split("\\.")[0]) ? "build" : "launch";

		SlackTokenDto slackAccessTokenResponse = slackApiService.getSlackSccessToken(code, center);
		System.out.println(slackAccessTokenResponse.toString());
		String serverRefreshToken;
		String serverAccessToken;
		String clientDeviceId = UUID.randomUUID().toString();
		Boolean isFirst;

		if(slackAccessTokenResponse.getOk().equals("false")) {
			throw new RestApiException(ErrorCode.SLACK_CONNECTION_ERROR);
		}
		SlackUserInfoDto userInfo = slackApiService.getSlackConnectUserInfo(slackAccessTokenResponse.getAccessToken());
		if( userInfo.getEmail() == null ) {
			throw new RestApiException(ErrorCode.SLACK_CONNECTION_ERROR);
		}
		Optional<Member> member = memberRepository.findByEmail(userInfo.getEmail());
		if( !member.isEmpty() ) {
			serverAccessToken =  jwtUtil.createAccessToken(member.get().getId(), false);
			serverRefreshToken = createInitialRefreshToken(member.get().getId(),clientDeviceId);

			// slackUserId가 변경된 경우, 업데이트
			if(!member.get().getSlackUserId().equals(userInfo.getUserId())){
				member.get().updateSlackUserId(userInfo.getUserId());
			}

			isFirst = member.get().getTeam() == null ? Boolean.TRUE : Boolean.FALSE;
		}else {
			// 새 멤버 정보 저장
			Long memberId = createMember(userInfo);
			serverAccessToken = jwtUtil.createAccessToken(memberId, false);
			serverRefreshToken = createInitialRefreshToken(memberId,clientDeviceId);
			isFirst = Boolean.TRUE;
		}

		ResponseCookie cookie = ResponseCookie
			.from("rtk", serverRefreshToken)
			.httpOnly(true)
			.secure(true)
			.sameSite("None")
			.path("/auth/")
			.build();

		response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

		return LoginResDto.builder()
			   	 	 	  .isFirst(isFirst)
			              .accessToken(serverAccessToken)
			  			  .clientDeviceId(clientDeviceId)
						  .build();
	}

	private SlackTokenDto getSlackAccessToken(final String code, String center){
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

	private SlackUserInfoDto getSlackConnectUserInfo(final String token){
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

	private Long createMember(SlackUserInfoDto slackUserInfo) {
		Center center = centerRepository.findCenterByName(Center.CenterName.valueOfWorkspace(
				slackUserInfo.getTeamName())).orElseThrow(() -> new RestApiException(CENTER_NOT_FOUND));
		Member member = memberRepository.save(Member.builder()
													.email(slackUserInfo.getEmail())
													.slackUserId(slackUserInfo.getUserId())
													.nickname(slackUserInfo.getName())
													.center(center)
													.profileImageUrl(slackUserInfo.getPicture())
													.build());
		return member.getId();
	}

	public boolean logout(String refreshToken, Long memberId, String clientDeviceId) {
		RedisRefreshTokenDataDto redisRefreshTokenDataDto = redisRepository.findMemberIdByToken(refreshToken)
			.orElseThrow(() -> new RestApiException(INVALID_TOKEN_ERROR));

		if (redisRefreshTokenDataDto.getMemberId() != memberId) {
			throw new RestApiException(INVALID_TOKEN_ERROR);
		}

		if (!redisRefreshTokenDataDto.getClientDeviceId().equals(clientDeviceId)) {
			throw new RestApiException(INVALID_TOKEN_ERROR);
		}

		boolean successOrNot = redisRepository.deleteRefreshToken(refreshToken);

		if (successOrNot == false) {
			throw new RestApiException(ALREADY_LOG_OUT);
		}

		return true;
	}

	public ReissueJwtTokenResDto reissueAccessToken(HttpServletResponse response, String refreshToken, String clientDeviceId) throws
		Exception {

		// admin 계정 없는 상태로 현재는 false로 admin용 토큰 비활성화
		boolean isAdmin = false;

		System.out.println("RefreshToken : " + refreshToken);
		// RTK를 기준으로 Redis에서 RTK data 조회
		RedisRefreshTokenDataDto redisRefreshTokenDataDto = redisRepository.findMemberIdByToken(refreshToken)
			.orElseThrow(() -> new RestApiException(INVALID_TOKEN_ERROR));


		// 초기 로그인 했을 때 발급받은 clientDeviceId와 동일한지 비교
		if (!redisRefreshTokenDataDto.getClientDeviceId().equals(clientDeviceId)) {
			throw new RestApiException(INVALID_TOKEN_ERROR);
		}

		// ATK 재발급
		String newAccessToken = jwtUtil.createAccessToken(redisRefreshTokenDataDto.getMemberId(), isAdmin);
		// RTK 재발급
		Long ttl = redisRepository.getExpireSec(refreshToken);

		if(ttl <= 0){
			throw new RestApiException(JWT_TOKEN_EXPIRED);
		}

		String newRefreshToken = this.createReissuedRefreshToken(redisRefreshTokenDataDto.getMemberId(), clientDeviceId,
			newAccessToken, ttl);

		// 기존의 RTK 삭제
		redisRepository.deleteRefreshToken(refreshToken);

		ResponseCookie cookie = ResponseCookie
			.from("rtk", newRefreshToken)
			.httpOnly(true)
			.secure(true)
			.sameSite("None")
			.path("/auth/")
			.build();

		response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());

		return ReissueJwtTokenResDto.builder().accessToken(newAccessToken).build();
	}

	// 초기 refresh token 발급

	public String createInitialRefreshToken(Long memberId, String clientDeviceId) {
		JwtUtil.RefreshToken refreshToken = jwtUtil.createInitialRefreshToken(memberId, clientDeviceId);

		redisRepository.save(refreshToken);

		return refreshToken.getRefreshToken();
	}

	// refresh token 재발급
	public String createReissuedRefreshToken(Long memberId, String clientDeviceId, String accessToken, Long ttl) {

		JwtUtil.RefreshToken refreshToken = jwtUtil.createReissuedRefreshToken(memberId, clientDeviceId, ttl);

		redisRepository.save(refreshToken);

		return refreshToken.getRefreshToken();
	}

	@Transactional
	public void updateMemberTeamAtSignIn(Long memberId, String name) {

		Member member = memberRepository.findById(memberId).orElseThrow(() -> new RestApiException(RESOURCE_NOT_FOUND));

		Team team = teamRepository.findTeamByCenterAndName(member.getCenter(), name).orElseThrow(() -> new RestApiException(INVALID_PARAMETER));

		member.updateTeam(team);
		memberRepository.save(member);
	}
}
