package com.example.jobconnect.data;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import com.example.jobconnect.models.AppliedJobModel;
import com.example.jobconnect.models.ApplicantModel;
import com.example.jobconnect.models.CompanyModel;
import com.example.jobconnect.models.JobModel;
import com.example.jobconnect.models.NotificationModel;
import com.example.jobconnect.models.SavedCompanyModel;
import com.example.jobconnect.models.SavedJobModel;
import com.example.jobconnect.models.UserModel;

import java.util.concurrent.TimeUnit;

@Database(
        entities = {
                CompanyModel.class,
                JobModel.class,
                ApplicantModel.class,
                UserModel.class,
                AppliedJobModel.class,
                SavedJobModel.class,
                SavedCompanyModel.class,
                NotificationModel.class

        },
        version = 1,
        exportSchema = false
)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instance;

    public abstract CompanyDao companyDao();
    public abstract JobDao jobDao();
    public abstract ApplicantDao applicantDao();
    public abstract UserDao userDao();
    public abstract AppliedJobDao appliedJobDao();
    public abstract SavedJobDao savedJobDao();
    public abstract SavedCompanyDao savedCompanyDao();
    public abstract NotificationDao notificationDao();


    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "jobconnect_db"
                    )
                    .allowMainThreadQueries()
                    .fallbackToDestructiveMigration() // vẫn để để dễ dev; production thì remove/handle migration
                    .build();

            seedInitialData(instance);
        }
        return instance;
    }

    // sample resource URIs (drawable resource format) - dùng trong seed data
    private static final String LOGO_FPT     = "android.resource://com.example.jobconnect/drawable/logo_fpt";
    private static final String LOGO_VIETTEL = "android.resource://com.example.jobconnect/drawable/logo_viettel";
    private static final String LOGO_TCB     = "android.resource://com.example.jobconnect/drawable/logo_tcb";

    /**
     * Seed dữ liệu mẫu: users, companies, jobs, employers...
     * Dữ liệu job có description, requirements, benefits chi tiết, tags, postedDate
     */
    private static void seedInitialData(AppDatabase db) {

        // -----------------------
        // 1) ADMIN (nếu chưa có)
        // -----------------------
        if (db.userDao().getUserByEmail("admin@gmail.com") == null) {
            db.userDao().insert(
                    new UserModel(
                            "Admin",
                            "admin@gmail.com",
                            "Abc123@",
                            "0900000000",
                            "admin",
                            "Nam",
                            "Hà Nội",
                            null
                    )
            );
        }

        // -----------------------
        // 2) COMPANIES
        // -----------------------
        if (db.companyDao().getAll().isEmpty()) {

            CompanyModel fpt = new CompanyModel(
                    "FPT Software",
                    "Công nghệ thông tin",
                    "4325456765",
                    "Hà Nội",
                    "02873002222",
                    "hr@fpt.com",
                    "Công ty phần mềm hàng đầu Việt Nam, cung cấp dịch vụ tư vấn, phát triển phần mềm và giải pháp công nghệ cho doanh nghiệp trong nước và quốc tế.",
                    "Gia công phần mềm; giải pháp doanh nghiệp; nghiên cứu AI & Cloud",
                    LOGO_FPT
            );

            CompanyModel viettel = new CompanyModel(
                    "Viettel Group",
                    "Viễn thông - Công nghệ",
                    "654663543543",
                    "Hà Nội",
                    "18008098",
                    "tuyendung@viettel.com",
                    "Tập đoàn đa ngành hoạt động trong lĩnh vực viễn thông, công nghệ thông tin và quốc phòng - cung cấp dịch vụ kết nối, giải pháp hạ tầng và dịch vụ số.",
                    "Viễn thông; an ninh mạng; giải pháp số",
                    LOGO_VIETTEL
            );

            CompanyModel tcb = new CompanyModel(
                    "Techcombank",
                    "Tài chính - Ngân hàng",
                    "24324324324",
                    "Hà Nội",
                    "1800588822",
                    "hr@techcombank.com",
                    "Ngân hàng thương mại cung cấp dịch vụ ngân hàng bán lẻ và doanh nghiệp, tập trung vào số hóa sản phẩm tài chính và trải nghiệm khách hàng.",
                    "Ngân hàng; Tài chính; Dịch vụ khách hàng",
                    LOGO_TCB
            );

            // insert và lấy id
            long fptId = db.companyDao().insert(fpt);
            long viettelId = db.companyDao().insert(viettel);
            long tcbId = db.companyDao().insert(tcb);

            // -----------------------
            // 3) EMPLOYERS (user role = employer)
            // -----------------------
            if (db.userDao().getUserByEmail("fpt@gmail.com") == null) {
                db.userDao().insert(
                        new UserModel(
                                "HR FPT",
                                "fpt@gmail.com",
                                "Abc123@",
                                "0900000001",
                                "employer",
                                "Nữ",
                                "Hà Nội",
                                (int) fptId
                        )
                );
            }

            if (db.userDao().getUserByEmail("viettel@gmail.com") == null) {
                db.userDao().insert(
                        new UserModel(
                                "HR Viettel",
                                "viettel@gmail.com",
                                "Abc123@",
                                "0900000002",
                                "employer",
                                "Nam",
                                "Hà Nội",
                                (int) viettelId
                        )
                );
            }

            if (db.userDao().getUserByEmail("tcb@gmail.com") == null) {
                db.userDao().insert(
                        new UserModel(
                                "HR TCB",
                                "tcb@gmail.com",
                                "Abc123@",
                                "0900000003",
                                "employer",
                                "Nữ",
                                "Hà Nội",
                                (int) tcbId
                        )
                );
            }

            // -----------------------
            // 4) JOBS MẪU (mô tả dài, requirements, benefits, tags, postedDate)
            // -----------------------
            // now timestamp
            long now = System.currentTimeMillis();

            // Job 1 - FPT (posted 2 ngày trước)
            db.jobDao().insert(new JobModel(
                    (int) fptId,
                    "Lập trình viên Java (Backend)",
                    "FPT Software",
                    "20 - 25 triệu",
                    "Hà Nội",
                    "Full-time",
                    // description (chi tiết)
                    "Tham gia phát triển nền tảng backend cho hệ thống quản lý doanh nghiệp, xây dựng API RESTful, tối ưu truy vấn, tích hợp với microservices và các hệ thống bên ngoài. Làm việc theo mô hình Agile, phối hợp với team product và QA để đảm bảo chất lượng.",
                    // requirements
                    "• Tối thiểu 2 năm kinh nghiệm Java (Core, Collections, Streams).\n" +
                            "• Thành thạo Spring Boot, Spring MVC, Spring Data JPA.\n" +
                            "• Có kinh nghiệm với RESTful API, JWT, xử lý bất đồng bộ.\n" +
                            "• Kiến thức về cơ sở dữ liệu quan hệ (MySQL/Postgres), tối ưu query.\n" +
                            "• Hiểu biết kiến trúc microservices là một lợi thế.",
                    // benefits
                    "• Lương cạnh tranh, thưởng dự án.\n" +
                            "• Chế độ bảo hiểm và chăm sóc sức khỏe theo quy định.\n" +
                            "• Đào tạo chuyên môn, du lịch hàng năm, hỗ trợ trang thiết bị làm việc.",
                    // hrPhone
                    "02873002222",
                    // postedDate (2 days ago)
                    now - TimeUnit.DAYS.toMillis(2),
                    // tags
                    "Java,Spring Boot,Backend"
            ));

            // Job 2 - Viettel (posted 7 ngày trước)
            db.jobDao().insert(new JobModel(
                    (int) viettelId,
                    "Tester Manual - Viettel",
                    "Viettel Group",
                    "12 - 18 triệu",
                    "Hà Nội",
                    "Full-time",
                    "Thực hiện kiểm thử chức năng, viết test case, phối hợp với team QA và Dev để đảm bảo chất lượng phần mềm. Báo cáo bug, theo dõi lifecycle của defect và tham gia review các yêu cầu.",
                    "• Không cần kinh nghiệm hoặc 1+ năm cho vị trí Junior.\n" +
                            "• Kỹ năng viết test case, hiểu các khái niệm QA cơ bản.\n" +
                            "• Cẩn thận, có trách nhiệm, kỹ năng giao tiếp tốt.",
                    "• Môi trường lớn, nhiều cơ hội thăng tiến.\n" +
                            "• Hưởng đầy đủ BHXH, BHYT; đào tạo nội bộ.\n" +
                            "• Các chế độ chăm sóc nhân viên, thưởng KPI.",
                    "18008098",
                    now - TimeUnit.DAYS.toMillis(7),
                    "Testing,Manual,QA"
            ));

            // Job 3 - Techcombank (posted 30 ngày trước)
            db.jobDao().insert(new JobModel(
                    (int) tcbId,
                    "Front-end Engineer (ReactJS)",
                    "Techcombank",
                    "25 - 35 triệu",
                    "Hồ Chí Minh",
                    "Full-time",
                    "Phát triển giao diện khách hàng cho hệ thống ngân hàng số. Sử dụng React, TypeScript, tối ưu performance, đảm bảo trải nghiệm người dùng và tuân thủ UI/UX designs.",
                    "• 2+ năm kinh nghiệm React/TypeScript.\n" +
                            "• Thành thạo state management (Redux / Zustand) và tools build.\n" +
                            "• Có kinh nghiệm tối ưu hiệu năng và viết unit test cho UI.",
                    "• Lương thưởng cạnh tranh, khoá đào tạo nội bộ.\n" +
                            "• Chế độ chăm sóc sức khỏe, phụ cấp, môi trường chuyên nghiệp.",
                    "1800588822",
                    now - TimeUnit.DAYS.toMillis(30),
                    "ReactJS,Frontend,TypeScript"
            ));

            // Job 4 - FPT (posted today)
            db.jobDao().insert(new JobModel(
                    (int) fptId,
                    "Kỹ sư DevOps / Cloud",
                    "FPT Software",
                    "30 - 45 triệu",
                    "Hà Nội",
                    "Full-time",
                    "Xây dựng và tối ưu hệ thống CI/CD, quản trị hạ tầng cloud (AWS/GCP/Azure), tự động hoá vận hành và triển khai dịch vụ dạng container (Docker, Kubernetes).",
                    "• Có kinh nghiệm với Docker, Kubernetes, Helm.\n" +
                            "• Biết IaC tools: Terraform / CloudFormation.\n" +
                            "• Hiểu CI/CD bằng Jenkins / GitHub Actions / GitLab CI.",
                    "• Cơ hội làm việc với dự án quy mô quốc tế.\n" +
                            "• Đào tạo kỹ thuật chuyên sâu, hỗ trợ chứng chỉ cloud.",
                    "02873002222",
                    now,
                    "DevOps,AWS,Kubernetes"
            ));

            // (Bạn có thể thêm nhiều job mẫu khác ở đây nếu cần)
        }

        // -----------------------
        // 5) USER THƯỜNG (demo)
        // -----------------------
        if (db.userDao().getUserByEmail("user@gmail.com") == null) {
            db.userDao().insert(
                    new UserModel(
                            "Ứng viên Demo",
                            "user@gmail.com",
                            "Abc123@",
                            "0901112233",
                            "user",
                            "Nam",
                            "Đà Nẵng",
                            null
                    )
            );
        }
    }
}
