package com.subjectprojection.library.bootstrap;

import com.subjectprojection.library.common.AuditActions;
import com.subjectprojection.library.common.IdGenerator;
import com.subjectprojection.library.common.JsonHelper;
import com.subjectprojection.library.entity.AppUser;
import com.subjectprojection.library.entity.AuditLog;
import com.subjectprojection.library.entity.Room;
import com.subjectprojection.library.enums.RoleType;
import com.subjectprojection.library.enums.RoomStatus;
import com.subjectprojection.library.repository.AuditLogRepository;
import com.subjectprojection.library.repository.RoomRepository;
import com.subjectprojection.library.repository.UserRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final RoomRepository roomRepository;
    private final AuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            UserRepository userRepository,
            RoomRepository roomRepository,
            AuditLogRepository auditLogRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.roomRepository = roomRepository;
        this.auditLogRepository = auditLogRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            AppUser reader = new AppUser();
            reader.setId(IdGenerator.create("usr"));
            reader.setUsername("reader1");
            reader.setPasswordHash(passwordEncoder.encode("reader123"));
            reader.setRole(RoleType.reader);
            reader.setCreditScore(AppUser.INITIAL_CREDIT_SCORE);
            reader.setCancelCount(0);
            reader.setTotalCreditDeducted(0);
            reader.setCreatedAt(Instant.now());
            userRepository.save(reader);

            AppUser admin = new AppUser();
            admin.setId(IdGenerator.create("usr"));
            admin.setUsername("admin1");
            admin.setPasswordHash(passwordEncoder.encode("admin123"));
            admin.setRole(RoleType.admin);
            admin.setCreditScore(AppUser.INITIAL_CREDIT_SCORE);
            admin.setCancelCount(0);
            admin.setTotalCreditDeducted(0);
            admin.setCreatedAt(Instant.now());
            userRepository.save(admin);
        }
        initializeUserCreditFields();
        seedDemoReaders();

        seedRooms();
        seedReportAuditLogs();
    }

    private void initializeUserCreditFields() {
        userRepository.findAll().forEach(user -> {
            boolean changed = false;
            if (user.getCreditScore() == null) {
                user.setCreditScore(AppUser.INITIAL_CREDIT_SCORE);
                changed = true;
            }
            if (user.getCancelCount() == null) {
                user.setCancelCount(0);
                changed = true;
            }
            if (user.getTotalCreditDeducted() == null) {
                user.setTotalCreditDeducted(0);
                changed = true;
            }
            if (changed) userRepository.save(user);
        });
    }

    private void seedDemoReaders() {
        List<ReaderSeed> seeds = List.of(
                new ReaderSeed("reader2", AppUser.INITIAL_CREDIT_SCORE, 0, 0),
                new ReaderSeed("reader3", 50, 5, 50),
                new ReaderSeed("reader4", AppUser.INITIAL_CREDIT_SCORE, 0, 0)
        );

        for (ReaderSeed seed : seeds) {
            if (userRepository.findByUsername(seed.username()).isPresent()) {
                continue;
            }
            AppUser reader = new AppUser();
            reader.setId(IdGenerator.create("usr"));
            reader.setUsername(seed.username());
            reader.setPasswordHash(passwordEncoder.encode("reader123"));
            reader.setRole(RoleType.reader);
            reader.setCreditScore(seed.creditScore());
            reader.setCancelCount(seed.cancelCount());
            reader.setTotalCreditDeducted(seed.totalCreditDeducted());
            reader.setCreatedAt(Instant.now());
            userRepository.save(reader);
        }
    }

    private void seedRooms() {
        List<RoomSeed> seeds = List.of(
                // 一层：小型/中型
                new RoomSeed("研讨间 A101", "图书馆一层", 6, RoomStatus.available, Set.of("白板", "无线投屏")),
                new RoomSeed("研讨间 A102", "图书馆一层", 8, RoomStatus.available, Set.of("白板", "显示屏")),
                new RoomSeed("研讨间 A103", "图书馆一层", 10, RoomStatus.available, Set.of("白板", "投影")),
                new RoomSeed("研讨间 A104", "图书馆一层", 12, RoomStatus.maintenance, Set.of("显示屏", "视频会议设备")),

                // 二层：中型为主
                new RoomSeed("研讨间 B201", "图书馆二层", 10, RoomStatus.available, Set.of("白板", "投影")),
                new RoomSeed("研讨间 B202", "图书馆二层", 12, RoomStatus.available, Set.of("显示屏", "无线投屏")),
                new RoomSeed("研讨间 B203", "图书馆二层", 14, RoomStatus.available, Set.of("显示屏", "视频会议设备")),
                new RoomSeed("研讨间 B204", "图书馆二层", 16, RoomStatus.available, Set.of("投影", "视频会议设备")),

                // 三层：大型为主
                new RoomSeed("研讨间 C301", "图书馆三层", 14, RoomStatus.available, Set.of("投影", "音响")),
                new RoomSeed("研讨间 C302", "图书馆三层", 16, RoomStatus.available, Set.of("显示屏", "视频会议设备", "音响")),
                new RoomSeed("研讨间 C303", "图书馆三层", 18, RoomStatus.available, Set.of("投影", "视频会议设备", "电子白板")),
                new RoomSeed("研讨间 C304", "图书馆三层", 20, RoomStatus.maintenance, Set.of("显示屏", "视频会议设备", "电子白板"))
        );

        for (RoomSeed seed : seeds) {
            if (roomRepository.existsByName(seed.name())) {
                continue;
            }
            Room room = new Room();
            room.setId(IdGenerator.create("room"));
            room.setName(seed.name());
            room.setLocation(seed.location());
            room.setCapacity(seed.capacity());
            room.setEquipmentJson(JsonHelper.write(seed.equipment()));
            room.setStatus(seed.status());
            room.setCreatedAt(Instant.now());
            room.setUpdatedAt(Instant.now());
            roomRepository.save(room);
        }
    }

    private void seedReportAuditLogs() {
        AppUser admin = userRepository.findByUsername("admin1").orElse(null);
        if (admin == null) return;

        Set<String> reportActions = Set.of(
                AuditActions.BOOKING_CREATED_BY_ADMIN,
                AuditActions.BOOKING_APPROVED,
                AuditActions.BOOKING_REJECTED,
                AuditActions.BOOKING_CANCELLED_BY_ADMIN
        );

        long distinctDays = auditLogRepository.findAllByOrderByCreatedAtDesc().stream()
                .filter(log -> reportActions.contains(log.getAction()))
                .map(log -> LocalDate.ofInstant(log.getCreatedAt(), ZoneId.systemDefault()))
                .distinct()
                .count();
        if (distinctDays >= 7) return;

        List<String> roomIds = roomRepository.findAll().stream().map(Room::getId).toList();
        if (roomIds.isEmpty()) return;

        Instant now = Instant.now();
        for (int dayOffset = 6; dayOffset >= 0; dayOffset--) {
            Instant dayBase = now.minus(dayOffset, ChronoUnit.DAYS).truncatedTo(ChronoUnit.DAYS);

            seedAuditLog(admin.getId(), AuditActions.BOOKING_CREATED_BY_ADMIN, dayBase.plus(9, ChronoUnit.HOURS),
                    roomIds.get(dayOffset % roomIds.size()));
            seedAuditLog(admin.getId(), AuditActions.BOOKING_APPROVED, dayBase.plus(11, ChronoUnit.HOURS),
                    roomIds.get((dayOffset + 1) % roomIds.size()));
            seedAuditLog(admin.getId(), AuditActions.BOOKING_REJECTED, dayBase.plus(14, ChronoUnit.HOURS),
                    roomIds.get((dayOffset + 2) % roomIds.size()));
            seedAuditLog(admin.getId(), AuditActions.BOOKING_CANCELLED_BY_ADMIN, dayBase.plus(16, ChronoUnit.HOURS),
                    roomIds.get((dayOffset + 3) % roomIds.size()));
        }
    }

    private void seedAuditLog(String adminUserId, String action, Instant createdAt, String roomId) {
        AuditLog log = new AuditLog();
        log.setId(IdGenerator.create("log"));
        log.setAdminUserId(adminUserId);
        log.setAction(action);
        log.setTargetType("booking");
        log.setTargetId(IdGenerator.create("booking_seed"));
        log.setMetadataJson(JsonHelper.write(Map.of("roomId", roomId, "seed", true)));
        log.setCreatedAt(createdAt);
        auditLogRepository.save(log);
    }

    private record RoomSeed(String name, String location, int capacity, RoomStatus status, Set<String> equipment) {
    }

    private record ReaderSeed(String username, int creditScore, int cancelCount, int totalCreditDeducted) {
    }
}
