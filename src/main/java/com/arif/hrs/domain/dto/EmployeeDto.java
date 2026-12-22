package com.arif.hrs.domain.dto;

import java.sql.Timestamp;

import lombok.Data;

@Data
public class EmployeeDto {
  private Integer id;
  private String firstName;
  private String lastName;
  private String gender;
  private String identificationKey;
  private String identificationType;
  private String taxNumber;
  private String phoneNumber;
  private String email;
  private String employeeNumber;
  private Timestamp dateOfBirth;
}
