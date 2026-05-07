package prv.lili.test;

import prv.lili.config.Config;
import prv.lili.service.EmailSender;

import java.time.LocalDate;

/**
 * 邮件发送测试类
 * 用于测试邮件发送功能是否正常
 */
public class EmailTest {
    
    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("   邮件发送功能测试");
        System.out.println("========================================");
        
        // 测试1：发送提前3天提醒
        System.out.println("\n测试1：发送提前3天提醒邮件...");
        LocalDate testDate = LocalDate.now().plusDays(3);
        EmailSender.sendReminderEmail("测试用户", testDate, Config.REMINDER_DAYS_BEFORE_3);
        
        // 等待2秒
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        // 测试2：发送提前1天提醒
        System.out.println("\n测试2：发送提前1天提醒邮件...");
        testDate = LocalDate.now().plusDays(1);
        EmailSender.sendReminderEmail("测试用户", testDate, Config.REMINDER_DAYS_BEFORE_1);
        
        // 等待2秒
        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        
        // 测试3：发送当天提醒
        System.out.println("\n测试3：发送生日当天提醒邮件...");
        testDate = LocalDate.now();
        EmailSender.sendReminderEmail("测试用户", testDate, Config.REMINDER_DAYS_BEFORE_0);
        
        System.out.println("\n========================================");
        System.out.println("   邮件发送测试完成");
        System.out.println("   请检查邮箱：" + Config.getToEmail());
        System.out.println("========================================");
    }
}
