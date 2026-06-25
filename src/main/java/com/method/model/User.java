/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.method.model;

/**
 *
 * @author ACER NITRO5
 */
public abstract class User {

    private String userId;
    private String username;
    private String password;

    public User(String userId, String username, String password) {
        this.userId = userId;
        this.username = username;
        this.password = password;
    }

    // Getter userId
    public String getUserId() {
        return userId;
    }

    // Getter username
    public String getUsername() {
        return username;
    }

    // Getter password
    public String getPassword() {
        return password;
    }

    /*
     * Abstract Method
     * Wajib dioverride oleh child class
     */
    public abstract void login();

    public abstract void logout();
}
