package com.arif.hrs.model;

import java.sql.Timestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity(name = "departmentDetail")
@Table(name = "t_department_detail")
@Getter
@Setter
@NoArgsConstructor
public class DepartmentDetailModel extends BasicModel {

  @Id
  @Column(name = "id")
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "department_id", referencedColumnName = "id", nullable = false)
  private DepartmentModel department;

  @ManyToOne(fetch = FetchType.EAGER, optional = false)
  @JoinColumn(name = "employee_id", referencedColumnName = "id", nullable = false)
  private EmployeeModel employee;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "schedule_id", referencedColumnName = "id", nullable = false)
  private ScheduleModel schedule;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "jobtype_id", referencedColumnName = "id", nullable = false)
  private JobTypeModel jobType;

  @Column(name = "is_head")
  private Boolean isHead;

  @Column(name = "active")
  private Boolean active;

  @Column(name = "start_date", nullable = false)
  private Timestamp startDate;

  @Column(name = "end_date")
  private Timestamp endDate;
}
