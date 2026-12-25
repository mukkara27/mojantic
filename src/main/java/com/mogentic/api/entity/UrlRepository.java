package com.mogentic.api.entity;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.repository.query.Param;

public interface UrlRepository extends JpaRepository<Url, Long>{

	@Query(value="SELECT * FROM trackway.url WHERE original_url = :originalUrl LIMIT 1",  nativeQuery = true)
	public Url findUrlByOriginalUrl(@Param("originalUrl") String originalUrl);

	Optional<Url> findByShortUrl(String shortUrl);

	@Query(value="SELECT * FROM trackway.url ORDER BY call_count DESC, id ASC LIMIT 1", nativeQuery = true)
	Optional<Url> findMostUsed();

	@Modifying
	@Transactional
	@Query("UPDATE Url u SET u.callCount = u.callCount + 1 WHERE u.shortUrl = :shortUrl")
	int incrementCallCount(@Param("shortUrl") String shortUrl);

	@Query(value="SELECT * FROM trackway.url WHERE :path IS NOT NULL AND substring(original_url, 9, 11) like CONCAT (:path, '%')",  nativeQuery = true)
	public List<Url> findUrlByPath(@Param("path") String path);

}
