package com.campus.pet.service;

import com.campus.pet.common.BizException;
import com.campus.pet.common.JwtUtil;
import com.campus.pet.common.UserContext;
import com.campus.pet.dto.AuthReq;
import com.campus.pet.dto.AuthVO;
import com.campus.pet.entity.SitterProfile;
import com.campus.pet.entity.User;
import com.campus.pet.repository.SitterProfileRepository;
import com.campus.pet.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final SitterProfileRepository sitterProfileRepository;
    private final WalletService walletService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository,
                       SitterProfileRepository sitterProfileRepository,
                       WalletService walletService,
                       PasswordEncoder passwordEncoder,
                       JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.sitterProfileRepository = sitterProfileRepository;
        this.walletService = walletService;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @Transactional
    public AuthVO.LoginVO register(AuthReq.Register req) {
        if (userRepository.existsByUsername(req.username())) {
            throw new BizException(409, "用户名已被占用");
        }
        if (userRepository.existsByPhone(req.phone())) {
            throw new BizException(409, "手机号已被注册");
        }

        User user = new User();
        user.setUsername(req.username());
        user.setPassword(passwordEncoder.encode(req.password()));
        user.setPhone(req.phone());
        user.setNickname(req.nickname() == null || req.nickname().isBlank() ? req.username() : req.nickname());
        user.setRole(req.role());
        user.setStatus("ACTIVE");
        userRepository.save(user);

        walletService.getOrCreate(user.getId());

        if ("SITTER".equals(req.role())) {
            SitterProfile profile = new SitterProfile();
            profile.setUserId(user.getId());
            profile.setVerifyStatus("NONE");
            profile.setCreditScore(100);
            profile.setTotalOrders(0);
            sitterProfileRepository.save(profile);
        }
        return login(new AuthReq.Login(req.username(), req.password()));
    }

    public AuthVO.LoginVO login(AuthReq.Login req) {
        User user = userRepository.findByUsername(req.username())
                .orElseThrow(() -> new BizException(401, "用户名或密码错误"));
        if (!passwordEncoder.matches(req.password(), user.getPassword())) {
            throw new BizException(401, "用户名或密码错误");
        }
        if ("BANNED".equals(user.getStatus())) {
            throw new BizException(403, "账号已被封禁，请联系管理员");
        }
        String token = jwtUtil.create(user.getId(), user.getUsername(), user.getRole());
        return AuthVO.LoginVO.builder().token(token).user(userVO(user)).build();
    }

    public AuthVO.UserVO me() {
        Long userId = UserContext.requireUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BizException(404, "用户不存在"));
        return userVO(user);
    }

    @Transactional
    public AuthVO.UserVO updateProfile(String nickname, String avatar, String phone) {
        Long userId = UserContext.requireUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BizException(404, "用户不存在"));
        if (nickname != null && !nickname.isBlank()) {
            user.setNickname(nickname.trim());
        }
        if (avatar != null) {
            user.setAvatar(avatar);
        }
        if (phone != null && !phone.isBlank() && !phone.equals(user.getPhone())) {
            if (userRepository.existsByPhone(phone)) {
                throw new BizException(409, "手机号已被其他账号使用");
            }
            user.setPhone(phone);
        }
        userRepository.save(user);
        return userVO(user);
    }

    private AuthVO.UserVO userVO(User user) {
        String verifyStatus = null;
        if ("SITTER".equals(user.getRole())) {
            verifyStatus = sitterProfileRepository.findByUserId(user.getId())
                    .map(SitterProfile::getVerifyStatus).orElse("NONE");
        }
        return AuthVO.UserVO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .nickname(user.getNickname())
                .phone(user.getPhone())
                .role(user.getRole())
                .status(user.getStatus())
                .avatar(user.getAvatar())
                .sitterVerifyStatus(verifyStatus)
                .build();
    }
}
