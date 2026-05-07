package prv.lili.test;

import prv.lili.config.Config;
import prv.lili.service.EmailSender;
import prv.lili.util.LunarConverter;

import java.time.LocalDate;

/**
 * 生日提醒测试类
 * 用于测试公历和农历两种生日提醒功能
 * 使用方法：java -cp target/birthday-1.0-SNAPSHOT.jar prv.lili.test.BirthdayTest
 */
public class BirthdayTest {
    
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("   生日提醒功能测试");
        System.out.println("========================================");
        
        LocalDate today = LocalDate.now();
        int currentYear = today.getYear();
        
        System.out.println("\n当前日期: " + today);
        System.out.println("当前年份: " + currentYear);
        
        // 测试1：公历生日
        System.out.println("\n----------------------------------------");
        System.out.println("测试1：公历生日提醒");
        System.out.println("----------------------------------------");
        testSolarBirthday(today);
        
        // 等待5秒
        waitSeconds(5);
        
        // 测试2：农历生日
        System.out.println("\n----------------------------------------");
        System.out.println("测试2：农历生日提醒");
        System.out.println("----------------------------------------");
        testLunarBirthday(currentYear);
        
        System.out.println("\n========================================");
        System.out.println("   所有测试完成");
        System.out.println("   请检查邮箱：" + Config.getToEmail());
        System.out.println("   应该收到2封测试邮件（公历和农历各一封）");
        System.out.println("========================================");
    }
    
    /**
     * 测试公历生日提醒
     */
    private static void testSolarBirthday(LocalDate today) {
        String name = "测试用户-公历";
        int month = today.getMonthValue();
        int day = today.getDayOfMonth();
        
        System.out.println("创建公历测试生日：");
        System.out.println("  姓名: " + name);
        System.out.println("  公历日期: " + month + "月" + day + "日");
        System.out.println("  提醒类型: 生日当天提醒");
        
        waitSeconds(3);
        
        System.out.println("正在发送公历生日提醒邮件...");
        EmailSender.sendReminderEmail(name, today, Config.REMINDER_DAYS_BEFORE_0);
        System.out.println("✓ 公历生日提醒邮件已发送");
    }
    
    /**
     * 测试农历生日提醒
     */
    private static void testLunarBirthday(int solarYear) {
        // 获取今天的公历日期
        LocalDate today = LocalDate.now();
        
        // 将今天的公历日期转换为农历，获取正确的农历年份
        int[] lunarInfo = LunarConverter.solarToLunar(today);
        
        if (lunarInfo == null) {
            System.err.println("✗ 无法获取今天的农历日期，使用默认农历日期进行测试");
            // 如果转换失败，使用一个固定的农历日期（2025年12月27日）
            int lunarYear = 2025;
            int lunarMonth = 12;
            int lunarDay = 27;
            
            System.out.println("创建农历测试生日：");
            System.out.println("  姓名: 测试用户-农历");
            System.out.println("  农历日期: " + lunarYear + "年" + lunarMonth + "月" + lunarDay + "日");
            
            // 将农历转换为公历
            LocalDate solarDate = LunarConverter.lunarToSolar(lunarYear, lunarMonth, lunarDay);
            
            if (solarDate == null) {
                System.err.println("✗ 农历转换失败，无法测试农历生日提醒");
                return;
            }
            
            System.out.println("  对应公历日期: " + solarDate);
            System.out.println("  提醒类型: 生日当天提醒");
            
            waitSeconds(3);
            
            System.out.println("正在发送农历生日提醒邮件...");
            EmailSender.sendReminderEmail("测试用户-农历", solarDate, Config.REMINDER_DAYS_BEFORE_0);
            System.out.println("✓ 农历生日提醒邮件已发送");
            return;
        }
        
        // 使用今天的农历日期进行测试
        int lunarYear = lunarInfo[0];
        int lunarMonth = lunarInfo[1];
        int lunarDay = lunarInfo[2];
        
        System.out.println("创建农历测试生日：");
        System.out.println("  姓名: 测试用户-农历");
        System.out.println("  今天公历日期: " + today);
        System.out.println("  今天农历日期: " + lunarYear + "年" + lunarMonth + "月" + lunarDay + "日");
        
        // 将农历日期转换回公历（应该得到今天的日期）
        LocalDate solarDate = LunarConverter.lunarToSolar(lunarYear, lunarMonth, lunarDay);
        
        if (solarDate == null) {
            System.err.println("✗ 农历转换失败，无法测试农历生日提醒");
            return;
        }
        
        System.out.println("  农历转回公历: " + solarDate);
        System.out.println("  提醒类型: 生日当天提醒");
        
        waitSeconds(3);
        
        System.out.println("正在发送农历生日提醒邮件...");
        EmailSender.sendReminderEmail("测试用户-农历", solarDate, Config.REMINDER_DAYS_BEFORE_0);
        System.out.println("✓ 农历生日提醒邮件已发送");
    }
    
    /**
     * 等待指定秒数
     */
    private static void waitSeconds(int seconds) {
        System.out.println("\n等待 " + seconds + " 秒...");
        for (int i = seconds; i > 0; i--) {
            System.out.print("  " + i + "... ");
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        System.out.println();
    }
}
