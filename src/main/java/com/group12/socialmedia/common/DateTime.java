package com.group12.socialmedia.common;

import java.util.Date;
import java.util.concurrent.TimeUnit;

public class DateTime {
    public static String getRelativeTime(Date date){
        if(date == null)return "Just Now";
        long diffInMillis = new Date().getTime()-date.getTime();
        long diffInSeconds = TimeUnit.MILLISECONDS.toSeconds(diffInMillis);
        long diffInMinute = TimeUnit.MILLISECONDS.toMinutes(diffInMillis);
        long diffInHours = TimeUnit.MILLISECONDS.toHours(diffInMillis);
        long diffInDays = TimeUnit.MILLISECONDS.toDays(diffInMillis);
        long diffInMonths = TimeUnit.MILLISECONDS.toDays(diffInMillis)/30;

        if(diffInSeconds<60)return "Just Now";
        else if (diffInMinute<60)return diffInMinute+" m ago";
        else if (diffInHours<24) return diffInHours+" h ago";
        else if (diffInDays<7)return diffInDays+" d ago";
        else if (diffInMonths<12) return (int)diffInMonths+" M ago";
        else return java.text.DateFormat.getDateInstance().format(date);
    }
}
