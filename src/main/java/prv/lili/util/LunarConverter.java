package prv.lili.util;

import com.nlf.calendar.Lunar;
import com.nlf.calendar.Solar;
import prv.lili.model.Birthday;

import java.time.LocalDate;

/**
 * 农历转换工具类
 * 提供公历和农历之间的相互转换
 */
public class LunarConverter {
    
    /**
     * 将农历日期转换为指定年份的公历日期
     * @param year 目标年份
     * @param lunarMonth 农历月份
     * @param lunarDay 农历日期
     * @return 对应的公历日期
     */
    public static LocalDate lunarToSolar(int year, int lunarMonth, int lunarDay) {
        try {
            // 使用lunar库进行转换
            // Lunar构造器使用3个参数：年、月、日
            Lunar lunar = new Lunar(year, lunarMonth, lunarDay);
            
            // 获取对应的公历日期
            com.nlf.calendar.Solar solar = lunar.getSolar();
            int solarYear = solar.getYear();
            int solarMonth = solar.getMonth();
            int solarDay = solar.getDay();
            
            return LocalDate.of(solarYear, solarMonth, solarDay);
        } catch (Exception e) {
            // 如果转换失败，记录错误并返回null
            System.err.println("农历转换失败: " + year + "年" + lunarMonth + "月" + lunarDay + "日, 错误: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * 将公历日期转换为农历日期
     * @param solarDate 公历日期
     * @return 农历日期信息数组 [农历年份, 农历月份, 农历日期]，如果转换失败返回null
     */
    public static int[] solarToLunar(LocalDate solarDate) {
        try {
            // 使用Solar构造器创建公历对象
            Solar solar = new Solar(solarDate.getYear(), solarDate.getMonthValue(), solarDate.getDayOfMonth());
            
            // 获取对应的农历日期
            Lunar lunar = solar.getLunar();
            int lunarYear = lunar.getYear();
            int lunarMonth = lunar.getMonth();
            int lunarDay = lunar.getDay();
            
            return new int[]{lunarYear, lunarMonth, lunarDay};
        } catch (Exception e) {
            System.err.println("公历转换农历失败: " + solarDate + ", 错误: " + e.getMessage());
            return null;
        }
    }
    
    /**
     * 获取今年对应的公历日期
     * 如果是农历生日，先转换为公历；如果是公历生日，直接使用
     * @param birthday 生日对象
     * @param solarYear 目标公历年份
     * @return 公历日期
     */
    public static LocalDate getSolarDate(Birthday birthday, int solarYear) {
        if (birthday.isLunar()) {
            // 农历生日，需要转换
            // 先获取该公历年份对应的农历年份
            // 方法：找到该公历年份1月1日对应的农历年份
            LocalDate jan1 = LocalDate.of(solarYear, 1, 1);
            int[] lunarInfo = solarToLunar(jan1);
            if (lunarInfo == null) {
                return null;
            }
            int lunarYear = lunarInfo[0];
            
            // 使用农历年份计算公历日期
            return lunarToSolar(lunarYear, birthday.getMonth(), birthday.getDay());
        } else {
            // 公历生日，直接使用
            return LocalDate.of(solarYear, birthday.getMonth(), birthday.getDay());
        }
    }
    
    /**
     * 获取指定日期对应的公历日期（考虑农历年份）
     * 对于农历生日，会使用当前日期对应的农历年份来计算
     * @param birthday 生日对象
     * @param today 当前日期（用于确定农历年份）
     * @return 公历日期
     */
    public static LocalDate getSolarDateForToday(Birthday birthday, LocalDate today) {
        if (birthday.isLunar()) {
            // 农历生日：使用今天的农历年份
            int[] lunarInfo = solarToLunar(today);
            if (lunarInfo == null) {
                return null;
            }
            int lunarYear = lunarInfo[0];
            
            // 使用今天的农历年份计算公历日期
            LocalDate solarDate = lunarToSolar(lunarYear, birthday.getMonth(), birthday.getDay());
            
            // 如果计算出的日期已经过了，尝试下一年的农历年份
            if (solarDate != null && solarDate.isBefore(today)) {
                // 计算下一年的农历年份（当前农历年份+1）
                LocalDate nextYearDate = today.plusYears(1);
                int[] nextLunarInfo = solarToLunar(nextYearDate);
                if (nextLunarInfo != null) {
                    int nextLunarYear = nextLunarInfo[0];
                    return lunarToSolar(nextLunarYear, birthday.getMonth(), birthday.getDay());
                }
            }
            
            return solarDate;
        } else {
            // 公历生日，直接使用当前年份
            int currentYear = today.getYear();
            LocalDate solarDate = LocalDate.of(currentYear, birthday.getMonth(), birthday.getDay());
            
            // 如果日期已经过了，使用下一年的日期
            if (solarDate.isBefore(today)) {
                return LocalDate.of(currentYear + 1, birthday.getMonth(), birthday.getDay());
            }
            
            return solarDate;
        }
    }
}
