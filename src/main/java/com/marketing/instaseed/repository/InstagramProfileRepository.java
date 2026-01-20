package com.marketing.instaseed.repository;

import com.marketing.instaseed.entity.InstagramProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InstagramProfileRepository extends JpaRepository<InstagramProfile, Long> {

    Optional<InstagramProfile> findByUsername(String username);

    boolean existsByUsername(String username);

    List<InstagramProfile> findBySourceTag(String sourceTag);

    Page<InstagramProfile> findBySourceTag(String sourceTag, Pageable pageable);

    List<InstagramProfile> findByIsBusinessAccountTrue();

    Page<InstagramProfile> findByIsBusinessAccountTrue(Pageable pageable);

    List<InstagramProfile> findByAccountType(InstagramProfile.AccountType accountType);

    Page<InstagramProfile> findByAccountType(InstagramProfile.AccountType accountType, Pageable pageable);

    @Query("SELECT p FROM InstagramProfile p WHERE p.sourceTag = :tag AND p.isBusinessAccount = true")
    List<InstagramProfile> findBusinessAccountsByTag(@Param("tag") String tag);

    @Query("SELECT p FROM InstagramProfile p WHERE p.followersCount >= :minFollowers")
    List<InstagramProfile> findByMinFollowers(@Param("minFollowers") Integer minFollowers);

    @Query("SELECT p FROM InstagramProfile p WHERE p.followersCount >= :minFollowers AND p.followersCount <= :maxFollowers")
    List<InstagramProfile> findByFollowerRange(@Param("minFollowers") Integer minFollowers, @Param("maxFollowers") Integer maxFollowers);

    @Query("SELECT p FROM InstagramProfile p WHERE p.isBusinessAccount = true AND p.contactEmail IS NOT NULL")
    List<InstagramProfile> findBusinessAccountsWithEmail();

    @Query("SELECT DISTINCT p.sourceTag FROM InstagramProfile p")
    List<String> findAllTags();

    @Query("SELECT COUNT(p) FROM InstagramProfile p WHERE p.sourceTag = :tag")
    Long countByTag(@Param("tag") String tag);

    @Query("SELECT COUNT(p) FROM InstagramProfile p WHERE p.isBusinessAccount = true")
    Long countBusinessAccounts();
}
