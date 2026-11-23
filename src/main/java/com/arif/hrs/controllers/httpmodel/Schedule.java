package com.arif.hrs.controllers.httpmodel;

import java.sql.Timestamp;

import com.arif.hrs.domain.dto.annotations.ValidationGroups;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class Schedule {
  @JsonProperty("id ")
  @NotNull(message = "id is required", groups = ValidationGroups.Update.class)
  private Integer id;

  @JsonProperty("code")
  @NotNull(message = "code is required", groups = { ValidationGroups.Create.class, ValidationGroups.Update.class })
  private String code;

  @JsonProperty("schedule_name")
  @NotNull(message = "schedule name is required", groups = { ValidationGroups.Create.class,
      ValidationGroups.Update.class })
  private String scheduleName;

  @JsonProperty("start_date")
  private Timestamp startDate;
  @JsonProperty("is_active")
  private Boolean isActive;
  @JsonProperty("is_flexible")
  private Boolean isFlexible;
}
