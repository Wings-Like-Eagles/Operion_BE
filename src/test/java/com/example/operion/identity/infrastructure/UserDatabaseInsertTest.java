package com.example.operion.identity.infrastructure;

import com.example.operion.identity.domain.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class UserDatabaseInsertTest {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private PasswordEncoder passwords;

	@Test
	@Transactional
	void insertsUserIntoPostgres() {
		String unique = UUID.randomUUID().toString().substring(0, 8);
		User user = new User(
				"Test",
				"User",
				"insert-test-" + unique + "@example.com",
				passwords.encode(UUID.randomUUID().toString())
		);

		User saved = userRepository.save(user);

		assertNotNull(saved.getId());
		assertTrue(userRepository.findById(saved.getId()).isPresent());
		assertEquals(user.getEmail(), userRepository.findById(saved.getId()).orElseThrow().getEmail());
	}
}
