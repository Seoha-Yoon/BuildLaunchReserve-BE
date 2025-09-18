package com.buildlaunchservice.BuildLaunchReserve.repository;

import org.springframework.stereotype.Repository;

import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class QVacancyAlarmRepositoryImpl implements QVacancyAlarmRepository{

	private final JPAQueryFactory jpaQueryFactory;

}
