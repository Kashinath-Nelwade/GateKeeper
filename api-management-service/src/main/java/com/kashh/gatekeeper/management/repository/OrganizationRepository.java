package com.kashh.gatekeeper.management.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.kashh.gatekeeper.management.entity.Organization;
import com.kashh.gatekeeper.management.enums.OrganizationStatus;

public interface OrganizationRepository extends JpaRepository<Organization, Long> {
	Boolean existsByNameIgnoreCase(String name);

	Boolean existsBySlugIgnoreCase(String name);

	List<Organization> findAllByStatusNot(OrganizationStatus status);

	Optional<Organization> findByIdAndStatusNot( Long id ,OrganizationStatus status);

}
