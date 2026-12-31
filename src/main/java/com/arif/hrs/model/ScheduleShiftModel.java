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
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "t_schedule_shift")
public class ScheduleShiftModel extends BasicModel {

  @Id
  @Column(name = "id")
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Integer id;

  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "schedule_id", referencedColumnName = "id")
  private ScheduleModel schedule;

  @ManyToOne(fetch = FetchType.EAGER)
  @JoinColumn(name = "shift_id", referencedColumnName = "id")
  private ShiftModel shift;

  @Column(name = "rotation_index")
  private Integer rotationIndex;

}
