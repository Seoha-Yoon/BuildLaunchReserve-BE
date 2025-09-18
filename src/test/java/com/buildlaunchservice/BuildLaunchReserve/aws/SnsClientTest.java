package com.buildlaunchservice.BuildLaunchReserve.aws;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import software.amazon.awssdk.services.sns.SnsClient;
import software.amazon.awssdk.services.sns.model.PublishRequest;
import software.amazon.awssdk.services.sns.model.PublishResponse;

@SpringBootTest
public class SnsClientTest {

	@Autowired
	private SnsClient snsClient;

	@Value("${aws.sns.topic.reserve-complete-arn}")
	private String reserveCompleteAlarmTopicArn;

	// @DisplayName("sns topic(예약완료)에 message를 publish 한다")
	// @Test
	// public void publishMessage() {
	// 	PublishRequest publishRequest = PublishRequest.builder()
	// 		.topicArn(reserveCompleteAlarmTopicArn)
	// 		.subject("test")
	// 		.message("hello this is test message")
	// 		.build();
	//
	// 	PublishResponse publishResponse = snsClient.publish(publishRequest);
	// 	snsClient.close();
	//
	// 	Assertions.assertThat(publishResponse.sdkHttpResponse().statusCode()).isEqualTo(200);
	// 	Assertions.assertThat(publishResponse.messageId()).isNotEmpty();
	// }
}
