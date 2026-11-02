package com.example.operion;

import com.example.operion.entity.User;
import com.example.operion.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class UserDatabaseInsertTest {

	@Autowired
	private UserRepository userRepository;

	@Test
	@Transactional
	void insertsUserIntoPostgres() {
		String unique = UUID.randomUUID().toString().substring(0, 8);
		User user = new User(
				"Test",
				"User",
				"insert-test-" + unique + "@example.com",
				"hashed-password",
				LocalDateTime.now()
		);

		User saved = userRepository.save(user);

		assertNotNull(saved.getId());
		assertTrue(userRepository.findById(saved.getId()).isPresent());
		assertEquals(user.getEmail(), userRepository.findById(saved.getId()).orElseThrow().getEmail());
	}
}
