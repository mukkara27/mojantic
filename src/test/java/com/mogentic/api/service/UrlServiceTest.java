package com.mogentic.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.mogentic.api.entity.Url;
import com.mogentic.api.entity.UrlRepository;

@ExtendWith(MockitoExtension.class)
class UrlServiceTest {

	@Mock
	private UrlRepository urlRepository;

	@InjectMocks
	private UrlService urlService;

	@Test
	void generateShortUrlReturnsExistingUrlWithoutSaving() {
		Url input = url("https://example.com/page");
		Url existing = url("https://example.com/page");
		existing.setShortUrl("already-short");
		when(urlRepository.findUrlByOriginalUrl(input.getOriginalUrl())).thenReturn(existing);

		Url result = urlService.generateShortUrl(input);

		assertSame(existing, result);
		verify(urlRepository, never()).saveAndFlush(input);
	}

	@Test
	void generateShortUrlCreatesAndSavesCodeForNewUrl() {
		Url input = url("https://example.com/page");
		when(urlRepository.findUrlByOriginalUrl(input.getOriginalUrl())).thenReturn(null);

		Url result = urlService.generateShortUrl(input);

		assertSame(input, result);
		assertTrue(result.getShortUrl().matches("[0-9a-zA-Z]{12}"));
		verify(urlRepository).saveAndFlush(input);
	}

	@Test
	void generateShortUrlAcceptsMaximumLengthHttpUrl() {
		String prefix = "https://example.com/";
		Url input = url(prefix + "a".repeat(4096 - prefix.length()));
		when(urlRepository.findUrlByOriginalUrl(input.getOriginalUrl())).thenReturn(null);

		Url result = urlService.generateShortUrl(input);

		assertEquals(4096, input.getOriginalUrl().length());
		assertNotNull(result.getShortUrl());
		verify(urlRepository).saveAndFlush(input);
	}

	@Test
	void generateShortUrlRejectsNullUrlAndNullOriginalUrl() {
		ResponseStatusException nullUrl = assertThrows(ResponseStatusException.class,
				() -> urlService.generateShortUrl(null));
		assertEquals(HttpStatus.BAD_REQUEST, nullUrl.getStatusCode());

		ResponseStatusException nullOriginal = assertThrows(ResponseStatusException.class,
				() -> urlService.generateShortUrl(url(null)));
		assertEquals(HttpStatus.BAD_REQUEST, nullOriginal.getStatusCode());
		verifyNoInteractions(urlRepository);
	}

	@Test
	void constructShortUrlRejectsEmptyMalformedNonHttpAndOverlongUrls() {
		ResponseStatusException nullUrl = assertThrows(ResponseStatusException.class,
				() -> urlService.constructShortUrl(null));
		assertEquals(HttpStatus.BAD_REQUEST, nullUrl.getStatusCode());

		for (String invalid : List.of("", "http://[invalid", "ftp://example.com",
				"//example.com", "https://user@example.com",
				"https://example.com/" + "a".repeat(4096))) {
			ResponseStatusException exception = assertThrows(ResponseStatusException.class,
					() -> urlService.constructShortUrl(invalid), invalid);
			assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode(), invalid);
		}
	}

	@Test
	void constructShortUrlAcceptsCaseInsensitiveHttpScheme() {
		String shortUrl = urlService.constructShortUrl("HTTPS://example.com");

		assertTrue(shortUrl.matches("[0-9a-zA-Z]{12}"));
	}

	@Test
	void findAllReturnsRepositoryResults() {
		List<Url> urls = List.of(url("https://example.com/page"));
		when(urlRepository.findUrlByPath("example.com")).thenReturn(urls);

		assertSame(urls, urlService.findAll("example.com"));
	}

	@Test
	void findAllPropagatesRepositoryExceptionsAndPassesNullPath() {
		when(urlRepository.findUrlByPath(null)).thenThrow(new IllegalStateException("repository failure"));

		IllegalStateException exception = assertThrows(IllegalStateException.class,
				() -> urlService.findAll(null));

		assertEquals("repository failure", exception.getMessage());
		verify(urlRepository).findUrlByPath(null);
	}

	@Test
	void findByShortUrlReturnsMatchingUrl() {
		Url url = url("https://example.com/page");
		url.setShortUrl("short-code");
		when(urlRepository.findByShortUrl("short-code")).thenReturn(Optional.of(url));

		Url result = urlService.findByShortUrl("short-code");

		assertSame(url, result);
		assertEquals(0, result.getCallCount());
		verify(urlRepository, never()).saveAndFlush(url);
	}

	@Test
	void findByShortUrlReturnsNotFoundWhenCodeDoesNotExist() {
		when(urlRepository.findByShortUrl("missing")).thenReturn(Optional.empty());

		ResponseStatusException exception = assertThrows(ResponseStatusException.class,
				() -> urlService.findByShortUrl("missing"));

		assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
		verify(urlRepository, never()).saveAndFlush(org.mockito.ArgumentMatchers.any(Url.class));
	}

	@Test
	void getCallCountReturnsPersistedCountWithoutIncrementing() {
		Url url = url("https://example.com/page");
		url.setShortUrl("short-code");
		url.setCallCount(7);
		when(urlRepository.findByShortUrl("short-code")).thenReturn(Optional.of(url));

		assertEquals(7, urlService.getCallCount("short-code"));
		assertEquals(7, url.getCallCount());
		verify(urlRepository, never()).saveAndFlush(url);
	}

	@Test
	void findMostUsedReturnsRepositoryResult() {
		Url mostUsed = url("https://example.com/popular");
		mostUsed.setShortUrl("popular-code");
		mostUsed.setCallCount(12);
		when(urlRepository.findMostUsed()).thenReturn(Optional.of(mostUsed));

		assertSame(mostUsed, urlService.findMostUsed());
	}

	@Test
	void findMostUsedReturnsNotFoundWhenNoShortUrlsExist() {
		when(urlRepository.findMostUsed()).thenReturn(Optional.empty());

		ResponseStatusException exception = assertThrows(ResponseStatusException.class,
				() -> urlService.findMostUsed());

		assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
	}

	private static Url url(String originalUrl) {
		Url url = new Url();
		url.setOriginalUrl(originalUrl);
		return url;
	}
}
