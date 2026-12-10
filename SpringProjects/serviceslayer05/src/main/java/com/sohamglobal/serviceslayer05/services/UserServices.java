package com.sohamglobal.serviceslayer05.services;

import org.springframework.web.service.registry.ImportHttpServices;

@ImportHttpServices
public class UserServices {
	public String authenticate(String userid , String password)
	{
		String status="";
		if(password.equals("chealsea"))
			status="success";
		else
			status="failed";
		return status;
	}
}
