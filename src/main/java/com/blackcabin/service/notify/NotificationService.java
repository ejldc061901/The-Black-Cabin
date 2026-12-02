package com.blackcabin.service.notify;

import com.blackcabin.domain.entity.Booking;

public interface NotificationService {

    void bookingConfirmed(Booking booking);
}
