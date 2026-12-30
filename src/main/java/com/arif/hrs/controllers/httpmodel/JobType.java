package com.arif.hrs.controllers.httpmodel;

import com.arif.hrs.domain.dto.annotations.ValidationGroups;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class JobType {

  @JsonProperty("id")
  @NotNull(message = "id is required", groups = ValidationGroups.Update.class)
  private Integer id;

  @JsonProperty("job_code")
  @NotBlank(message = "job code is required", groups = {
      ValidationGroups.Create.class, ValidationGroups.Update.class
  })
  @Size(max = 5, message = "job code must be at most 5 characters", groups = {
      ValidationGroups.Create.class, ValidationGroups.Update.class
  })
  private String jobCode;

  @JsonProperty("job_name")
  @NotBlank(message = "job name is required", groups = {
      ValidationGroups.Create.class, ValidationGroups.Update.class
  })
  @Size(max = 100, message = "job name must be at most 100 characters", groups = {
      ValidationGroups.Create.class, ValidationGroups.Update.class
  })
  private String jobName;

  @JsonProperty("job_level")
  private Integer jobLevel;

  @JsonProperty("job_description")
  private String jobDescription;
}
