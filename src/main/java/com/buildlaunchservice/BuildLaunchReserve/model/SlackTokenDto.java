package com.buildlaunchservice.BuildLaunchReserve.model;

import static com.fasterxml.jackson.databind.PropertyNamingStrategy.*;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Data
public class SlackTokenDto {
	private String ok;

	private String error;

	@JsonProperty("access_token")
	private String accessToken;

	private String scope;

	@JsonProperty("team_id")
	private String teamId;

	@JsonProperty("user_id")
	private String userId;
	public SlackTokenDto(){

	}

	public String getOk() {
		return ok;
	}

	public String getAccessToken(){
		return accessToken;
	}

}
