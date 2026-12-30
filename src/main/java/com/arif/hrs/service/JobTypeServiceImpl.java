package com.arif.hrs.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.arif.hrs.domain.dto.JobTypeDto;
import com.arif.hrs.domain.dto.PageDto;
import com.arif.hrs.domain.dto.PaginationDto;
import com.arif.hrs.domain.service.JobTypeServiceDomain;
import com.arif.hrs.mapper.JobTypeMapper;
import com.arif.hrs.model.JobTypeModel;
import com.arif.hrs.repository.JobTypeRepository;
import com.arif.hrs.service.serviceutility.CommonImpl;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;

@Service
@Transactional(rollbackOn = Exception.class)
@Slf4j
public class JobTypeServiceImpl implements JobTypeServiceDomain {

  private final JobTypeRepository jobTypeRepository;
  private final JobTypeMapper mapper;

  public JobTypeServiceImpl(JobTypeRepository jobTypeRepository, JobTypeMapper mapper) {
    this.jobTypeRepository = jobTypeRepository;
    this.mapper = mapper;
  }

  @Override
  public Optional<JobTypeDto> getOne(Integer id) {
    log.info("Get job type by id {}", id);
    JobTypeModel model = jobTypeRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Job type not found: " + id));
    return Optional.of(mapper.modelToDto(model));
  }

  @Override
  public JobTypeDto create(JobTypeDto dto) {
    log.info("Create job type");
    JobTypeModel model = jobTypeRepository.save(mapper.dtoToModel(dto));
    return mapper.modelToDto(model);
  }

  @Override
  public JobTypeDto update(JobTypeDto dto) throws EntityNotFoundException {
    log.info("Update job type by id {}", dto.getId());
    JobTypeModel model = jobTypeRepository.findById(dto.getId())
        .orElseThrow(() -> new EntityNotFoundException("Job type not found: " + dto.getId()));

    model.setJobName(dto.getJobName());
    model.setJobLevel(dto.getJobLevel());
    model.setJobDescription(dto.getJobDescription());

    return mapper.modelToDto(jobTypeRepository.save(model));
  }

  @Override
  public void delete(Integer id) throws EntityNotFoundException {
    log.info("Delete job type by id {}", id);
    JobTypeModel model = jobTypeRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("Job type not found: " + id));
    jobTypeRepository.delete(model);
  }

  @Override
  public PageDto<JobTypeDto> paginate(PaginationDto paginationRequest) {
    log.info("Paginate job types");
    Specification<JobTypeModel> specification = CommonImpl.buildFilterSpecificationDto(
        paginationRequest.getFilters(), JobTypeDto.class);
    Pageable page = CommonImpl.buildPaginationPage(paginationRequest, "id", JobTypeDto.class);

    Page<JobTypeModel> pageModel = jobTypeRepository.findAll(specification, page);
    List<JobTypeDto> data = pageModel.getContent().stream().map(mapper::modelToDto).toList();
    return new PageDto<>(pageModel, data);
  }
}
