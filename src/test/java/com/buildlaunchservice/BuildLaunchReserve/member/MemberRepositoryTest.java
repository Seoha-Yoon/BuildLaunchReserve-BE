package com.buildlaunchservice.BuildLaunchReserve.member;

import java.util.Optional;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import com.buildlaunchservice.BuildLaunchReserve.entity.Center;
import com.buildlaunchservice.BuildLaunchReserve.entity.Member;
import com.buildlaunchservice.BuildLaunchReserve.repository.CenterRepository;
import com.buildlaunchservice.BuildLaunchReserve.repository.MemberRepository;
import com.buildlaunchservice.BuildLaunchReserve.templates.RepositoryTest;

public class MemberRepositoryTest extends RepositoryTest {

	@Autowired
	private MemberRepository memberRepository;

	@Autowired
	private CenterRepository centerRepository;

	private Center buildCenter;
	private Center launchCenter;
	private Member buildMember;
	private Member launchMember;

	@BeforeEach
	public void init() {

		this.buildCenter = centerRepository.save(Center.builder()
			.name(Center.CenterName.BUILD)
			.status(Center.Status.ACTIVE)
			.build());

		this.launchCenter = centerRepository.save(Center.builder()
			.name(Center.CenterName.LAUNCH)
			.status(Center.Status.ACTIVE)
			.build());

		this.buildMember = memberRepository.save(Member.builder()
			.email("kiyoonBuild@lgcns.com")
			.nickname("Build(김기윤)")
			.center(this.buildCenter)
			.build());

		this.launchMember = memberRepository.save(Member.builder()
			.email("kiyoonLaunch@lgcns.com")
			.nickname("Launch(김기윤)")
			.center(this.launchCenter)
			.build());
	}

	@DisplayName("[SUCCESS] findByEmail - 빌드센터원을 이메일을 기준으로 조회한다.")
	@Test
	void findByEmail_빌드센터원_success() {

		// when
		Member buildMember = memberRepository.findByEmail("kiyoonBuild@lgcns.com").orElseThrow(() -> new RuntimeException("빌드센터워 존재하지 않음"));

		// then
		Assertions.assertThat(buildMember.getEmail()).isEqualTo("kiyoonBuild@lgcns.com");
		Assertions.assertThat(buildMember.getNickname()).isEqualTo("Build(김기윤)");

	}

	@DisplayName("[SUCCESS] findByEmail - 빌드센터원을 이메일을 기준으로 조회한다.")
	@Test
	void findByEmail_론치센터원_success() {

		// when
		Member buildMember = memberRepository.findByEmail("kiyoonLaunch@lgcns.com").orElseThrow(() -> new RuntimeException("론치센터원 존재하지 않음"));

		// then
		Assertions.assertThat(buildMember.getEmail()).isEqualTo("kiyoonLaunch@lgcns.com");
		Assertions.assertThat(buildMember.getNickname()).isEqualTo("Launch(김기윤)");

	}

	@DisplayName("[SUCCESS] findByIdWithCenter - 빌드센터원을 ID 기준으로 Center를 Fetch Join하여 조회한다.")
	@Test
	void findByIdWithCenter_빌드센터원_success() {

		// when
		Member buildMember = memberRepository.findByIdWithCenter(this.buildMember.getId()).orElseThrow(() -> new RuntimeException("론치센터원 존재하지 않음"));

		// then
		Assertions.assertThat(buildMember.getEmail()).isEqualTo("kiyoonBuild@lgcns.com");
		Assertions.assertThat(buildMember.getNickname()).isEqualTo("Build(김기윤)");
		Assertions.assertThat(buildMember.getCenter().getName()).isEqualTo(Center.CenterName.BUILD);

	}

}
