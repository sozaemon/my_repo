package com.arif.hrs.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.arif.hrs.model.DepartmentModel;

public interface DepartmentRepository
    extends JpaRepository<DepartmentModel, Integer>, JpaSpecificationExecutor<DepartmentModel> {

}
