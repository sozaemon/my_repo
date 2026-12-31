package com.arif.hrs.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.arif.hrs.model.DepartmentDetailModel;

public interface DepartmentDetailRepository
    extends JpaRepository<DepartmentDetailModel, Integer>, JpaSpecificationExecutor<DepartmentDetailModel> {

}
