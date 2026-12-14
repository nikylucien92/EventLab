package com.eventlab.event.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

@Configuration
public class GenerateUserConfig {

	@Bean
	public UserDetailsService userDetailsService(
			PasswordEncoder passwordEncoder) {

		UserDetails admin = User.builder()
				.username("operatore")
				.password(passwordEncoder.encode("admin123"))
				.roles("ADMIN")
				.build();

		UserDetails user = User.builder()
				.username("cliente")
				.password(passwordEncoder.encode("user123"))
				.roles("USER")
				.build();

		return new InMemoryUserDetailsManager(admin, user);
	}

}
