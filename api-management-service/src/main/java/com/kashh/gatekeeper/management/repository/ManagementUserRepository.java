package com.kashh.gatekeeper.management.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kashh.gatekeeper.management.entity.ManagementUser;

public interface ManagementUserRepository extends JpaRepository<ManagementUser,Long>{
	
	Optional<ManagementUser> findByUsername(String username) ; 
	 Optional<ManagementUser> findByOrganizationId(Long organizationId);

	    boolean existsByUsername(String username);
}
