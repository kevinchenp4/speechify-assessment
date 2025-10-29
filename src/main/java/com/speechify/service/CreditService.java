package com.speechify.service;

import com.speechify.model.User;
import com.speechify.model.Client;

public class CreditService {
    public void calculateCreditLimit(User user, Client client) {
        if(client == null) {
            user.setHasCreditLimit(true);
            user.setCreditLimit(10000);
            return;
        }
        String clientName = client.getName();
        
        if("VeryImportantClient".equals(client.getName())) {
            user.setHasCreditLimit(false);
        } else if("ImportantClient".equals(client.getName())) {
            user.setHasCreditLimit(true);
            user.setCreditLimit(10000 * 2);
        } else {
            user.setHasCreditLimit(true);
            user.setCreditLimit(10000);
        }
    }
}