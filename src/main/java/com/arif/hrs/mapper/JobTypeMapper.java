package com.arif.hrs.mapper;

import org.mapstruct.Mapper;

import com.arif.hrs.controllers.httpmodel.JobType;
import com.arif.hrs.domain.dto.JobTypeDto;
import com.arif.hrs.model.JobTypeModel;

@Mapper(componentModel = "spring")
public interface JobTypeMapper {

  JobTypeDto modelToDto(JobTypeModel model);

  JobTypeModel dtoToModel(JobTypeDto dto);

  JobType dtoToHttp(JobTypeDto dto);

  JobTypeDto httpToDto(JobType http);
}
