/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.method.model;

/**
 *
 * @author ACER NITRO5
 */
import com.method.interfaces.PropertyManageable;

public class Pemilik
        extends User
        implements PropertyManageable {

    public Pemilik(
            String id,
            String username,
            String password) {

        super(id, username, password);
    }

    @Override
    public void login() {

        System.out.println("Pemilik Login");
    }

    @Override
    public void logout() {

        System.out.println("Pemilik Logout");
    }

    @Override
    public void addProperty() {

        System.out.println("Tambah Property");
    }

    @Override
    public void updateProperty() {

        System.out.println("Update Property");
    }

    @Override
    public void deleteProperty() {

        System.out.println("Delete Property");
    }
}
