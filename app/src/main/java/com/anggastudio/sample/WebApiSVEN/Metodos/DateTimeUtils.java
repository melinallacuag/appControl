package com.anggastudio.sample.WebApiSVEN.Metodos;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

public class DateTimeUtils {

    private static final TimeZone LIMA_TIMEZONE = TimeZone.getTimeZone("America/Lima");
    private static final String DEFAULT_PATTERN = "dd/MM/yyyy HH:mm:ss";

    public static int getHoraActual() {
        Calendar calendar = Calendar.getInstance(LIMA_TIMEZONE);
        SimpleDateFormat format = new SimpleDateFormat("HHmmss");
        return Integer.parseInt(format.format(calendar.getTime()));
    }

    public static int getDiaActual() {
        Calendar calendar = Calendar.getInstance(LIMA_TIMEZONE);
        SimpleDateFormat format = new SimpleDateFormat("dd");
        return Integer.parseInt(format.format(calendar.getTime()));
    }

    public static Date parseFecha(String fechaStr) throws ParseException {
        SimpleDateFormat sdf = new SimpleDateFormat(DEFAULT_PATTERN);
        sdf.setTimeZone(LIMA_TIMEZONE);
        return sdf.parse(fechaStr);
    }

    public static Date getAhora() {
        return Calendar.getInstance(LIMA_TIMEZONE).getTime();
    }

    public static String getAhoraFormateado() {
        SimpleDateFormat format = new SimpleDateFormat(DEFAULT_PATTERN);
        format.setTimeZone(LIMA_TIMEZONE);
        return format.format(getAhora());
    }
}
