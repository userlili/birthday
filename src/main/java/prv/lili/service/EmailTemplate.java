package prv.lili.service;

import prv.lili.config.Config;

/**
 * 邮件模板生成器
 * 生成可爱的HTML格式生日提醒邮件内容
 */
public class EmailTemplate {
    
    /**
     * 生成生日提醒邮件的HTML内容
     * @param name 姓名
     * @param birthdayDate 生日日期（格式：yyyy-MM-dd）
     * @param daysBefore 提前天数（3表示前3天，1表示前1天，0表示当天）
     * @param reminderType 提醒类型描述
     * @param isLunar 是否为农历生日
     * @param displayDate 显示的日期字符串（带标识，如"公历2026年1月15日"或"农历2025年12月27日"）
     * @return HTML格式的邮件内容
     */
    public static String generateHtmlContent(String name, String birthdayDate, int daysBefore, String reminderType, boolean isLunar, String displayDate) {
        String emoji;
        String title;
        String message;
        
        // 根据提前天数设置不同的提醒内容（使用配置类中的常量）
        if (daysBefore == Config.REMINDER_DAYS_BEFORE_3) {
            title = Config.EMAIL_TITLE_3_DAYS;
            message = Config.EMAIL_MESSAGE_3_DAYS;
            emoji = Config.EMAIL_EMOJI_3_DAYS;
        } else if (daysBefore == Config.REMINDER_DAYS_BEFORE_1) {
            title = Config.EMAIL_TITLE_1_DAY;
            message = Config.EMAIL_MESSAGE_1_DAY;
            emoji = Config.EMAIL_EMOJI_1_DAY;
        } else {
            title = Config.EMAIL_TITLE_TODAY;
            message = Config.EMAIL_MESSAGE_TODAY;
            emoji = Config.EMAIL_EMOJI_TODAY;
        }
        
        // 生成可爱的HTML邮件模板
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "<meta charset='UTF-8'>" +
                "<style>" +
                "  body { font-family: 'Microsoft YaHei', Arial, sans-serif; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); margin: 0; padding: 20px; }" +
                "  .container { max-width: 600px; margin: 0 auto; background: #ffffff; border-radius: 20px; box-shadow: 0 10px 30px rgba(0,0,0,0.2); overflow: hidden; }" +
                "  .header { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); padding: 30px; text-align: center; }" +
                "  .header h1 { color: #ffffff; margin: 0; font-size: 28px; text-shadow: 2px 2px 4px rgba(0,0,0,0.2); }" +
                "  .emoji { font-size: 60px; margin: 10px 0; }" +
                "  .content { padding: 40px 30px; text-align: center; }" +
                "  .name { font-size: 32px; color: #f5576c; font-weight: bold; margin: 20px 0; }" +
                "  .message { font-size: 20px; color: #666666; margin: 20px 0; line-height: 1.6; }" +
                "  .date { font-size: 18px; color: #999999; margin: 15px 0; }" +
                "  .footer { background: #f8f9fa; padding: 20px; text-align: center; color: #999999; font-size: 14px; }" +
                "  .highlight { color: #f5576c; font-weight: bold; }" +
                "</style>" +
                "</head>" +
                "<body>" +
                "<div class='container'>" +
                "  <div class='header'>" +
                "    <div class='emoji'>" + emoji + "</div>" +
                "    <h1>" + title + "</h1>" +
                "  </div>" +
                "  <div class='content'>" +
                "    <div class='name'>" + name + "</div>" +
                "    <div class='message'>" + message + "</div>" +
                "    <div class='date'>生日日期：<span class='highlight'>" + displayDate + "</span></div>" +
                "    <div class='message' style='margin-top: 30px;'>" +
                "      <p>🎈 记得准备生日礼物哦！</p>" +
                "      <p>🎁 送上最真挚的祝福！</p>" +
                "      <p>💝 愿每一天都充满快乐！</p>" +
                "    </div>" +
                "  </div>" +
                "  <div class='footer'>" +
                "    <p>这是一条自动发送的生日提醒邮件</p>" +
                "    <p>提醒类型：" + reminderType + "</p>" +
                "  </div>" +
                "</div>" +
                "</body>" +
                "</html>";
    }
}
