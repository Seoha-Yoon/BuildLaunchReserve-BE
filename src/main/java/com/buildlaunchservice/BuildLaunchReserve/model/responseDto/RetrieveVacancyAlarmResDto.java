package com.buildlaunchservice.BuildLaunchReserve.model.responseDto;

import com.buildlaunchservice.BuildLaunchReserve.entity.VacancyAlarm;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RetrieveVacancyAlarmResDto {

    private Long vacancyAlarmGroupId;
    private Long thingId;
    private List<DayOfWeek> days;
    private LocalTime startTime;
    private LocalTime endTime;

    public static List<RetrieveVacancyAlarmResDto> ofGroupingAlarms(Map<Long, List<VacancyAlarm>> groupedByGroupId) {
        return groupedByGroupId.entrySet().stream()
            .map(entry -> {
                Long groupId = entry.getKey();
                List<VacancyAlarm> alarms = entry.getValue();
                List<DayOfWeek> days = alarms.stream()
                    .map(VacancyAlarm::getDayOfWeek)
                    .collect(Collectors.toList());
                return new RetrieveVacancyAlarmResDto(
                    groupId,
                    alarms.get(0).getThing().getId(),
                    days,
                    alarms.get(0).getVacancyStartTime(),
                    alarms.get(0).getVacancyEndTime());
            })
            .collect(Collectors.toList());
    }
}

