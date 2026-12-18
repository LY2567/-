package com.campus.pet.controller;

import com.campus.pet.common.ApiResponse;
import com.campus.pet.common.PageResult;
import com.campus.pet.common.RequireRole;
import com.campus.pet.dto.ApplicationVO;
import com.campus.pet.dto.DemandReq;
import com.campus.pet.dto.DemandVO;
import com.campus.pet.service.ApplicationService;
import com.campus.pet.service.DemandService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/demands")
public class DemandController {

    private final DemandService demandService;
    private final ApplicationService applicationService;

    public DemandController(DemandService demandService, ApplicationService applicationService) {
        this.demandService = demandService;
        this.applicationService = applicationService;
    }

    @PostMapping
    @RequireRole("OWNER")
    public ApiResponse<DemandVO.Item> publish(@Valid @RequestBody DemandReq.Publish req) {
        return ApiResponse.ok(demandService.publish(req));
    }

    @GetMapping
    public ApiResponse<PageResult<DemandVO.Item>> hall(
            @RequestParam(required = false) String mode,
            @RequestParam(required = false) String species,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateTo,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "8") int size) {
        return ApiResponse.ok(demandService.hall(mode, species, minPrice, maxPrice, dateFrom, dateTo, page, size));
    }

    @GetMapping("/mine")
    @RequireRole("OWNER")
    public ApiResponse<List<DemandVO.Item>> mine() {
        return ApiResponse.ok(demandService.mine());
    }

    @GetMapping("/{id}")
    public ApiResponse<DemandVO.Detail> detail(@PathVariable Long id) {
        return ApiResponse.ok(demandService.detail(id));
    }

    @PostMapping("/{id}/applications")
    @RequireRole("SITTER")
    public ApiResponse<ApplicationVO.Item> apply(@PathVariable Long id,
                                                 @RequestBody ApplicationApply req) {
        return ApiResponse.ok(applicationService.apply(id, req.message()));
    }

    @PostMapping("/{id}/cancel")
    @RequireRole("OWNER")
    public ApiResponse<Void> cancel(@PathVariable Long id) {
        demandService.cancel(id);
        return ApiResponse.ok();
    }

    public record ApplicationApply(String message) {
    }
}
