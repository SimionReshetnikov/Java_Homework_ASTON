package org.aston.homework_five.repository;

import org.aston.homework_five.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
