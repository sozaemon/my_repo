package com.arif.hrs.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.arif.hrs.controllers.httpmodel.ScheduleShift;
import com.arif.hrs.domain.dto.ScheduleShiftDto;
import com.arif.hrs.model.ScheduleShiftModel;

@Mapper(componentModel = "spring")
public interface ScheduleShiftMapper {

  @Mapping(source = "scheduleId", target = "schedule.id")
  @Mapping(source = "shiftId", target = "shift.id")
  @Mapping(target = "uuid", ignore = true)
  @Mapping(target = "created", ignore = true)
  @Mapping(target = "updated", ignore = true)
  @Mapping(target = "createdBy", ignore = true)
  @Mapping(target = "updatedBy", ignore = true)
  public ScheduleShiftModel dtoToModel(ScheduleShiftDto dto);

  @Mapping(source = "schedule.id", target = "scheduleId")
  @Mapping(source = "schedule.scheduleName", target = "scheduleName")
  @Mapping(source = "schedule.code", target = "scheduleCode")
  @Mapping(source = "shift.id", target = "shiftId")
  @Mapping(source = "shift.shiftName", target = "shiftName")
  @Mapping(source = "shift.code", target = "shiftCode")
  public ScheduleShiftDto modelToDto(ScheduleShiftModel model);

  public ScheduleShiftDto httpToDto(ScheduleShift http);

  public ScheduleShift dtoToHttp(ScheduleShiftDto model);
}
