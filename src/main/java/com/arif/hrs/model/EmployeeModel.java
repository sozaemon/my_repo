package com.arif.hrs.model;

import java.sql.Timestamp;

import com.arif.hrs.model.enums.EmployeeGenderEnum;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity(name = "employeeModel")
@Table(name = "t_employee", uniqueConstraints = @UniqueConstraint(name = "t_employee_unique_employee_number", columnNames = "employee_number"))
@Getter
@Setter
@NoArgsConstructor
public class EmployeeModel extends BasicModel {

  @Id
  @Column(name = "id")
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @Column(name = "first_name")
  private String firstName;

  @Column(name = "last_name")
  private String lastName;

  @Column(name = "gender")
  @Enumerated(EnumType.STRING)
  private EmployeeGenderEnum gender;

  @Column(name = "identification_key")
  private String identificationKey;

  @Column(name = "identification_type")
  private String identificationType;

  @Column(name = "tax_number")
  private String taxNumber;

  @Column(name = "phone_number")
  private String phoneNumber;

  @Column(name = "email")
  private String email;

  @Column(name = "employee_number")
  private String employeeNumber;

  @Column(name = "date_of_birth")
  private Timestamp dateOfBirth;
}
