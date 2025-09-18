package com.buildlaunchservice.BuildLaunchReserve.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QPolicy is a Querydsl query type for Policy
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QPolicy extends EntityPathBase<Policy> {

    private static final long serialVersionUID = 1710206391L;

    public static final QPolicy policy = new QPolicy("policy");

    public final QBaseAuditingEntity _super = new QBaseAuditingEntity(this);

    public final NumberPath<Integer> availCountPerDay = createNumber("availCountPerDay", Integer.class);

    public final EnumPath<Policy.AvailDayCode> availDayCode = createEnum("availDayCode", Policy.AvailDayCode.class);

    public final TimePath<java.time.LocalTime> availEndTime = createTime("availEndTime", java.time.LocalTime.class);

    public final NumberPath<Integer> availReserveDayBefore = createNumber("availReserveDayBefore", Integer.class);

    public final TimePath<java.time.LocalTime> availStartTime = createTime("availStartTime", java.time.LocalTime.class);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    public final NumberPath<Long> id = createNumber("id", Long.class);

    public final NumberPath<Integer> intervalMin = createNumber("intervalMin", Integer.class);

    public final EnumPath<Policy.Status> status = createEnum("status", Policy.Status.class);

    public final ListPath<Thing, QThing> thingList = this.<Thing, QThing>createList("thingList", Thing.class, QThing.class, PathInits.DIRECT2);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    public QPolicy(String variable) {
        super(Policy.class, forVariable(variable));
    }

    public QPolicy(Path<? extends Policy> path) {
        super(path.getType(), path.getMetadata());
    }

    public QPolicy(PathMetadata metadata) {
        super(Policy.class, metadata);
    }

}

