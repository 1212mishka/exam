package com.mytickets.ticketshop;

import jakarta.persistence.*;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Entity
@Table(name="usr")
public class Userdb {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private long ud;
    private String  password;

    public void setUd(long ud) {
        this.ud = ud;
    }

    public String getPassword() {
        return password;
    }

    public Userdb() {
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public long getUd() {
        return ud;
    }
}


