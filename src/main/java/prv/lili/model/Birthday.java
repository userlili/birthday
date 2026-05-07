package prv.lili.model;

/**
 * 生日实体类
 * 用于存储生日信息：姓名、日历类型（公历/农历）、月份、日期
 */
public class Birthday {
    /** 姓名 */
    private String name;
    
    /** 日历类型：公历 或 农历 */
    private String calendarType;
    
    /** 月份 */
    private int month;
    
    /** 日期 */
    private int day;

    /**
     * 构造函数
     * @param name 姓名
     * @param calendarType 日历类型（公历/农历）
     * @param month 月份
     * @param day 日期
     */
    public Birthday(String name, String calendarType, int month, int day) {
        this.name = name;
        this.calendarType = calendarType;
        this.month = month;
        this.day = day;
    }

    public String getName() {
        return name;
    }

    public String getCalendarType() {
        return calendarType;
    }

    public int getMonth() {
        return month;
    }

    public int getDay() {
        return day;
    }

    /**
     * 判断是否为农历生日
     * @return true表示农历，false表示公历
     */
    public boolean isLunar() {
        return "农历".equals(calendarType);
    }

    @Override
    public String toString() {
        return String.format("%s %s %d.%d", name, calendarType, month, day);
    }
}
