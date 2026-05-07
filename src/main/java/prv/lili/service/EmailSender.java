package prv.lili.service;

import prv.lili.config.Config;
import prv.lili.model.Birthday;
import prv.lili.util.LunarConverter;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.time.LocalDate;
import java.util.Properties;

/**
 * 邮件发送器
 * 使用QQ邮箱SMTP服务发送生日提醒邮件
 */
public class EmailSender {
    
    /**
     * 发送生日提醒邮件（重载方法，用于测试）
     * @param name 姓名
     * @param birthdayDate 生日日期
     * @param daysBefore 提前天数（3表示前3天，1表示前1天，0表示当天）
     */
    public static void sendReminderEmail(String name, LocalDate birthdayDate, int daysBefore) {
        sendReminderEmail(name, birthdayDate, daysBefore, false, null);
    }
    
    /**
     * 发送生日提醒邮件
     * @param name 姓名
     * @param birthdayDate 生日日期（公历）
     * @param daysBefore 提前天数（3表示前3天，1表示前1天，0表示当天）
     * @param isLunar 是否为农历生日
     * @param birthday 生日对象（用于获取原始农历信息）
     */
    public static void sendReminderEmail(String name, LocalDate birthdayDate, int daysBefore, boolean isLunar, Birthday birthday) {
        try {
            // 配置邮件服务器属性（使用配置类中的常量）
            Properties props = new Properties();
            props.put("mail.smtp.host", Config.getSmtpHost());
            props.put("mail.smtp.port", String.valueOf(Config.getSmtpPort()));
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.ssl.enable", "true");
            props.put("mail.smtp.ssl.trust", Config.getSmtpHost());
            // SSL/TLS相关配置，解决Docker容器中的SSL握手问题
            props.put("mail.smtp.ssl.checkserveridentity", "false");
            props.put("mail.smtp.ssl.protocols", "TLSv1.2");
            props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
            props.put("mail.smtp.socketFactory.port", String.valueOf(Config.getSmtpPort()));
            props.put("mail.smtp.socketFactory.fallback", "false");
            // 连接超时设置
            props.put("mail.smtp.connectiontimeout", "10000");
            props.put("mail.smtp.timeout", "10000");
            
            // 创建会话
            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(Config.getFromEmail(), Config.getAuthCode());
                }
            });
            
            // 创建邮件消息
            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(Config.getFromEmail()));
            message.setRecipient(Message.RecipientType.TO, new InternetAddress(Config.getToEmail()));
            
            // 设置邮件主题
            String subject = getEmailSubject(name, daysBefore);
            message.setSubject(subject, "UTF-8");
            
            // 格式化显示的日期
            String displayDate = formatBirthdayDate(birthdayDate, isLunar, birthday);
            
            // 设置邮件内容（HTML格式）
            String reminderType = getReminderType(daysBefore);
            String htmlContent = EmailTemplate.generateHtmlContent(
                name, 
                birthdayDate.toString(), 
                daysBefore,
                reminderType,
                isLunar,
                displayDate
            );
            message.setContent(htmlContent, "text/html;charset=UTF-8");
            
            // 发送邮件
            Transport.send(message);
            System.out.println("邮件发送成功: " + name + " - " + reminderType);
            
        } catch (MessagingException e) {
            System.err.println("邮件发送失败: " + name + ", 错误: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * 获取邮件主题
     * @param name 姓名
     * @param daysBefore 提前天数
     * @return 邮件主题
     */
    private static String getEmailSubject(String name, int daysBefore) {
        if (daysBefore == Config.REMINDER_DAYS_BEFORE_3) {
            return String.format(Config.EMAIL_SUBJECT_3_DAYS, name);
        } else if (daysBefore == Config.REMINDER_DAYS_BEFORE_1) {
            return String.format(Config.EMAIL_SUBJECT_1_DAY, name);
        } else {
            return String.format(Config.EMAIL_SUBJECT_TODAY, name);
        }
    }
    
    /**
     * 获取提醒类型描述
     * @param daysBefore 提前天数
     * @return 提醒类型描述
     */
    private static String getReminderType(int daysBefore) {
        if (daysBefore == Config.REMINDER_DAYS_BEFORE_3) {
            return Config.REMINDER_TYPE_3_DAYS;
        } else if (daysBefore == Config.REMINDER_DAYS_BEFORE_1) {
            return Config.REMINDER_TYPE_1_DAY;
        } else {
            return Config.REMINDER_TYPE_TODAY;
        }
    }
    
    /**
     * 格式化生日日期显示
     * @param solarDate 公历日期
     * @param isLunar 是否为农历生日
     * @param birthday 生日对象（如果为农历，用于获取原始农历信息）
     * @return 格式化后的日期字符串
     */
    private static String formatBirthdayDate(LocalDate solarDate, boolean isLunar, Birthday birthday) {
        if (isLunar && birthday != null) {
            // 农历生日：显示农历日期
            // 需要将公历日期转换回农历，获取农历年份
            int[] lunarInfo = LunarConverter.solarToLunar(solarDate);
            if (lunarInfo != null) {
                int lunarYear = lunarInfo[0];
                int lunarMonth = lunarInfo[1];
                int lunarDay = lunarInfo[2];
                return String.format(Config.DATE_FORMAT_LUNAR_FULL, lunarYear, lunarMonth, lunarDay);
            } else {
                // 如果转换失败，使用生日对象中的信息
                return String.format(Config.DATE_FORMAT_LUNAR_SIMPLE, birthday.getMonth(), birthday.getDay());
            }
        } else {
            // 公历生日：显示公历日期
            return String.format(Config.DATE_FORMAT_SOLAR, solarDate.getYear(), solarDate.getMonthValue(), solarDate.getDayOfMonth());
        }
    }
}
