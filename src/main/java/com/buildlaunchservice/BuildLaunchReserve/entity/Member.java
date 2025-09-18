package com.buildlaunchservice.BuildLaunchReserve.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "member")
@Builder
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class Member extends BaseAuditingEntity {

    @Id
    @Column(name = "member_id")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "nickname")
    private String nickname;

    @Column(name = "email")
    private String email;

    @Column(name = "slack_user_id")
    private String slackUserId;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private Status status;

    @Column(name = "profile_image_url")
    private String profileImageUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "center_id")
    private Center center;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "team_id")
    private Team team;

    @Builder.Default
    @OneToMany(mappedBy = "member")
    private List<Reservation> reservationList = new ArrayList<>();

    @Builder.Default
    @OneToMany(mappedBy = "member")
    private List<VacancyAlarm> vacancyAlarmList = new ArrayList<>();

    public enum Status {
        INACTIVE, ACTIVE
    }

    public void updateTeam(Team team){
        this.team = team;
    }

    public void updateInfo(String nickname, Team team) {
        this.nickname = nickname;
        this.team = team;
    }

    public void updateSlackUserId(String slackUserId) {
        this.slackUserId = slackUserId;
    }
}
