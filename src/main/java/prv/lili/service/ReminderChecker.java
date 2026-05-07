package prv.lili.service;

import prv.lili.config.Config;
import prv.lili.model.Birthday;
import prv.lili.util.LunarConverter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

/**
 * 提醒检查器
 * 检查是否有需要发送提醒的生日，并在合适的时候触发邮件发送
 */
public class ReminderChecker {
    
    /**
     * 检查并发送生日提醒
     * 在生日前3天、前1天和当天发送提醒
     * @param birthdays 生日列表
     */
    public static void checkAndSendReminders(List<Birthday> birthdays) {
        LocalDate today = LocalDate.now();
        
        System.out.println("开始检查生日提醒，当前日期: " + today);
        
        for (Birthday birthday : birthdays) {
            try {
                // 获取对应的公历日期
                // 对于农历生日，会使用当前日期对应的农历年份来计算
                LocalDate solarDate = LunarConverter.getSolarDateForToday(birthday, today);
                
                if (solarDate == null) {
                    System.err.println("无法计算生日日期: " + birthday);
                    continue;
                }
                
                // 计算提醒日期：前3天、前1天、当天（使用配置类中的常量）
                LocalDate reminderDate3 = solarDate.minusDays(Config.REMINDER_DAYS_BEFORE_3);
                LocalDate reminderDate1 = solarDate.minusDays(Config.REMINDER_DAYS_BEFORE_1);
                LocalDate reminderDate0 = solarDate;
                
                // 检查是否需要发送提醒
                if (today.equals(reminderDate3)) {
                    System.out.println("发送提前3天提醒: " + birthday.getName());
                    EmailSender.sendReminderEmail(birthday.getName(), solarDate, Config.REMINDER_DAYS_BEFORE_3, birthday.isLunar(), birthday);
                } else if (today.equals(reminderDate1)) {
                    System.out.println("发送提前1天提醒: " + birthday.getName());
                    EmailSender.sendReminderEmail(birthday.getName(), solarDate, Config.REMINDER_DAYS_BEFORE_1, birthday.isLunar(), birthday);
                } else if (today.equals(reminderDate0)) {
                    System.out.println("发送生日当天提醒: " + birthday.getName());
                    EmailSender.sendReminderEmail(birthday.getName(), solarDate, Config.REMINDER_DAYS_BEFORE_0, birthday.isLunar(), birthday);
                }
                
            } catch (Exception e) {
                System.err.println("处理生日提醒时出错: " + birthday + ", 错误: " + e.getMessage());
                e.printStackTrace();
            }
        }
        
        System.out.println("生日提醒检查完成");
    }
    
    /**
     * 计算距离下一个提醒时间的延迟时间（毫秒）
     * @return 延迟时间（毫秒）
     */
    public static long calculateDelayToNext8AM() {
        LocalDateTime now = LocalDateTime.now();
        LocalTime targetTime = Config.REMINDER_TIME;
        
        LocalDateTime nextTime = now.toLocalDate().atTime(targetTime);
        
        // 如果今天提醒时间已过，则设置为明天
        if (now.isAfter(nextTime)) {
            nextTime = nextTime.plusDays(1);
        }
        
        // 计算延迟时间（毫秒）
        long delayMillis = java.time.Duration.between(now, nextTime).toMillis();
        return delayMillis;
    }
}
