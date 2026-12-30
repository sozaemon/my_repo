package com.arif.hrs.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity(name = "jobType")
@Table(name = "t_jobtype", uniqueConstraints = {
    @UniqueConstraint(name = "t_jobtype_unique_job_code", columnNames = "job_code"),
    @UniqueConstraint(name = "t_jobtype_unique_job_name", columnNames = "job_name")
})
@Getter
@Setter
@NoArgsConstructor
public class JobTypeModel extends BasicModel {

  @Id
  @Column(name = "id")
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @Column(name = "job_code")
  private String jobCode;

  @Column(name = "job_name")
  private String jobName;

  @Column(name = "job_level")
  private Integer jobLevel;

  @Column(name = "job_description")
  private String jobDescription;
}
