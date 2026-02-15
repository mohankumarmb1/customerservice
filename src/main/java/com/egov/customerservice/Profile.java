package com.egov.customerservice;

import lombok.Data;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "profiles")
@Data
public class Profile
{
    @Id
    String cust_id; // this cust_id will be provided by the system and not by mongodb
    String phone;
    String firstname;
    String lastname;

    @Override
    public String toString() {
        return "Profile{" +
                "cust_id='" + cust_id + '\'' +
                ", phone='" + phone + '\'' +
                ", firstname='" + firstname + '\'' +
                ", lastname='" + lastname + '\'' +
                '}';
    }
}
