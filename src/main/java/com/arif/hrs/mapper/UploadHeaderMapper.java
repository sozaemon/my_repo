package com.arif.hrs.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import com.arif.hrs.controllers.httpmodel.UploadHeader;
import com.arif.hrs.domain.dto.UploadHeaderDto;
import com.arif.hrs.model.UploadHeaderModel;

@Mapper(componentModel = "spring")
public interface UploadHeaderMapper {

  UploadHeaderDto modelToDto(UploadHeaderModel model);

  @Mapping(target = "uuid", ignore = true)
  @Mapping(target = "created", ignore = true)
  @Mapping(target = "updated", ignore = true)
  @Mapping(target = "createdBy", ignore = true)
  @Mapping(target = "updatedBy", ignore = true)
  UploadHeaderModel dtoToModel(UploadHeaderDto dto);

  UploadHeader dtoToHttp(UploadHeaderDto dto);
}
