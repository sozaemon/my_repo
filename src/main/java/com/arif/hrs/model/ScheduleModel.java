package com.arif.hrs.model;

import java.sql.Timestamp;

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

@Getter 
@Setter 
@Entity 
@NoArgsConstructor 
@Table(name="t_schedule", uniqueConstraints = @UniqueConstraint(columnNames = {"code"}))
public class ScheduleModel extends BasicModel{
  
  @Id
  @Column(name = "id")
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @Column(name = "code")
  private String code;

  @Column(name="schedule_name")
  private String scheduleName;

  @Column(name="start_date")
  private Timestamp startDate;

  @Column(name="is_active")
  private Boolean isActive;

  @Column(name="is_flexible" )
  private Boolean isFlexible;
}
