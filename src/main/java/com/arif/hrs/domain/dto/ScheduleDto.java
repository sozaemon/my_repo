package com.arif.hrs.domain.dto;

import java.sql.Timestamp;

import lombok.Data;

@Data
public class ScheduleDto {

  private Integer id;
  private String code;
  private String scheduleName;
  private Timestamp startDate;
  private Boolean isActive;
  private Boolean isFlexible;
}
