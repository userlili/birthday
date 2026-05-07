package prv.lili;

import prv.lili.config.Config;
import prv.lili.model.Birthday;
import prv.lili.service.BirthdayReader;
import prv.lili.service.ReminderChecker;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 生日提醒程序主类
 * 功能：
 * 1. 读取生日配置文件
 * 2. 每天早上8点检查并发送生日提醒邮件
 * 3. 支持公历和农历生日
 */
public class Main {
    
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("   生日提醒程序启动");
        System.out.println("========================================");
        
        // 检查是否为测试模式
        if (args.length > 0 && "--test".equals(args[0])) {
            runTestMode(args);
            return;
        }
        
        // 获取配置文件路径（支持通过参数指定）
        // 声明为final以便在lambda表达式中使用
        final String birthdayFile;
        if (args.length > 0) {
            birthdayFile = args[0];
        } else {
            birthdayFile = Config.DEFAULT_BIRTHDAY_FILE;
        }
        
        // 检查文件是否存在
        File file = new File(birthdayFile);
        if (!file.exists()) {
            System.err.println("错误：配置文件不存在: " + birthdayFile);
            System.err.println("请确保文件存在，格式：姓名 公历/农历 月.日");
            System.exit(1);
        }
        
        // 读取生日数据
        List<Birthday> birthdays;
        try {
            birthdays = BirthdayReader.readBirthdays(birthdayFile);
            System.out.println("成功读取 " + birthdays.size() + " 条生日记录");
            for (Birthday birthday : birthdays) {
                System.out.println("  - " + birthday);
            }
        } catch (IOException e) {
            System.err.println("读取配置文件失败: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
            return;
        }
        
        if (birthdays.isEmpty()) {
            System.err.println("警告：没有找到有效的生日记录");
            System.exit(1);
        }
        
        // 创建定时任务调度器
        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        
        // 计算首次执行延迟（到下一个提醒时间）
        long initialDelay = ReminderChecker.calculateDelayToNext8AM();
        long delayHours = initialDelay / (1000 * 60 * 60);
        long delayMinutes = (initialDelay % (1000 * 60 * 60)) / (1000 * 60);
        System.out.println("首次执行将在 " + delayHours + " 小时 " + delayMinutes + " 分钟后（" + Config.REMINDER_TIME + "）");
        
        // 创建定时任务：每天执行一次
        Runnable task = () -> {
            try {
                // 重新读取配置文件（支持动态更新）
                List<Birthday> currentBirthdays = BirthdayReader.readBirthdays(birthdayFile);
                ReminderChecker.checkAndSendReminders(currentBirthdays);
            } catch (IOException e) {
                System.err.println("读取配置文件失败: " + e.getMessage());
            } catch (Exception e) {
                System.err.println("执行提醒检查时出错: " + e.getMessage());
                e.printStackTrace();
            }
        };
        
        // 安排定时任务：首次延迟后，每24小时执行一次
        scheduler.scheduleAtFixedRate(task, initialDelay, 24 * 60 * 60 * 1000, TimeUnit.MILLISECONDS);
        
        System.out.println("定时任务已启动，程序将持续运行...");
        System.out.println("按 Ctrl+C 可停止程序");
        
        // 添加关闭钩子，优雅关闭
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\n正在关闭程序...");
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(10, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
            }
            System.out.println("程序已关闭");
        }));
        
        // 保持主线程运行
        try {
            Thread.sleep(Long.MAX_VALUE);
        } catch (InterruptedException e) {
            System.out.println("主线程被中断");
        }
    }
    
    /**
     * 测试模式：立即执行一次提醒检查并发送邮件
     * 使用方法：java -jar birthday-1.0-SNAPSHOT.jar --test [birthdays.txt]
     */
    private static void runTestMode(String[] args) {
        System.out.println("【测试模式】");
        System.out.println("将立即执行一次提醒检查并发送邮件");
        System.out.println("========================================");
        
        String birthdayFile = Config.DEFAULT_BIRTHDAY_FILE;
        if (args.length > 1) {
            birthdayFile = args[1];
        }
        
        // 检查文件是否存在
        File file = new File(birthdayFile);
        if (!file.exists()) {
            System.err.println("错误：配置文件不存在: " + birthdayFile);
            System.exit(1);
        }
        
        // 读取生日数据
        List<Birthday> birthdays;
        try {
            birthdays = BirthdayReader.readBirthdays(birthdayFile);
            System.out.println("成功读取 " + birthdays.size() + " 条生日记录");
            for (Birthday birthday : birthdays) {
                System.out.println("  - " + birthday);
            }
        } catch (IOException e) {
            System.err.println("读取配置文件失败: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
            return;
        }
        
        if (birthdays.isEmpty()) {
            System.err.println("警告：没有找到有效的生日记录");
            System.exit(1);
        }
        
        System.out.println("\n开始检查并发送提醒...");
        System.out.println("当前日期: " + java.time.LocalDate.now());
        
        // 立即执行一次提醒检查
        ReminderChecker.checkAndSendReminders(birthdays);
        
        System.out.println("\n========================================");
        System.out.println("   测试完成");
        System.out.println("   请检查邮箱：" + Config.getToEmail());
        System.out.println("========================================");
    }
}
