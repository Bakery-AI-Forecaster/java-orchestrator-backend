package com.bakery.forecaster.service.mockpos;

import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.time.Month;

@Component
public class CalendarGenerator {

    public boolean isWeekend(LocalDate date) {
        var dow = date.getDayOfWeek();
        return dow == java.time.DayOfWeek.SATURDAY || dow == java.time.DayOfWeek.SUNDAY;
    }

    public boolean isHoliday(LocalDate date) {
        Month month = date.getMonth();
        int day = date.getDayOfMonth();
        return (month == Month.JANUARY && day == 1) ||
                (month == Month.FEBRUARY && day == 14) ||
                (month == Month.FEBRUARY && day == 23) ||
                (month == Month.MARCH && day == 8) ||
                (month == Month.MAY && day == 1) ||
                (month == Month.MAY && day == 9) ||
                (month == Month.SEPTEMBER && day == 1) ||
                (month == Month.DECEMBER && day == 31);
    }
}