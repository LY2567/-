package com.campus.pet.service;

import com.campus.pet.common.BizException;
import com.campus.pet.common.UserContext;
import com.campus.pet.dto.SitterReq;
import com.campus.pet.entity.SitterProfile;
import com.campus.pet.entity.User;
import com.campus.pet.repository.ReviewRepository;
import com.campus.pet.repository.SitterProfileRepository;
import com.campus.pet.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SitterService {

    private final SitterProfileRepository sitterProfileRepository;
    private final UserRepository userRepository;
    private final ReviewRepository reviewRepository;

    public SitterService(SitterProfileRepository sitterProfileRepository,
                         UserRepository userRepository,
                         ReviewRepository reviewRepository) {
        this.sitterProfileRepository = sitterProfileRepository;
        this.userRepository = userRepository;
        this.reviewRepository = reviewRepository;
    }

    @Transactional
    public SitterReq.ProfileVO apply(SitterReq.Apply req) {
        Long userId = UserContext.requireUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BizException(404, "用户不存在"));
        if (!"SITTER".equals(user.getRole())) {
            throw new BizException(403, "只有寄养人账号可以提交认证");
        }
        if (!"ACTIVE".equals(user.getStatus())) {
            throw new BizException(403, "账号已被封禁，无法提交认证");
        }

        SitterProfile profile = sitterProfileRepository.findByUserId(userId).orElseGet(() -> {
            SitterProfile created = new SitterProfile();
            created.setUserId(userId);
            return created;
        });
        profile.setLivingType(req.livingType());
        profile.setAcceptPetTypes(String.join(",", req.acceptPetTypes()));
        profile.setExperienceYears(req.experienceYears());
        profile.setProofImages(req.proofImages());
        profile.setIntro(req.intro());
        profile.setVerifyStatus("PENDING");
        profile.setAuditRemark(null);
        profile.setAuditedAt(null);
        sitterProfileRepository.save(profile);
        return toVO(profile, user);
    }

    public SitterReq.ProfileVO mine() {
        Long userId = UserContext.requireUserId();
        SitterProfile profile = sitterProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new BizException(404, "尚未提交寄养人认证"));
        User user = userRepository.findById(userId).orElseThrow();
        return toVO(profile, user);
    }

    public List<SitterReq.ProfileVO> listByStatus(String status) {
        List<SitterProfile> profiles = (status == null || status.isBlank())
                ? sitterProfileRepository.findAll()
                : sitterProfileRepository.findByVerifyStatusOrderByCreatedAtDesc(status);
        return profiles.stream().map(p -> toVO(p, userRepository.findById(p.getUserId()).orElse(null)))
                .toList();
    }

    @Transactional
    public SitterReq.ProfileVO audit(Long userId, SitterReq.Audit req) {
        SitterProfile profile = sitterProfileRepository.findByUserId(userId)
                .orElseThrow(() -> new BizException(404, "该用户没有寄养人认证记录"));
        profile.setVerifyStatus(Boolean.TRUE.equals(req.approved()) ? "APPROVED" : "REJECTED");
        profile.setAuditRemark(req.remark());
        profile.setAuditedAt(LocalDateTime.now());
        sitterProfileRepository.save(profile);
        return toVO(profile, userRepository.findById(userId).orElse(null));
    }

    public SitterProfile requireApproved(Long sitterId) {
        SitterProfile profile = sitterProfileRepository.findByUserId(sitterId)
                .orElseThrow(() -> new BizException(403, "请先提交寄养人认证"));
        if (!"APPROVED".equals(profile.getVerifyStatus())) {
            throw new BizException(403, "寄养人认证尚未通过，暂时不能接单");
        }
        return profile;
    }

    private SitterReq.ProfileVO toVO(SitterProfile profile, User user) {
        return SitterReq.ProfileVO.builder()
                .userId(profile.getUserId())
                .username(user == null ? null : user.getUsername())
                .nickname(user == null ? null : user.getNickname())
                .phone(user == null ? null : user.getPhone())
                .livingType(profile.getLivingType())
                .acceptPetTypes(profile.getAcceptPetTypes())
                .experienceYears(profile.getExperienceYears())
                .proofImages(profile.getProofImages())
                .intro(profile.getIntro())
                .verifyStatus(profile.getVerifyStatus())
                .auditRemark(profile.getAuditRemark())
                .creditScore(profile.getCreditScore())
                .totalOrders(profile.getTotalOrders())
                .auditedAt(profile.getAuditedAt())
                .reviewCount(reviewRepository.countByToUserId(profile.getUserId()))
                .build();
    }
}
