package com.method.model;

public class Property {

private String propertyId;
private String propertyName;
private double pricePerMonth;
private String description;
private boolean available;
private LocationArea location;

public Property(
        String propertyId,
        String propertyName,
        double pricePerMonth,
        LocationArea location,
        String description) {

    this.propertyId = propertyId;
    this.propertyName = propertyName;
    this.pricePerMonth = pricePerMonth;
    this.location = location;
    this.description = description;
    this.available = true;
}

public String getPropertyId() {
    return propertyId;
}

public String getPropertyName() {
    return propertyName;
}

public double getPricePerMonth() {
    return pricePerMonth;
}

public String getDescription() {
    return description;
}

public boolean isAvailable() {
    return available;
}

public LocationArea getLocation() {
    return location;
}

public void setPropertyName(String propertyName) {
    this.propertyName = propertyName;
}

public void setPricePerMonth(double pricePerMonth) {
    this.pricePerMonth = pricePerMonth;
}

public void setLocation(LocationArea location) {
    this.location = location;
}

public void setDescription(String description) {
    this.description = description;
}

public void setAvailable(boolean available) {
    this.available = available;
}

public void updateProperty() {

    System.out.println(
            "Property berhasil diperbarui");
}

public void deleteProperty() {

    available = false;
}

@Override
public String toString() {

    return propertyName
            + " - Rp "
            + pricePerMonth;
}
}
