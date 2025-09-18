package com.buildlaunchservice.BuildLaunchReserve.entity;

import static com.querydsl.core.types.PathMetadataFactory.*;

import com.querydsl.core.types.dsl.*;

import com.querydsl.core.types.PathMetadata;
import javax.annotation.processing.Generated;
import com.querydsl.core.types.Path;
import com.querydsl.core.types.dsl.PathInits;


/**
 * QThing is a Querydsl query type for Thing
 */
@Generated("com.querydsl.codegen.DefaultEntitySerializer")
public class QThing extends EntityPathBase<Thing> {

    private static final long serialVersionUID = 1998313417L;

    private static final PathInits INITS = PathInits.DIRECT2;

    public static final QThing thing = new QThing("thing");

    public final QBaseAuditingEntity _super = new QBaseAuditingEntity(this);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> createdAt = _super.createdAt;

    public final StringPath description = createString("description");

    public final NumberPath<Long> id = createNumber("id", Long.class);

    public final StringPath imageUrl = createString("imageUrl");

    public final StringPath name = createString("name");

    public final QPolicy policy;

    public final ListPath<Reservation, QReservation> reservationList = this.<Reservation, QReservation>createList("reservationList", Reservation.class, QReservation.class, PathInits.DIRECT2);

    public final EnumPath<Thing.Status> status = createEnum("status", Thing.Status.class);

    //inherited
    public final DateTimePath<java.time.LocalDateTime> updatedAt = _super.updatedAt;

    public final ListPath<VacancyAlarm, QVacancyAlarm> vacancyAlarmList = this.<VacancyAlarm, QVacancyAlarm>createList("vacancyAlarmList", VacancyAlarm.class, QVacancyAlarm.class, PathInits.DIRECT2);

    public QThing(String variable) {
        this(Thing.class, forVariable(variable), INITS);
    }

    public QThing(Path<? extends Thing> path) {
        this(path.getType(), path.getMetadata(), PathInits.getFor(path.getMetadata(), INITS));
    }

    public QThing(PathMetadata metadata) {
        this(metadata, PathInits.getFor(metadata, INITS));
    }

    public QThing(PathMetadata metadata, PathInits inits) {
        this(Thing.class, metadata, inits);
    }

    public QThing(Class<? extends Thing> type, PathMetadata metadata, PathInits inits) {
        super(type, metadata, inits);
        this.policy = inits.isInitialized("policy") ? new QPolicy(forProperty("policy")) : null;
    }

}

