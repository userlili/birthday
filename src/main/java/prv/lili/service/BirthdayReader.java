package prv.lili.service;

import prv.lili.model.Birthday;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * 生日数据读取器
 * 从文本文件中读取生日信息，格式：姓名 公历/农历 月.日
 * 示例：lili 公历 1.10
 *      liyu 农历 3.2
 */
public class BirthdayReader {
    
    /**
     * 从文件中读取生日列表
     * @param filePath 文件路径
     * @return 生日列表
     * @throws IOException 文件读取异常
     */
    public static List<Birthday> readBirthdays(String filePath) throws IOException {
        List<Birthday> birthdays = new ArrayList<>();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(filePath))) {
            String line;
            int lineNumber = 0;
            
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                line = line.trim();
                
                // 跳过空行和注释行
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                
                try {
                    Birthday birthday = parseLine(line);
                    if (birthday != null) {
                        birthdays.add(birthday);
                    } else {
                        System.err.println("警告：第" + lineNumber + "行格式不正确，已跳过: " + line);
                    }
                } catch (Exception e) {
                    System.err.println("警告：第" + lineNumber + "行解析失败，已跳过: " + line + ", 错误: " + e.getMessage());
                }
            }
        }
        
        return birthdays;
    }
    
    /**
     * 解析单行生日数据
     * @param line 文本行，格式：姓名 公历/农历 月.日
     * @return Birthday对象，解析失败返回null
     */
    private static Birthday parseLine(String line) {
        if (line == null || line.trim().isEmpty()) {
            return null;
        }
        
        // 按空格分割
        String[] parts = line.split("\\s+");
        if (parts.length != 3) {
            return null;
        }
        
        String name = parts[0];
        String calendarType = parts[1];
        String dateStr = parts[2];
        
        // 验证日历类型
        if (!"公历".equals(calendarType) && !"农历".equals(calendarType)) {
            return null;
        }
        
        // 解析日期：月.日
        String[] dateParts = dateStr.split("\\.");
        if (dateParts.length != 2) {
            return null;
        }
        
        try {
            int month = Integer.parseInt(dateParts[0]);
            int day = Integer.parseInt(dateParts[1]);
            
            // 验证月份和日期的有效性
            if (month < 1 || month > 12) {
                return null;
            }
            if (day < 1 || day > 31) {
                return null;
            }
            
            return new Birthday(name, calendarType, month, day);
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
