package com.arif.hrs.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.arif.hrs.model.ScheduleShiftModel;

public interface ScheduleShiftRepository
        extends JpaRepository<ScheduleShiftModel, Integer>, JpaSpecificationExecutor<ScheduleShiftModel> {

}
