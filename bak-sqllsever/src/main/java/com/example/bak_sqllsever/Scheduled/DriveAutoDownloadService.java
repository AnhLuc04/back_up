//package com.example.bak_sqllsever.Scheduled;
//
//import org.springframework.scheduling.annotation.Scheduled;
//import org.springframework.stereotype.Component;
//
//import java.io.InputStream;
//import java.net.URL;
//import java.nio.file.Files;
//import java.nio.file.Path;
//import java.nio.file.StandardCopyOption;
//import java.time.LocalDateTime;
//
//@Component
//public class DriveAutoDownloadService {
//
//    private static final String FILE_URL =
//            "https://drive.google.com/uc?export=download&id=10MNe6QX5Sc8AVzBYcxgVXYfVJIfNh4U7";
//
//    private static final String SAVE_PATH =
//            "D:/SQLBackup/backup.bak";
//
//    @Scheduled(fixedRate = 7200000) // 2 tiếng = 7200000 ms
//    public void downloadFile() {
//        try (InputStream in = new URL(FILE_URL).openStream()) {
//
//            Files.copy(in,
//                    Path.of(SAVE_PATH),
//                    StandardCopyOption.REPLACE_EXISTING);
//
//            System.out.println("Downloaded at: " + LocalDateTime.now());
//
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//}