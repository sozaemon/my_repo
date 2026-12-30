package com.arif.hrs.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.arif.hrs.model.JobTypeModel;

public interface JobTypeRepository
    extends JpaRepository<JobTypeModel, Integer>, JpaSpecificationExecutor<JobTypeModel> {

}
