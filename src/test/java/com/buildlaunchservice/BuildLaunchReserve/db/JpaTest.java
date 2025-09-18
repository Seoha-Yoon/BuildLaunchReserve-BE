package com.buildlaunchservice.BuildLaunchReserve.db;

import com.buildlaunchservice.BuildLaunchReserve.entity.*;
import com.buildlaunchservice.BuildLaunchReserve.repository.*;
import net.bytebuddy.asm.Advice;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@SpringBootTest
public class JpaTest {
    @Autowired
    private CenterRepository centerRepository;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private ThingRepository thingRepository;

    @Autowired
    private ReservationRepository reservationRepository;

    private Center center;
    private Team devTeam;
    private Member member;
    private Thing thing;
    private Reservation reservation;

    @Test
    public void memberTest() {
        this.center = Center.builder()
                                    .name(Center.CenterName.BUILD)
                                    .status(Center.Status.ACTIVE).build();

        centerRepository.save(center);

        this.devTeam = Team.builder()
                        .name("개발팀")
                        .status(Team.Status.ACTIVE)
                        .center(center).build();

        teamRepository.save(devTeam);

        this.member = Member.builder()
                                .email("test@lgcns.com")
                                .team(devTeam)
                                .center(center)
                                .nickname("Ray")
                                .status(Member.Status.ACTIVE).build();

        memberRepository.save(member);

        Assertions.assertThat(member.getNickname()).isEqualTo("Ray");

        memberRepository.delete(member);
        teamRepository.delete(devTeam);
        centerRepository.delete(center);
    }

    @Test
    public void thingReservationTest() {
        this.thing = Thing.builder()
                .name("릴랙스존")
                .description("안마의자 좋아요")
                .status(Thing.Status.ACTIVE)
                .build();

        thingRepository.save(thing);

        LocalDate nowDate = LocalDate.now();
        LocalTime nowTime = LocalTime.now();

        this.reservation = Reservation.builder()
                .thing(thing)
                .reservationDate(nowDate)
                .reservationStartTime(nowTime)
                .reservationEndTime(nowTime.plusHours(2L))
                .status(Reservation.Status.WAIT)
                .notiStatus(Reservation.NotiStatus.COMPLETE)
                .waitPriority(Reservation.WaitPriority.FIRST)
                .build();

        reservationRepository.save(reservation);

        Assertions.assertThat(thing.getName()).isEqualTo("릴랙스존");
        Assertions.assertThat(thing.getCreatedAt()).hasMonth(nowDate.getMonth());

        Assertions.assertThat(reservation.getReservationDate()).isEqualTo(nowDate);
        Assertions.assertThat(reservation.getCreatedAt()).hasMonth(nowDate.getMonth());

        reservationRepository.delete(reservation);
        thingRepository.delete(thing);
    }

}
