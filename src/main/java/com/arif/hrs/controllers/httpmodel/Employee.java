package com.arif.hrs.controllers.httpmodel;

import java.sql.Timestamp;

import com.arif.hrs.domain.dto.annotations.ValidationGroups;
import com.arif.hrs.model.enums.EmployeeGenderEnum;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

@Data
public class Employee {
    @JsonProperty("id")
    @NotNull(message = "id is required", groups = ValidationGroups.Update.class)
    private Integer id;

    @JsonProperty("first_name")
    @NotBlank(message = "first name is required", groups = { ValidationGroups.Create.class,
            ValidationGroups.Update.class })
    private String firstName;

    @JsonProperty("last_name")
    @NotBlank(message = "last name is required", groups = { ValidationGroups.Create.class,
            ValidationGroups.Update.class })
    private String lastName;

    @JsonProperty("gender")
    @NotBlank(message = "gender is required", groups = { ValidationGroups.Create.class,
            ValidationGroups.Update.class })
    @Pattern(regexp = "M|F|N", message = "gender must be M, F, or N", groups = {
            ValidationGroups.Create.class, ValidationGroups.Update.class })
    private EmployeeGenderEnum gender;

    @JsonProperty("identification_key")
    @NotBlank(message = "identification key is required", groups = { ValidationGroups.Create.class,
            ValidationGroups.Update.class })
    private String identificationKey;

    @JsonProperty("identification_type")
    @NotBlank(message = "identification type is required", groups = { ValidationGroups.Create.class,
            ValidationGroups.Update.class })
    private String identificationType;

    @JsonProperty("tax_number")
    @NotBlank(message = "tax number is required", groups = { ValidationGroups.Create.class,
            ValidationGroups.Update.class })
    private String taxNumber;

    @JsonProperty("phone_number")
    @NotBlank(message = "phone number is required", groups = { ValidationGroups.Create.class,
            ValidationGroups.Update.class })
    private String phoneNumber;

    @JsonProperty("email")
    @NotBlank(message = "email is required", groups = { ValidationGroups.Create.class,
            ValidationGroups.Update.class })
    @Email(message = "email must be a valid email address", groups = { ValidationGroups.Create.class,
            ValidationGroups.Update.class })
    private String email;

    @JsonProperty("employee_number")
    @NotBlank(message = "employee number is required", groups = { ValidationGroups.Create.class,
            ValidationGroups.Update.class })
    private String employeeNumber;

    @JsonProperty("date_of_birth")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @NotNull(message = "date of birth is required", groups = { ValidationGroups.Create.class,
            ValidationGroups.Update.class })
    private Timestamp dateOfBirth;
}
