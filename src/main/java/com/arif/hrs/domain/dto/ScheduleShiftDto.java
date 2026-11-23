package com.arif.hrs.domain.dto;

import com.arif.hrs.domain.dto.annotations.SpecificationMapping;

import lombok.Data;

@Data
public class ScheduleShiftDto {
  private Integer id;
  @SpecificationMapping(joinTable = "schedule", targetColumn = "id")
  private Integer scheduleId;
  @SpecificationMapping(joinTable = "schedule", targetColumn = "scheduleName")
  private String scheduleName;
  @SpecificationMapping(joinTable = "schedule", targetColumn = "code")
  private String scheduleCode;
  @SpecificationMapping(joinTable = "shift", targetColumn = "id")
  private Integer shiftId;
  @SpecificationMapping(joinTable = "shift", targetColumn = "shiftName")
  private String shiftName;
  @SpecificationMapping(joinTable = "shift", targetColumn = "code")
  private String shiftCode;
  private Integer rotationIndex;
}
