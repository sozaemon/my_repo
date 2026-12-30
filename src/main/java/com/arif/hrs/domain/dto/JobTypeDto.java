package com.arif.hrs.domain.dto;

import lombok.Data;

@Data
public class JobTypeDto {
  private Integer id;
  private String jobCode;
  private String jobName;
  private Integer jobLevel;
  private String jobDescription;
}
