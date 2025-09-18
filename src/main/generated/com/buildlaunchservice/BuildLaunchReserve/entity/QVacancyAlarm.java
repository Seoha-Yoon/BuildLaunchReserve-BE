package com.buildlaunchservice.BuildLaunchReserve.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QVacancyAlarm is a Querydsl query type for VacancyAlarm
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QVacancyAlarm extends EntityPathBase<VacancyAlarm> {

    private static final long serialVersionUID = -345853093L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QVacancyAlarm vacancyAlarm = new QVacancyAlarm("vacancyAlarm");

    public final QBaseAuditingEntity _super = new QBaseAuditingEntity(this);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    public final EnumPath<java.time.DayOfWeek> dayOfWeek = createEnum("dayOfWeek", java.time.DayOfWeek.class);

    public final NumberPath<Long> groupId = createNumber("groupId", Long.class);

    public final NumberPath<Long> id = createNumber("id", Long.class);

    public final QMember member;

    public final EnumPath<com.buildlaunchservice.BuildLaunchReserve.enums.Status> status = createEnum("status", com.buildlaunchservice.BuildLaunchReserve.enums.Status.class);

    public final QThing thing;

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    public final TimePath<java.time.LocalTime> vacancyEndTime = createTime("vacancyEndTime", java.time.LocalTime.class);

    public final TimePath<java.time.LocalTime> vacancyStartTime = createTime("vacancyStartTime", java.time.LocalTime.class);

    public QVacancyAlarm(String variable) {
        this(VacancyAlarm.class, forVariable(variable), INITS);
    }

    public QVacancyAlarm(Path<? extends VacancyAlarm> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QVacancyAlarm(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QVacancyAlarm(PathMetadata metadata, PathInits inits) {
        this(VacancyAlarm.class, metadata, inits);
    }

    public QVacancyAlarm(Class<? extends VacancyAlarm> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.member = inits.isInitialized("member") ? new QMember(forProperty("member"), inits.get("member")) : null;
        this.thing = inits.isInitialized("thing") ? new QThing(forProperty("thing"), inits.get("thing")) : null;
    }

}

