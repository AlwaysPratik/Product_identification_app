package com.example.product_identification_app;

public class order {

    String username,userno,details,cname;

    public order() {
    }

    public order(String username, String userno, String details, String cname) {
        this.username = username;
        this.userno = userno;
        this.details = details;
        this.cname = cname;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getUserno() {
        return userno;
    }

    public void setUserno(String userno) {
        this.userno = userno;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    public String getCname() {
        return cname;
    }

    public void setCname(String cname) {
        this.cname = cname;
    }
}
