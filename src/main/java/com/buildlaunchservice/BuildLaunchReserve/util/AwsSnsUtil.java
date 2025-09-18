package com.buildlaunchservice.BuildLaunchReserve.util;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import org.json.simple.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.buildlaunchservice.BuildLaunchReserve.constant.ErrorCode;
import com.buildlaunchservice.BuildLaunchReserve.exception.RestApiException;
import lombok.RequiredArgsConstructor;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;
import software.amazon.awssdk.services.sns.model.PublishResponse;

@Component
@Slf4j
public class AwsSnsUtil {

	@Value("${aws.sns.topic.reserve-complete-arn}")
	private String reserveCompleteAlarmTopicArn;

	@Value("${aws.sns.topic.reserve-cancel-arn}")
	private String reserveCancelAlarmTopicArn;

	@Value("${aws.region}")
	private String region;

	@Value("${aws.access-key}")
	private String accessKey;

	@Value("${aws.secret-access-key}")
	private String secretAccessKey;

	private String reservationCompleteMsgCode = "RESERVE_COMPLETE";
	private String reservationCancelMsgCode = "RESERVE_CANCEL";

	private AwsCredentialsProvider awsCredentialsProvider() {
		AwsBasicCredentials awsBasicCredentials = AwsBasicCredentials.create(accessKey, secretAccessKey);
		return () -> awsBasicCredentials;
	}
	private SnsClient snsClient() {
		return SnsClient.builder()
			.credentialsProvider(awsCredentialsProvider())
			.region(Region.of(region))
			.build();
	}

	public void publishReserveCompleteMessage(String center, String email, String nickname, String slackUserId, String thingName, Long thingId,
		LocalDate reservationDate, LocalTime reservationStartTime, LocalTime reservationEndTime) {

		SnsClient snsClient = snsClient();
		JSONObject jsonObject = new JSONObject();

		DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
		DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");


		jsonObject.put("center", center);
		jsonObject.put("email", email);
		jsonObject.put("nickname", nickname);
		jsonObject.put("slackUserId", slackUserId);
		jsonObject.put("thingId", thingId);
		jsonObject.put("thingName", thingName);
		jsonObject.put("reservationDate", reservationDate.format(dateFormatter));
		jsonObject.put("reservationStartTime", reservationStartTime.format(timeFormatter));
		jsonObject.put("reservationEndTime", reservationEndTime.format(timeFormatter));

		PublishRequest publishRequest = PublishRequest.builder()
			.topicArn(reserveCompleteAlarmTopicArn)
			.subject(reservationCompleteMsgCode)
			.message(jsonObject.toJSONString())
			.build();

		try {
			PublishResponse publishResponse = snsClient.publish(publishRequest);
			if (publishResponse.sdkHttpResponse().statusCode() != 200) {
				throw new RuntimeException();
			}
		} catch (Exception e) {
			log.error("publishReserveCompleteMessage error");
			e.printStackTrace();
		} finally {
			snsClient.close();
		}
	}

	public void publishReserveCancelMessage(String center, String email, String nickname, String slackUserId, String thingName,
		LocalDate reservationDate, LocalTime reservationStartTime, LocalTime reservationEndTime, String reason) {

		SnsClient snsClient = snsClient();
		JSONObject jsonObject = new JSONObject();

		DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");
		DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

		jsonObject.put("center", center);
		jsonObject.put("email", email);
		jsonObject.put("nickname", nickname);
		jsonObject.put("slackUserId", slackUserId);
		jsonObject.put("thingName", thingName);
		jsonObject.put("reservationDate", reservationDate.format(dateFormatter));
		jsonObject.put("reservationStartTime", reservationStartTime.format(timeFormatter));
		jsonObject.put("reservationEndTime", reservationEndTime.format(timeFormatter));
		jsonObject.put("reason", reason);

		PublishRequest publishRequest = PublishRequest.builder()
			.topicArn(reserveCancelAlarmTopicArn)
			.subject(reservationCancelMsgCode)
			.message(jsonObject.toJSONString())
			.build();

		try {
			PublishResponse publishResponse = snsClient.publish(publishRequest);
			if (publishResponse.sdkHttpResponse().statusCode() != 200) {
				throw new RuntimeException();
			}
		} catch (Exception e) {
			log.error("publishReserveCancelMessage error");
			e.printStackTrace();
		} finally {
			snsClient.close();
		}

	}
}
