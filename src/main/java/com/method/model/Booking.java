package com.method.model;

import com.method.interfaces.Bookable;
import java.util.Date;

public class Booking implements Bookable {


private String bookingId;
private Date bookingDate;
private BookingStatus status;
private Property property;

public Booking(
        String bookingId,
        Property property) {

    this.bookingId = bookingId;
    this.property = property;

    this.bookingDate = new Date();

    this.status = BookingStatus.PENDING;
}

@Override
public void createBooking() {

    status = BookingStatus.PENDING;
}

@Override
public void cancelBooking() {

    status = BookingStatus.CANCELLED;
}

public String getBookingId() {

    return bookingId;
}

public Date getBookingDate() {

    return bookingDate;
}

public BookingStatus getStatus() {

    return status;
}

public void setStatus(
        BookingStatus status) {

    this.status = status;
}

public Property getProperty() {

    return property;
}

public void setProperty(
        Property property) {

    this.property = property;
}
}
