package com.campus.pet.controller;

import com.campus.pet.common.ApiResponse;
import com.campus.pet.common.RequireRole;
import com.campus.pet.dto.PetReq;
import com.campus.pet.entity.Pet;
import com.campus.pet.service.PetService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/pets")
@RequireRole("OWNER")
public class PetController {

    private final PetService petService;

    public PetController(PetService petService) {
        this.petService = petService;
    }

    @GetMapping
    public ApiResponse<List<Pet>> list() {
        return ApiResponse.ok(petService.listMine());
    }

    @GetMapping("/{id}")
    public ApiResponse<Pet> detail(@PathVariable Long id) {
        return ApiResponse.ok(petService.get(id));
    }

    @PostMapping
    public ApiResponse<Pet> create(@Valid @RequestBody PetReq req) {
        return ApiResponse.ok(petService.create(req));
    }

    @PutMapping("/{id}")
    public ApiResponse<Pet> update(@PathVariable Long id, @Valid @RequestBody PetReq req) {
        return ApiResponse.ok(petService.update(id, req));
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id) {
        petService.delete(id);
        return ApiResponse.ok();
    }
}
