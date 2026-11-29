package com.sumanjs.shopper.modules.auth.repositories;

import com.sumanjs.shopper.modules.users.entity.Users;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface AuthRepository extends JpaRepository<Users, UUID> {

  @Query(
      """
      SELECT u
      FROM Users u
      WHERE LOWER(u.emailAddress) = LOWER(:emailAddress)
      AND u.deletedAt IS NULL
      """)
  Optional<Users> findByEmailAddress(@Param("emailAddress") String emailAddress);

  @Query(
      """
      SELECT u
      FROM Users u
      WHERE LOWER(u.phone) = LOWER(:phone)
      AND u.deletedAt IS NULL
      """)
  Optional<Users> findByPhone(@Param("phone") String phone);
}
