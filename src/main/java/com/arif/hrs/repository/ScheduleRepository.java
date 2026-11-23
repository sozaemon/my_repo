package com.arif.hrs.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import com.arif.hrs.model.ScheduleModel;

public interface ScheduleRepository
    extends JpaRepository<ScheduleModel, Integer>, JpaSpecificationExecutor<ScheduleModel> {

}
