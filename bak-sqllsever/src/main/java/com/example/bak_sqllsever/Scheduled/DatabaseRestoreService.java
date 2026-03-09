//package com.example.bak_sqllsever.Scheduled;
//
//import jakarta.annotation.PostConstruct;
//import org.springframework.jdbc.core.JdbcTemplate;
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Service;
//
//import java.io.File;
//import java.time.LocalDateTime;
//import java.util.concurrent.atomic.AtomicBoolean;
//
//@Service
//public class DatabaseRestoreService {
//
//    private final JdbcTemplate jdbcTemplate;
//
//    public DatabaseRestoreService(JdbcTemplate jdbcTemplate) {
//        this.jdbcTemplate = jdbcTemplate;
//    }
//
//    private static final String BACKUP_PATH = "D:\\backup\\CyberAppGolden_R3_FordThanhHoa.BAK";
//    private static final String DATABASE_NAME = "CyberAppTest";
//    private static final String DATA_FILE = "D:\\SQLData\\CyberAppTest.mdf";
//    private static final String LOG_FILE  = "D:\\SQLData\\CyberAppTest_log.ldf";
//
//    private static final AtomicBoolean RUNNING = new AtomicBoolean(false);
//
//    /* chạy ngay khi start */
//    @PostConstruct
//    public void runOnStartup() {
//        new Thread(this::restore).start();
//    }
//
//    /* chạy mỗi 30 phút */
//    @Scheduled(cron = "0 */30 * * * ?")
//    public void restoreScheduled() {
//        restore();
//    }
//
//    private void restore() {
//
//        if (!RUNNING.compareAndSet(false, true)) {
//            System.out.println("[SKIP] Restore đang chạy");
//            return;
//        }
//
//        try {
//            File bak = new File(BACKUP_PATH);
//            if (!bak.exists()) {
//                System.err.println("[ERROR] Không tìm thấy file BAK");
//                return;
//            }
//
//            System.out.println("[START] Restore lúc " + LocalDateTime.now());
//
//            jdbcTemplate.execute(
//                    "IF EXISTS (SELECT 1 FROM sys.databases WHERE name = N'" + DATABASE_NAME + "') " +
//                            "BEGIN " +
//                            " ALTER DATABASE [" + DATABASE_NAME + "] SET SINGLE_USER WITH ROLLBACK IMMEDIATE; " +
//                            " DROP DATABASE [" + DATABASE_NAME + "]; " +
//                            "END"
//            );
//
//            jdbcTemplate.execute(
//                    "RESTORE DATABASE [" + DATABASE_NAME + "] " +
//                            "FROM DISK = N'" + BACKUP_PATH + "' " +
//                            "WITH MOVE 'CyberAppGolden' TO N'" + DATA_FILE + "', " +
//                            "MOVE 'CyberAppGolden_log' TO N'" + LOG_FILE + "', " +
//                            "REPLACE"
//            );
//
//            System.out.println("[SUCCESS] Restore xong " + LocalDateTime.now());
//
//        } catch (Exception e) {
//            System.err.println("[FAILED] Restore lỗi: " + e.getMessage());
//            e.printStackTrace();
//        } finally {
//            RUNNING.set(false);
//        }
//    }
//}






package com.example.bak_sqllsever.Scheduled;

import jakarta.annotation.PostConstruct;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.File;
import java.time.LocalDateTime;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class DatabaseRestoreService {

    private final JdbcTemplate jdbcTemplate;

    public DatabaseRestoreService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final String BACKUP_PATH = "D:\\backup\\CyberAppGolden_R3_FordThanhHoa.BAK";
    private static final String DATABASE_NAME = "CyberAppTest";
    private static final String DATA_FILE = "D:\\SQLData\\CyberAppTest.mdf";
    private static final String LOG_FILE  = "D:\\SQLData\\CyberAppTest_log.ldf";

    private static final AtomicBoolean RUNNING = new AtomicBoolean(false);

    @PostConstruct
    public void runOnStartup() {
        new Thread(this::restore).start();
    }

    @Scheduled(fixedDelay = 9000000)
    public void restoreScheduled() {
        restore();
    }

    private void restore() {
        if (!RUNNING.compareAndSet(false, true)) {
            System.out.println("[SKIP] Restore đang chạy...");
            return;
        }

        try {
            File bak = new File(BACKUP_PATH);
            if (!bak.exists()) {
                System.err.println("[ERROR] Không tìm thấy file BAK");
                return;
            }

            System.out.println("[1/4] Đang ngắt kết nối cũ...");
            jdbcTemplate.execute(
                    "IF EXISTS (SELECT 1 FROM sys.databases WHERE name = N'" + DATABASE_NAME + "') " +
                            "BEGIN " +
                            "  ALTER DATABASE [" + DATABASE_NAME + "] SET SINGLE_USER WITH ROLLBACK IMMEDIATE; " +
                            "  DROP DATABASE [" + DATABASE_NAME + "]; " +
                            "END"
            );

            System.out.println("[2/4] Đang giải file BAK (RESTORE)...");
            jdbcTemplate.execute(
                    "RESTORE DATABASE [" + DATABASE_NAME + "] " +
                            "FROM DISK = N'" + BACKUP_PATH + "' " +
                            "WITH MOVE 'CyberAppGolden' TO N'" + DATA_FILE + "', " +
                            "MOVE 'CyberAppGolden_log' TO N'" + LOG_FILE + "', " +
                            "REPLACE"
            );

            // PHẢI GIẢI XONG MỚI CHẠY ĐOẠN DƯỚI NÀY
            System.out.println("[3/4] Giải xong! Đang tối ưu chỉ mục (Update Stats)...");

            // Đưa về MULTI_USER trước để đảm bảo DB hoạt động bình thường
            jdbcTemplate.execute("ALTER DATABASE [" + DATABASE_NAME + "] SET MULTI_USER;");

            // Cập nhật thống kê để SQL chọn đúng đường đi nhanh nhất
            jdbcTemplate.execute("USE [" + DATABASE_NAME + "]; EXEC sp_updatestats;");

            System.out.println("[4/4] Đang nạp dữ liệu lên RAM (Warm-up Cache)...");
            // Danh sách các bảng hay dùng trong báo cáo của bạn
            String[] warmUpTables = {"PHTD", "PHHDX", "DMHS", "DMBP", "CT70KH", "CTPPK"};
            for (String table : warmUpTables) {
                try {
                    // Truy vấn mồi 100 dòng để SQL đẩy dữ liệu từ ổ đĩa lên RAM
                    jdbcTemplate.execute("SELECT TOP 100 * FROM [" + DATABASE_NAME + "].dbo." + table);
                } catch (Exception e) {
                    // Bỏ qua nếu bảng không tồn tại hoặc lỗi nhẹ
                }
            }

            System.out.println("[SUCCESS] Toàn bộ quy trình hoàn tất lúc: " + LocalDateTime.now());

        } catch (Exception e) {
            System.err.println("[FAILED] Restore hoặc Tối ưu lỗi: " + e.getMessage());
            e.printStackTrace();
        } finally {
            RUNNING.set(false);
        }
    }
}