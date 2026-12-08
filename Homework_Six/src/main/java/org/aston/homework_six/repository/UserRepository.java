package org.aston.homework_six.repository;

import org.aston.homework_six.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
