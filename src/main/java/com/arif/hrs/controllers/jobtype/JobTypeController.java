package com.arif.hrs.controllers.jobtype;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arif.hrs.controllers.ResponseModel;
import com.arif.hrs.controllers.httpmodel.JobType;
import com.arif.hrs.controllers.httpmodel.PageResponse;
import com.arif.hrs.controllers.httpmodel.PaginationRequest;
import com.arif.hrs.controllers.util.ControllerUtil;
import com.arif.hrs.domain.dto.JobTypeDto;
import com.arif.hrs.domain.dto.PageDto;
import com.arif.hrs.domain.dto.PaginationDto;
import com.arif.hrs.domain.dto.annotations.ValidationGroups;
import com.arif.hrs.domain.service.JobTypeServiceDomain;
import com.arif.hrs.mapper.JobTypeMapper;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/job-type")
@Slf4j
public class JobTypeController {

  private final JobTypeServiceDomain jobTypeService;
  private final JobTypeMapper jobTypeMapper;

  public JobTypeController(JobTypeServiceDomain jobTypeService, JobTypeMapper jobTypeMapper) {
    this.jobTypeService = jobTypeService;
    this.jobTypeMapper = jobTypeMapper;
  }

  @PostMapping("/list")
  public ResponseEntity<ResponseModel<PageResponse<JobType>>> listJobType(
      @Valid @RequestBody PaginationRequest request) {
    log.info("list job type");

    PageDto<JobTypeDto> result = jobTypeService.paginate(new PaginationDto(request));
    List<JobType> jobTypes = result.getData().stream().map(jobTypeMapper::dtoToHttp).toList();
    PageResponse<JobType> response = new PageResponse<>(result, jobTypes);

    return ControllerUtil.createSuccessResponse(response, "success to fetch job type");
  }

  @PostMapping("/create")
  public ResponseEntity<ResponseModel<JobType>> createJobType(
      @Validated(ValidationGroups.Create.class) @RequestBody JobType jobType) {
    log.info("create job type");

    JobTypeDto dto = jobTypeService.create(jobTypeMapper.httpToDto(jobType));

    return ControllerUtil.createSuccessResponse(jobTypeMapper.dtoToHttp(dto), "success create job type");
  }

  @PutMapping("/update")
  public ResponseEntity<ResponseModel<JobType>> updateJobType(
      @Validated(ValidationGroups.Update.class) @RequestBody JobType jobType) {
    log.info("update job type");

    JobTypeDto dto = jobTypeService.update(jobTypeMapper.httpToDto(jobType));

    return ControllerUtil.createSuccessResponse(jobTypeMapper.dtoToHttp(dto), "success update job type");
  }

  @DeleteMapping("/delete/{jobTypeId}")
  public ResponseEntity<ResponseModel<String>> deleteJobType(@PathVariable("jobTypeId") Integer jobTypeId) {
    log.info("delete job type");

    jobTypeService.delete(jobTypeId);

    return ControllerUtil.createSuccessResponse("Deleted", "success delete job type");
  }
}
