package com.arif.hrs.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity(name = "department")
@Table(name = "t_department", uniqueConstraints = {
    @UniqueConstraint(name = "t_department_unique_department_code", columnNames = "department_code")
})
@Getter
@Setter
@NoArgsConstructor
public class DepartmentModel extends BasicModel {

  @Id
  @Column(name = "id")
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @Column(name = "department_code", nullable = false, length = 5)
  private String departmentCode;

  @Column(name = "department_name", length = 100)
  private String departmentName;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "parent_department_id", referencedColumnName = "id")
  private DepartmentModel parentDepartment;

  @Column(name = "active")
  private Boolean active;
}
