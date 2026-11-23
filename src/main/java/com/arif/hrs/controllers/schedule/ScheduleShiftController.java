package com.arif.hrs.controllers.schedule;

import java.util.List;
import java.util.Optional;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.arif.hrs.controllers.ResponseModel;
import com.arif.hrs.controllers.httpmodel.PageResponse;
import com.arif.hrs.controllers.httpmodel.PaginationRequest;
import com.arif.hrs.controllers.httpmodel.ScheduleShift;
import com.arif.hrs.controllers.util.ControllerUtil;
import com.arif.hrs.domain.dto.PageDto;
import com.arif.hrs.domain.dto.PaginationDto;
import com.arif.hrs.domain.dto.ScheduleShiftDto;
import com.arif.hrs.domain.dto.annotations.ValidationGroups;
import com.arif.hrs.domain.service.ScheduleShiftServiceDomain;
import com.arif.hrs.mapper.ScheduleShiftMapper;

import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;

@RestController
@RequestMapping("/api/schedule-shift")
@Slf4j
public class ScheduleShiftController {

  private final ScheduleShiftServiceDomain scheduleShiftService;
  private final ScheduleShiftMapper mapper;

  public ScheduleShiftController(ScheduleShiftServiceDomain scheduleShiftService,
      ScheduleShiftMapper mapper) {
    this.scheduleShiftService = scheduleShiftService;
    this.mapper = mapper;
  }

  @GetMapping("/{scheduleShiftId}")
  public ResponseEntity<ResponseModel<ScheduleShift>> get(@PathVariable("scheduleShiftId") Integer id) {
    log.info("list all schedule shift");

    Optional<ScheduleShiftDto> dto = scheduleShiftService.getOne(id);

    return ControllerUtil.createSuccessResponse(mapper.dtoToHttp(dto.get()), "success to fetch schedule shift");
  }

  @PostMapping("/list")
  public ResponseEntity<ResponseModel<PageResponse<ScheduleShift>>> listScheduleShift(
      @Valid @RequestBody PaginationRequest request) {
    log.info("list schedule shift");

    PageDto<ScheduleShiftDto> result = scheduleShiftService.paginate(new PaginationDto(request));

    List<ScheduleShift> scheduleShifts = result.getData().stream().map(mapper::dtoToHttp).toList();
    PageResponse<ScheduleShift> response = new PageResponse<>(result, scheduleShifts);

    return ControllerUtil.createSuccessResponse(response, "success to fetch schedule shift");
  }

  @PostMapping("/create")
  public ResponseEntity<ResponseModel<ScheduleShift>> create(
      @Validated(ValidationGroups.Create.class) @RequestBody ScheduleShift v) {
    log.info("create schedule shift {}", v);

    ScheduleShiftDto dto = scheduleShiftService.create(mapper.httpToDto(v));
    return ControllerUtil.createSuccessResponse(mapper.dtoToHttp(dto), "success to create schedule shift");
  }

  @PutMapping("/update")
  public ResponseEntity<ResponseModel<ScheduleShift>> update(
      @Validated(ValidationGroups.Update.class) @RequestBody ScheduleShift v) {
    log.info("update schedule shift {}", v);

    ScheduleShiftDto dto = scheduleShiftService.update(mapper.httpToDto(v));
    return ControllerUtil.createSuccessResponse(mapper.dtoToHttp(dto), "success to update schedule shift");
  }

  @DeleteMapping("/delete/{id}")
  public ResponseEntity<ResponseModel<String>> delete(@PathVariable Integer id) {
    log.info("delete schedule shift {}", id);
    scheduleShiftService.delete(id);
    return ControllerUtil.createSuccessResponse("success to delete schedule shift", "success to delete schedule shift");
  }

}
