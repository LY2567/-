package com.campus.pet.service;

import com.campus.pet.common.BizException;
import com.campus.pet.common.UserContext;
import com.campus.pet.dto.PetReq;
import com.campus.pet.entity.Pet;
import com.campus.pet.repository.BoardingOrderRepository;
import com.campus.pet.repository.DemandRepository;
import com.campus.pet.repository.PetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PetService {

    private final PetRepository petRepository;
    private final DemandRepository demandRepository;
    private final BoardingOrderRepository orderRepository;

    public PetService(PetRepository petRepository,
                      DemandRepository demandRepository,
                      BoardingOrderRepository orderRepository) {
        this.petRepository = petRepository;
        this.demandRepository = demandRepository;
        this.orderRepository = orderRepository;
    }

    public List<Pet> listMine() {
        return petRepository.findByOwnerIdOrderByIdDesc(UserContext.requireUserId());
    }

    public Pet get(Long id) {
        Long userId = UserContext.requireUserId();
        return petRepository.findByIdAndOwnerId(id, userId)
                .orElseThrow(() -> new BizException(404, "宠物档案不存在或无权访问"));
    }

    @Transactional
    public Pet create(PetReq req) {
        Long userId = UserContext.requireUserId();
        Pet pet = new Pet();
        pet.setOwnerId(userId);
        apply(pet, req);
        return petRepository.save(pet);
    }

    @Transactional
    public Pet update(Long id, PetReq req) {
        Pet pet = get(id);
        apply(pet, req);
        return petRepository.save(pet);
    }

    @Transactional
    public void delete(Long id) {
        Pet pet = get(id);
        if (demandRepository.countByPetId(id) > 0 || orderRepository.countByPetId(id) > 0) {
            throw new BizException(409, "该宠物已有需求或订单记录，不能删除");
        }
        petRepository.delete(pet);
    }

    private void apply(Pet pet, PetReq req) {
        pet.setName(req.name().trim());
        pet.setSpecies(req.species());
        pet.setBreed(req.breed());
        pet.setBirthday(req.birthday());
        pet.setWeight(req.weight());
        pet.setVaccinated(Boolean.TRUE.equals(req.vaccinated()));
        pet.setSterilized(Boolean.TRUE.equals(req.sterilized()));
        pet.setAllergy(req.allergy());
        pet.setMedicine(req.medicine());
        pet.setPersonalityTags(req.personalityTags());
        pet.setAvatar(req.avatar());
        pet.setImages(req.images());
    }
}
