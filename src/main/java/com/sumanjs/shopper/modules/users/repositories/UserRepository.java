package com.sumanjs.shopper.modules.users.repositories;

import com.sumanjs.shopper.modules.users.entity.Users;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<Users, UUID> {}
