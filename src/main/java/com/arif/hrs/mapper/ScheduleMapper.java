package com.arif.hrs.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.arif.hrs.controllers.httpmodel.Schedule;
import com.arif.hrs.domain.dto.ScheduleDto;
import com.arif.hrs.model.ScheduleModel;

@Mapper(componentModel = "spring")
public interface ScheduleMapper {

  @Mapping(target = "uuid", ignore = true)
  @Mapping(target = "created", ignore = true)
  @Mapping(target = "updated", ignore = true)
  @Mapping(target = "createdBy", ignore = true)
  @Mapping(target = "updatedBy", ignore = true)
  public ScheduleModel dtoToModel(ScheduleDto dto);

  public ScheduleDto modelToDto(ScheduleModel model);

  public ScheduleDto httpToDto(Schedule http);

  public Schedule dtoToHttp(ScheduleDto model);

}
