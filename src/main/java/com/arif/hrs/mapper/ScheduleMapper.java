package com.arif.hrs.mapper;

import org.mapstruct.Mapper;

import com.arif.hrs.controllers.httpmodel.Schedule;
import com.arif.hrs.domain.dto.ScheduleDto;
import com.arif.hrs.model.ScheduleModel;

@Mapper(componentModel = "spring")
public interface ScheduleMapper {

  public ScheduleModel dtoToModel(ScheduleDto dto);

  public ScheduleDto modelToDto(ScheduleModel model);

  public ScheduleDto httpToDto(Schedule http);

  public Schedule dtoToHttp(ScheduleDto model);

}
