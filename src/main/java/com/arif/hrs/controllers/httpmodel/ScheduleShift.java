package com.arif.hrs.controllers.httpmodel;

import com.arif.hrs.domain.dto.annotations.ValidationGroups;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ScheduleShift {
  @JsonProperty("id")
  @NotNull(message = "id is required", groups = ValidationGroups.Update.class)
  private Integer id;

  @JsonProperty("schedule_id")
  @NotNull(message = "schedule id is required", groups = { ValidationGroups.Create.class,
      ValidationGroups.Update.class })
  private Integer scheduleId;

  @JsonProperty("schedule_name")
  private String scheduleName;
  @JsonProperty("schedule_code")
  private String scheduleCode;

  @JsonProperty("shift_id")
  private Integer shiftId;
  @JsonProperty("shift_name")
  private String shiftName;
  @JsonProperty("shift_code")
  private String shiftCode;
  @JsonProperty("rotation_index")
  private Integer rotationIndex;
}
