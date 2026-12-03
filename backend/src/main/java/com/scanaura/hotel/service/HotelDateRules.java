package com.scanaura.hotel.service;
import java.time.LocalDate;
public final class HotelDateRules { private HotelDateRules(){} public static boolean isValidStay(LocalDate checkIn,LocalDate checkOut,LocalDate today){return checkIn!=null&&checkOut!=null&&today!=null&&!checkIn.isBefore(today)&&checkOut.isAfter(checkIn);} }
