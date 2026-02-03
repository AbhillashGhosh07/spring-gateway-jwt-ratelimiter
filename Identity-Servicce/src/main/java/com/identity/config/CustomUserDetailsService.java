package com.identity.config;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import com.identity.entity.UserCredential;
import com.identity.config.CustomUserDetails;
import com.identity.repository.UserCredentialRepository;

public class CustomUserDetailsService implements UserDetailsService{

	@Autowired
	private UserCredentialRepository repository;
	
	@Override
	public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
		Optional<UserCredential> name = repository.findByName(username);
		//UserCredential--UserDetails
	    CustomUserDetails userDetails = name.map(CustomUserDetails::new).orElseThrow(()->new UsernameNotFoundException("user not found with name :" + username));
		return userDetails;
	}

}
