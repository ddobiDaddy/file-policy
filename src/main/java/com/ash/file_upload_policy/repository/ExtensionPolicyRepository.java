package com.ash.file_upload_policy.repository;

import com.ash.file_upload_policy.entity.ExtensionPolicy;
import com.ash.file_upload_policy.entity.ExtensionType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExtensionPolicyRepository extends JpaRepository<ExtensionPolicy, Long> {

	List<ExtensionPolicy> findAllByOrderByIdAsc();

	List<ExtensionPolicy> findByBlockedTrue();

	Optional<ExtensionPolicy> findByExtension(String extension);

	long countByType(ExtensionType type);
}
