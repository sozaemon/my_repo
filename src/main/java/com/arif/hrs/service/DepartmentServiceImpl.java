package com.arif.hrs.service;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.Function;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.arif.hrs.domain.dto.DepartmentDto;
import com.arif.hrs.domain.dto.PageDto;
import com.arif.hrs.domain.dto.PaginationDto;
import com.arif.hrs.domain.service.DepartmentServiceDomain;
import com.arif.hrs.mapper.DepartmentMapper;
import com.arif.hrs.model.DepartmentModel;
import com.arif.hrs.repository.DepartmentRepository;
import com.arif.hrs.service.serviceutility.CommonImpl;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Service
@Transactional(rollbackOn = Exception.class)
@Slf4j
public class DepartmentServiceImpl implements DepartmentServiceDomain {

  private final DepartmentRepository departmentRepository;
  private final DepartmentMapper mapper;

  public DepartmentServiceImpl(DepartmentRepository departmentRepository, DepartmentMapper mapper) {
    this.departmentRepository = departmentRepository;
    this.mapper = mapper;
  }

  @Override
  public Optional<DepartmentDto> getOne(Integer id) {
    log.info("Get department by id {}", id);
    DepartmentModel model = departmentRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Department not found: " + id));
    return Optional.of(mapper.modelToDto(model));
  }

  @Override
  public DepartmentDto create(DepartmentDto dto) {
    log.info("Create department");
    validateParentDepartment(dto.getParentDepartmentId());
    DepartmentModel model = departmentRepository.save(mapper.dtoToModel(dto));
    return mapper.modelToDto(model);
  }

  @Override
  public DepartmentDto update(DepartmentDto dto) throws EntityNotFoundException {
    log.info("Update department by id {}", dto.getId());
    DepartmentModel model = departmentRepository.findById(dto.getId())
        .orElseThrow(() -> new EntityNotFoundException("Department not found: " + dto.getId()));
    validateParentDepartment(dto.getParentDepartmentId());
    validateParentDepartmentHierarchy(dto.getId(), dto.getParentDepartmentId());
    DepartmentModel updatedModel = mapper.dtoToModel(dto);

    model.setDepartmentName(updatedModel.getDepartmentName());
    model.setParentDepartment(updatedModel.getParentDepartment());
    model.setActive(updatedModel.getActive());

    return mapper.modelToDto(departmentRepository.save(model));
  }

  @Override
  public void delete(Integer id) throws EntityNotFoundException {
    log.info("Delete department by id {}", id);
    DepartmentModel model = departmentRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Department not found: " + id));
    departmentRepository.delete(model);
  }

  @Override
  public PageDto<DepartmentDto> paginate(PaginationDto paginationRequest) {
    log.info("Paginate departments");
    Specification<DepartmentModel> specification = CommonImpl.buildFilterSpecificationDto(
        paginationRequest.getFilters(), DepartmentDto.class);
    Pageable page = CommonImpl.buildPaginationPage(paginationRequest, "id", DepartmentDto.class);

    Page<DepartmentModel> pageModel = departmentRepository.findAll(specification, page);
    List<DepartmentDto> data = pageModel.getContent().stream().map(mapper::modelToDto).toList();
    return new PageDto<>(pageModel, data);
  }

  private void validateParentDepartment(Integer parentDepartmentId) {
    if (parentDepartmentId != null && !departmentRepository.existsById(parentDepartmentId)) {
      throw new EntityNotFoundException("Parent department not found: " + parentDepartmentId);
    }
  }

  private Boolean checkChildDepartment(Integer currentDepartmentId, Integer parentDepartmentId) {
    List<DepartmentModel> child = departmentRepository
        .findAll(departmentRepository.fetchChildDepartment(currentDepartmentId));

    Boolean result = true;
    for (DepartmentModel c : child) {
      if (c.getId().equals(parentDepartmentId)) {
        return false;
      }

      Boolean childResult = checkChildDepartment(c.getId(), parentDepartmentId);
      if (!childResult) {
        result = childResult;
        break;
      }
    }

    return result;
  }

  private void validateParentDepartmentHierarchy(Integer departmentId, Integer parentDepartmentId) {

    if (parentDepartmentId != null) {
      Optional<DepartmentModel> parent = departmentRepository.findById(parentDepartmentId);

      if (parent.isEmpty()) {
        throw new IllegalArgumentException("Parent Department is not exists");
      }

      Boolean checkParentHierarchy = this.checkChildDepartment(departmentId, parentDepartmentId);

      if (!checkParentHierarchy) {
        throw new IllegalArgumentException("Parent Department is reside in child hierarchy");
      }
    }
    // Set<Integer> visitedDepartmentIds = new HashSet<>();
    // Integer ancestorId = parentDepartmentId;

    // while (ancestorId != null) {
    // if (ancestorId.equals(departmentId)) {
    // throw new IllegalArgumentException("A department cannot be the parent of
    // itself or one of its descendants");
    // }
    // if (!visitedDepartmentIds.add(ancestorId)) {
    // throw new IllegalArgumentException("Parent department hierarchy already
    // contains a cycle");
    // }

    // Integer currentAncestorId = ancestorId;
    // DepartmentModel ancestor = departmentRepository.findById(currentAncestorId)
    // .orElseThrow(() -> new EntityNotFoundException("Parent department not found:
    // " + currentAncestorId));
    // DepartmentModel parent = ancestor.getParentDepartment();
    // ancestorId = parent == null ? null : parent.getId();
    // }
  }
}
