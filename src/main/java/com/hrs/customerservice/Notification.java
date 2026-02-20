package com.hrs.customerservice;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notification
{
    private Long id;
    private String userId;
    private String message;
    private Date timestamp;

}
