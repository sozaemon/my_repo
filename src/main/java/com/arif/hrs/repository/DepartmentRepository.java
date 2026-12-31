package com.arif.hrs.repository;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.arif.hrs.model.DepartmentModel;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;

public interface DepartmentRepository
        extends JpaRepository<DepartmentModel, Integer>, JpaSpecificationExecutor<DepartmentModel> {

    default Specification<DepartmentModel> fetchChildDepartment(Integer departmentId) {
        return (root, query, builder) -> {
            Join<DepartmentModel, DepartmentModel> parent = root.join("parentDepartment", JoinType.INNER);
            return builder.and(builder.equal(parent.get("id"), departmentId));
        };
    }
}
