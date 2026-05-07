package prv.lili.config;

import java.io.*;
import java.time.LocalTime;
import java.util.Properties;

/**
 * 应用程序配置类
 * 集中管理所有常量和配置项，从外部配置文件读取敏感信息
 */
public class Config {
    
    // 配置文件路径（与 JAR 包同目录）
    private static final String CONFIG_FILE = "config.properties";
    
    // 邮件配置（从文件读取）
    private static String SMTP_HOST;
    private static int SMTP_PORT;
    private static String FROM_EMAIL;
    private static String TO_EMAIL;
    private static String AUTH_CODE;
    
    // 提醒配置
    public static final LocalTime REMINDER_TIME = LocalTime.of(8, 0, 0);
    public static final int REMINDER_DAYS_BEFORE_3 = 3;
    public static final int REMINDER_DAYS_BEFORE_1 = 1;
    public static final int REMINDER_DAYS_BEFORE_0 = 0;
    public static final int[] REMINDER_DAYS = {REMINDER_DAYS_BEFORE_3, REMINDER_DAYS_BEFORE_1, REMINDER_DAYS_BEFORE_0};
    
    // 文件配置
    public static final String DEFAULT_BIRTHDAY_FILE = "birthdays.txt";
    
    // 邮件主题配置
    public static final String EMAIL_SUBJECT_3_DAYS = "🎂 生日提醒 - %s的生日还有3天";
    public static final String EMAIL_SUBJECT_1_DAY = "🎂 生日提醒 - %s的生日明天就到了";
    public static final String EMAIL_SUBJECT_TODAY = "🎉 生日快乐 - %s的生日今天到了";
    
    // 提醒类型描述
    public static final String REMINDER_TYPE_3_DAYS = "提前3天提醒";
    public static final String REMINDER_TYPE_1_DAY = "提前1天提醒";
    public static final String REMINDER_TYPE_TODAY = "生日当天提醒";
    
    // 邮件模板配置
    public static final String EMAIL_TITLE_3_DAYS = "提前提醒";
    public static final String EMAIL_TITLE_1_DAY = "温馨提醒";
    public static final String EMAIL_TITLE_TODAY = "生日祝福";
    public static final String EMAIL_MESSAGE_3_DAYS = "还有3天就要到生日啦！";
    public static final String EMAIL_MESSAGE_1_DAY = "明天就是生日了，记得准备哦！";
    public static final String EMAIL_MESSAGE_TODAY = "今天是生日，祝生日快乐！";
    public static final String EMAIL_EMOJI_3_DAYS = "📅";
    public static final String EMAIL_EMOJI_1_DAY = "⏰";
    public static final String EMAIL_EMOJI_TODAY = "🎉";
    
    // 日期格式配置
    public static final String DATE_FORMAT_SOLAR = "公历%d年%d月%d日";
    public static final String DATE_FORMAT_LUNAR_FULL = "农历%d年%d月%d日";
    public static final String DATE_FORMAT_LUNAR_SIMPLE = "农历%d月%d日";
    
    // 静态初始化块：加载配置文件
    static {
        loadConfig();
    }
    
    /**
     * 从外部配置文件加载敏感信息
     */
    private static void loadConfig() {
        Properties props = new Properties();
        
        // 尝试从多个位置加载配置文件
        String[] configPaths = {
            CONFIG_FILE,                                          // 当前目录
            System.getProperty("user.dir") + "/" + CONFIG_FILE,  // 工作目录
            "/app/" + CONFIG_FILE                                 // Docker 容器内
        };
        
        for (String configPath : configPaths) {
            try (InputStream input = new FileInputStream(configPath)) {
                props.load(input);
                SMTP_HOST = props.getProperty("smtp.host", "smtp.qq.com");
                SMTP_PORT = Integer.parseInt(props.getProperty("smtp.port", "465"));
                FROM_EMAIL = props.getProperty("from.email", "");
                TO_EMAIL = props.getProperty("to.email", "");
                AUTH_CODE = props.getProperty("auth.code", "");
                
                System.out.println("已加载配置文件: " + configPath);
                return;
            } catch (Exception e) {
                // 配置文件不存在，继续尝试下一个位置
            }
        }
        
        // 所有位置都无法找到配置文件
        System.err.println("警告: 未找到配置文件 " + CONFIG_FILE + "，请确保配置文件存在！");
        SMTP_HOST = "smtp.qq.com";
        SMTP_PORT = 465;
        FROM_EMAIL = "";
        TO_EMAIL = "";
        AUTH_CODE = "";
    }
    
    // ==================== Getter 方法 ====================
    
    public static String getSmtpHost() {
        return SMTP_HOST;
    }
    
    public static int getSmtpPort() {
        return SMTP_PORT;
    }
    
    public static String getFromEmail() {
        return FROM_EMAIL;
    }
    
    public static String getToEmail() {
        return TO_EMAIL;
    }
    
    public static String getAuthCode() {
        return AUTH_CODE;
    }
    
    // ==================== 私有构造函数，防止实例化 ====================
    
    private Config() {
        throw new UnsupportedOperationException("配置类不能实例化");
    }
}
