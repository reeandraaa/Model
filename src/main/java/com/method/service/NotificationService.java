/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.method.service;

/**
 *
 * @author ACER NITRO5
 */
import com.method.model.User;
public class NotificationService {

    public void sendBookingNotification(User user) {

        System.out.println(
                "Notifikasi booking dikirim ke "
                + user.getUsername());
    }
}
