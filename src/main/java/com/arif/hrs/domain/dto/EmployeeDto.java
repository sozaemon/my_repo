package com.arif.hrs.domain.dto;

import java.sql.Timestamp;

import com.arif.hrs.model.enums.EmployeeGenderEnum;

import lombok.Data;

@Data
public class EmployeeDto {
  private Integer id;
  private String firstName;
  private String lastName;
  private EmployeeGenderEnum gender;
  private String identificationKey;
  private String identificationType;
  private String taxNumber;
  private String phoneNumber;
  private String email;
  private String employeeNumber;
  private Timestamp dateOfBirth;
}
