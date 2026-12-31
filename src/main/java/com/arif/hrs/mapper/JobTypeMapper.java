package com.arif.hrs.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.arif.hrs.controllers.httpmodel.JobType;
import com.arif.hrs.domain.dto.JobTypeDto;
import com.arif.hrs.model.JobTypeModel;

@Mapper(componentModel = "spring")
public interface JobTypeMapper {

  JobTypeDto modelToDto(JobTypeModel model);

  @Mapping(target = "uuid", ignore = true)
  @Mapping(target = "created", ignore = true)
  @Mapping(target = "updated", ignore = true)
  @Mapping(target = "createdBy", ignore = true)
  @Mapping(target = "updatedBy", ignore = true)
  JobTypeModel dtoToModel(JobTypeDto dto);

  JobType dtoToHttp(JobTypeDto dto);

  JobTypeDto httpToDto(JobType http);
}
