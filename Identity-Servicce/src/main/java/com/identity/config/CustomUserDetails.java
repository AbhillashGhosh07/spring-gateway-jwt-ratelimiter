package com.identity.config;

import java.util.Collection;

import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import com.identity.entity.UserCredential;

public class CustomUserDetails implements UserDetails{
	
	private String userName;
	private String password;
	
	public CustomUserDetails(UserCredential userCredential) {
        this.userName = userCredential.getName();
        this.password = userCredential.getPassword();
    }

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public @Nullable String getPassword() {
		// TODO Auto-generated method stub
		return this.password;
	}

	@Override
	public String getUsername() {
		// TODO Auto-generated method stub
		return this.userName;
	}

}
