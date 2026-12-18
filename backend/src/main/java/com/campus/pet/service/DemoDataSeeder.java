package com.campus.pet.service;

import com.campus.pet.common.Codes;
import com.campus.pet.common.Status;
import com.campus.pet.entity.Application;
import com.campus.pet.entity.BoardingOrder;
import com.campus.pet.entity.DailyLog;
import com.campus.pet.entity.Demand;
import com.campus.pet.entity.Pet;
import com.campus.pet.entity.Review;
import com.campus.pet.entity.SitterProfile;
import com.campus.pet.entity.User;
import com.campus.pet.entity.Wallet;
import com.campus.pet.entity.WalletTxn;
import com.campus.pet.repository.ApplicationRepository;
import com.campus.pet.repository.BoardingOrderRepository;
import com.campus.pet.repository.DailyLogRepository;
import com.campus.pet.repository.DemandRepository;
import com.campus.pet.repository.PetRepository;
import com.campus.pet.repository.ReviewRepository;
import com.campus.pet.repository.SitterProfileRepository;
import com.campus.pet.repository.UserRepository;
import com.campus.pet.repository.WalletRepository;
import com.campus.pet.repository.WalletTxnRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * 首次启动时写入演示数据：三个角色账号、宠物档案、需求、进行中与已完成的订单、评价与钱包流水。
 * 已存在任何用户时不再执行，避免覆盖真实数据。
 */
@Component
public class DemoDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoDataSeeder.class);

    private final UserRepository userRepository;
    private final SitterProfileRepository sitterProfileRepository;
    private final PetRepository petRepository;
    private final DemandRepository demandRepository;
    private final ApplicationRepository applicationRepository;
    private final BoardingOrderRepository orderRepository;
    private final DailyLogRepository dailyLogRepository;
    private final ReviewRepository reviewRepository;
    private final WalletRepository walletRepository;
    private final WalletTxnRepository walletTxnRepository;
    private final PasswordEncoder passwordEncoder;

    public DemoDataSeeder(UserRepository userRepository,
                          SitterProfileRepository sitterProfileRepository,
                          PetRepository petRepository,
                          DemandRepository demandRepository,
                          ApplicationRepository applicationRepository,
                          BoardingOrderRepository orderRepository,
                          DailyLogRepository dailyLogRepository,
                          ReviewRepository reviewRepository,
                          WalletRepository walletRepository,
                          WalletTxnRepository walletTxnRepository,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.sitterProfileRepository = sitterProfileRepository;
        this.petRepository = petRepository;
        this.demandRepository = demandRepository;
        this.applicationRepository = applicationRepository;
        this.orderRepository = orderRepository;
        this.dailyLogRepository = dailyLogRepository;
        this.reviewRepository = reviewRepository;
        this.walletRepository = walletRepository;
        this.walletTxnRepository = walletTxnRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("已存在用户数据，跳过演示数据初始化");
            return;
        }
        String pwd = passwordEncoder.encode("123456");

        User owner = user("owner", pwd, "林小满", "13800000001", "OWNER");
        User sitter = user("sitter", pwd, "陈屿", "13800000002", "SITTER");
        User sitter2 = user("sitter2", pwd, "周晴", "13800000003", "SITTER");
        User sitter3 = user("sitter3", pwd, "苏禾", "13800000004", "SITTER");
        User admin = user("admin", pwd, "平台管理员", "13800000005", "ADMIN");

        sitterProfile(sitter, "OFF_CAMPUS", "CAT,DOG", 3,
                "本人校外租房，有两年猫咪寄养经验，可每天发视频反馈。", "APPROVED", 96, 8);
        sitterProfile(sitter2, "OFF_CAMPUS", "CAT", 2,
                "喜欢猫，宿舍附近租房，可上门喂猫、铲屎。", "APPROVED", 92, 4);
        sitterProfile(sitter3, "CAMPUS_DORM", "CAT,DOG", 1,
                "刚提交认证，等待平台审核。", "PENDING", 100, 0);

        Pet cat = pet(owner, "布丁", "CAT", "英国短毛猫", LocalDate.of(2022, 5, 1), "4.60",
                true, true, "无", "无", "亲人,贪吃,怕生");
        Pet dog = pet(owner, "豆豆", "DOG", "柯基", LocalDate.of(2023, 3, 12), "9.80",
                true, false, "鸡肉过敏", "每月驱虫", "精力旺,爱叫,亲人");
        Pet cat2 = pet(owner, "团子", "CAT", "中华田园猫", LocalDate.of(2021, 11, 20), "5.20",
                true, true, "无", "无", "高冷,安静");

        LocalDate today = LocalDate.now();

        Demand finishedDemand = demand(owner, cat2, "BOARDING", today.minusDays(13), today.minusDays(11),
                "40.00", "每天帮忙梳毛，晚上视频报平安。", Status.DEMAND_MATCHED,
                today.minusDays(12).atTime(23, 59));
        Demand boardingDemand = demand(owner, dog, "BOARDING", today.minusDays(1), today.plusDays(2),
                "50.00", "早晚各遛一次，出门必须牵引绳，不能喂鸡骨头。", Status.DEMAND_MATCHED,
                today.minusDays(2).atTime(23, 59));
        Demand openDemand = demand(owner, cat, "BOARDING", today.plusDays(5), today.plusDays(7),
                "45.00", "布丁怕生，需要安静环境；每天发一次照片和视频，猫粮自带。", Status.DEMAND_PUBLISHED,
                today.plusDays(5).atTime(23, 59));
        Demand dropInDemand = demand(owner, dog, "DROP_IN", today.plusDays(4), today.plusDays(6),
                "35.00", "上门添粮换水、清理猫砂/狗厕所，顺便遛 20 分钟。", Status.DEMAND_PUBLISHED,
                today.plusDays(4).atTime(23, 59));

        Application seededApplication = new Application();
        seededApplication.setDemandId(openDemand.getId());
        seededApplication.setSitterId(sitter2.getId());
        seededApplication.setMessage("我住校外，离学校两站路，可以上门照顾布丁，有两年养猫经验。");
        seededApplication.setStatus(Status.APP_PENDING);
        seededApplication.setCreatedAt(LocalDateTime.now().minusHours(6));
        applicationRepository.save(seededApplication);

        // 已完成的历史订单：用于看板、评价与信用分演示
        BoardingOrder completed = new BoardingOrder();
        completed.setOrderNo("BO2026" + today.minusDays(12).toString().replace("-", "").substring(4) + "001");
        completed.setDemandId(finishedDemand.getId());
        completed.setOwnerId(owner.getId());
        completed.setSitterId(sitter.getId());
        completed.setPetId(cat2.getId());
        completed.setMode("BOARDING");
        completed.setStartDate(today.minusDays(11));
        completed.setEndDate(today.minusDays(9));
        completed.setDays(3);
        completed.setActualDays(3);
        completed.setUnitPrice(new BigDecimal("40.00"));
        completed.setExtraFee(BigDecimal.ZERO);
        completed.setServiceFee(new BigDecimal("9.60"));
        completed.setAmount(new BigDecimal("120.00"));
        completed.setStatus(Status.ORDER_COMPLETED);
        completed.setCreatedAt(today.minusDays(12).atTime(20, 15));
        completed.setPayTime(today.minusDays(12).atTime(20, 30));
        completed.setStartTime(today.minusDays(11).atTime(9, 0));
        completed.setSendTime(today.minusDays(9).atTime(10, 0));
        completed.setReceiveTime(today.minusDays(9).atTime(18, 30));
        completed.setHandoverNote("团子状态很好，附了送回时的照片。");
        completed.setFinishTime(today.minusDays(9).atTime(19, 0));
        completed = orderRepository.save(completed);
        log.info("演示订单已生成：id={}, no={}", completed.getId(), completed.getOrderNo());

        for (int i = 0; i < 3; i++) {
            dailyLog(completed, today.minusDays(11).plusDays(i), "今天团子吃了大半碗粮，精神状态不错。");
        }

        review(completed, owner, sitter, 5, "准时,细心,沟通顺畅", "每天都有照片，团子接回来还胖了一点。");
        review(completed, sitter, owner, 5, "沟通顺畅,宠物可爱", "主人很好沟通，团子很乖。");

        // 服务中的订单：寄养人可直接演示打卡、异常上报
        BoardingOrder boarding = new BoardingOrder();
        boarding.setOrderNo("BO2026" + today.minusDays(2).toString().replace("-", "").substring(4) + "002");
        boarding.setDemandId(boardingDemand.getId());
        boarding.setOwnerId(owner.getId());
        boarding.setSitterId(sitter.getId());
        boarding.setPetId(dog.getId());
        boarding.setMode("BOARDING");
        boarding.setStartDate(today.minusDays(1));
        boarding.setEndDate(today.plusDays(2));
        boarding.setDays(4);
        boarding.setUnitPrice(new BigDecimal("50.00"));
        boarding.setExtraFee(BigDecimal.ZERO);
        boarding.setServiceFee(BigDecimal.ZERO);
        boarding.setAmount(new BigDecimal("200.00"));
        boarding.setStatus(Status.ORDER_BOARDING);
        boarding.setCreatedAt(today.minusDays(3).atTime(21, 0));
        boarding.setPayTime(today.minusDays(3).atTime(21, 10));
        boarding.setStartTime(today.minusDays(1).atTime(9, 30));
        boarding = orderRepository.save(boarding);

        dailyLog(boarding, today.minusDays(1), "豆豆今天遛了两次，晚饭吃得很干净。");

        Wallet ownerWallet = wallet(owner, "4680.00", "200.00");
        Wallet sitterWallet = wallet(sitter, "110.40", "0.00");
        wallet(sitter2, "300.00", "0.00");
        wallet(admin, "0.00", "0.00");

        txn(ownerWallet.getId(), owner.getId(), completed.getId(), "FREEZE", "-120.00", "4880.00",
                "托管冻结：" + completed.getOrderNo(), completed.getCreatedAt());
        txn(ownerWallet.getId(), owner.getId(), completed.getId(), "UNFREEZE", "0.00", "4880.00",
                "托管解冻：" + completed.getOrderNo(), completed.getFinishTime());
        txn(sitterWallet.getId(), sitter.getId(), completed.getId(), "INCOME", "120.00", "120.00",
                "寄养服务收入", completed.getFinishTime());
        txn(sitterWallet.getId(), sitter.getId(), completed.getId(), "SERVICE_FEE", "-9.60", "110.40",
                "平台服务费 8%", completed.getFinishTime());
        txn(ownerWallet.getId(), owner.getId(), boarding.getId(), "FREEZE", "-200.00", "4680.00",
                "托管冻结：" + boarding.getOrderNo(), boarding.getPayTime());

        log.info("演示数据初始化完成：owner / sitter / sitter2 / sitter3 / admin，密码均为 123456");
        log.info("演示需求：{}、{}", openDemand.getDemandNo(), dropInDemand.getDemandNo());
    }

    private User user(String username, String password, String nickname, String phone, String role) {
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setNickname(nickname);
        user.setPhone(phone);
        user.setRole(role);
        user.setStatus("ACTIVE");
        return userRepository.save(user);
    }

    private void sitterProfile(User user, String living, String types, int years, String intro,
                               String status, int credit, int orders) {
        SitterProfile profile = new SitterProfile();
        profile.setUserId(user.getId());
        profile.setLivingType(living);
        profile.setAcceptPetTypes(types);
        profile.setExperienceYears(years);
        profile.setIntro(intro);
        profile.setProofImages(status.equals("PENDING") ? "/demo/proof-pet.svg" : "/demo/proof-room.svg");
        profile.setVerifyStatus(status);
        profile.setCreditScore(credit);
        profile.setTotalOrders(orders);
        profile.setAuditedAt(status.equals("APPROVED") ? LocalDateTime.now().minusDays(20) : null);
        sitterProfileRepository.save(profile);
    }

    private Pet pet(User owner, String name, String species, String breed, LocalDate birthday, String weight,
                    boolean vaccinated, boolean sterilized, String allergy, String medicine, String tags) {
        Pet pet = new Pet();
        pet.setOwnerId(owner.getId());
        pet.setName(name);
        pet.setSpecies(species);
        pet.setBreed(breed);
        pet.setBirthday(birthday);
        pet.setWeight(new BigDecimal(weight));
        pet.setVaccinated(vaccinated);
        pet.setSterilized(sterilized);
        pet.setAllergy(allergy);
        pet.setMedicine(medicine);
        pet.setPersonalityTags(tags);
        return petRepository.save(pet);
    }

    private Demand demand(User owner, Pet pet, String mode, LocalDate start, LocalDate end, String price,
                          String requirements, String status, LocalDateTime expireAt) {
        Demand demand = new Demand();
        demand.setDemandNo(Codes.demandNo());
        demand.setOwnerId(owner.getId());
        demand.setPetId(pet.getId());
        demand.setMode(mode);
        demand.setStartDate(start);
        demand.setEndDate(end);
        demand.setUnitPrice(new BigDecimal(price));
        demand.setRequirements(requirements);
        demand.setContactPhone(owner.getPhone());
        demand.setStatus(status);
        demand.setExpireAt(expireAt);
        demand.setCreatedAt(LocalDateTime.now().minusDays(4));
        return demandRepository.save(demand);
    }

    private void dailyLog(BoardingOrder order, LocalDate date, String content) {
        DailyLog dailyLog = new DailyLog();
        dailyLog.setOrderId(order.getId());
        dailyLog.setLogDate(date);
        dailyLog.setFeed(true);
        dailyLog.setWater(true);
        dailyLog.setWalk("DOG".equals(petRepository.findById(order.getPetId()).map(Pet::getSpecies).orElse("")));
        dailyLog.setMedicine(false);
        dailyLog.setMood("GOOD");
        dailyLog.setWeight(petRepository.findById(order.getPetId()).map(Pet::getWeight).orElse(null));
        dailyLog.setContent(content);
        dailyLog.setCreatedAt(date.atTime(20, 30));
        dailyLogRepository.save(dailyLog);
    }

    private void review(BoardingOrder order, User from, User to, int score, String tags, String content) {
        Review review = new Review();
        review.setOrderId(order.getId());
        review.setFromUserId(from.getId());
        review.setToUserId(to.getId());
        review.setScore(score);
        review.setTags(tags);
        review.setContent(content);
        review.setCreatedAt(order.getFinishTime().plusHours(1));
        reviewRepository.save(review);
    }

    private Wallet wallet(User user, String balance, String frozen) {
        Wallet wallet = new Wallet();
        wallet.setUserId(user.getId());
        wallet.setBalance(new BigDecimal(balance));
        wallet.setFrozen(new BigDecimal(frozen));
        return walletRepository.save(wallet);
    }

    private void txn(Long walletId, Long userId, Long orderId, String type, String amount,
                     String balanceAfter, String remark, LocalDateTime time) {
        WalletTxn txn = new WalletTxn();
        txn.setUserId(userId);
        txn.setOrderId(orderId);
        txn.setType(type);
        txn.setAmount(new BigDecimal(amount));
        txn.setBalanceAfter(new BigDecimal(balanceAfter));
        txn.setRemark(remark);
        txn.setCreatedAt(time);
        walletTxnRepository.save(txn);
    }
}

