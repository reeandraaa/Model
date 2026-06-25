package com.method.model;

public class Penyewa extends User {

private Booking booking;

public Penyewa(
        String id,
        String username,
        String password) {

    super(id, username, password);
}

@Override
public void login() {

    System.out.println("Penyewa Login");
}

@Override
public void logout() {

    System.out.println("Penyewa Logout");
}

public void searchProperty() {

    System.out.println("Menampilkan daftar kos...");
}

public void bookProperty(Property property) {

    if (booking != null) {

        System.out.println(
                "Anda sudah memiliki booking aktif");

        return;
    }

    String bookingId =
            "BK" + System.currentTimeMillis();

    booking =
            new Booking(
                    bookingId,
                    property);

    booking.createBooking();

    property.setAvailable(false);
}

public Booking getBooking() {

    return booking;
}

public void setBooking(
        Booking booking) {

    this.booking = booking;
}

}
