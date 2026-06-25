package com.method.service;

import com.method.config.DatabaseConnection;
import com.method.model.LocationArea;
import com.method.model.Property;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

public class PropertyService {

public void addProperty(Property property) {

    String sql =
            "INSERT INTO property "
            + "(property_id, property_name, price_per_month, description, available, location_area) "
            + "VALUES (?, ?, ?, ?, ?, ?)";

    try (
            Connection conn =
                    DatabaseConnection.getConnection();

            PreparedStatement ps =
                    conn.prepareStatement(sql)
    ) {

        ps.setString(
                1,
                property.getPropertyId());

        ps.setString(
                2,
                property.getPropertyName());

        ps.setDouble(
                3,
                property.getPricePerMonth());

        ps.setString(
                4,
                property.getDescription());

        ps.setBoolean(
                5,
                property.isAvailable());

        ps.setString(
                6,
                property.getLocation().name());

        ps.executeUpdate();

        System.out.println(
                "Property berhasil disimpan ke database!");

    } catch (SQLException e) {

        e.printStackTrace();
    }
}

public List<Property> getAllProperties() {

    List<Property> properties =
            new ArrayList<>();

    String sql =
            "SELECT * FROM property";

    try (
            Connection conn =
                    DatabaseConnection.getConnection();

            PreparedStatement ps =
                    conn.prepareStatement(sql);

            ResultSet rs =
                    ps.executeQuery()
    ) {

        while(rs.next()) {

            Property property =
                    new Property(
                            rs.getString("property_id"),
                            rs.getString("property_name"),
                            rs.getDouble("price_per_month"),
                            LocationArea.valueOf(
                                    rs.getString("location_area")),
                            rs.getString("description")
                    );

            property.setAvailable(
                    rs.getBoolean("available"));

            properties.add(property);
        }

    } catch (SQLException e) {

        e.printStackTrace();
    }

    return properties;
}

// ====================================================================
// TAMBAHAN METHOD: Mengedit data kos (Menyesuaikan kolom DB Anda)
// ====================================================================
public void updateProperty(String propertyId, String name, double price, String description, boolean available, LocationArea location) {
    String sql = "UPDATE property "
               + "SET property_name = ?, price_per_month = ?, description = ?, available = ?, location_area = ? "
               + "WHERE property_id = ?";

    try (
        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)
    ) {
        ps.setString(1, name);
        ps.setDouble(2, price);
        ps.setString(3, description);
        ps.setBoolean(4, available);
        ps.setString(5, location.name());
        ps.setString(6, propertyId);

        ps.executeUpdate();
        System.out.println("Property " + propertyId + " berhasil diperbarui di database!");
    } catch (SQLException e) {
        e.printStackTrace();
    }
}

// ====================================================================
// TAMBAHAN METHOD: Menghapus data kos secara permanen
// ====================================================================
public void deleteProperty(String propertyId) {
    String sql = "DELETE FROM property WHERE property_id = ?";

    try (
        Connection conn = DatabaseConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql)
    ) {
        ps.setString(1, propertyId);
        ps.executeUpdate();
        System.out.println("Property " + propertyId + " berhasil dihapus dari database!");
    } catch (SQLException e) {
        e.printStackTrace();
    }
}

}