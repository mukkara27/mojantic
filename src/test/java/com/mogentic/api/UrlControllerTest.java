package com.mogentic.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.net.URI;
import java.util.List;
import jakarta.validation.Validation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import com.mogentic.api.dto.UrlResponse;
import com.mogentic.api.entity.Url;
import com.mogentic.api.service.UrlService;

@ExtendWith(MockitoExtension.class)
class UrlControllerTest {

	@Mock
	private UrlService urlService;

	@InjectMocks
	private UrlController urlController;

	@Test
	void getAllUrlsReturnsServiceResultsWithOkStatus() {
		List<Url> urls = List.of(url("https://example.com/page"));
		when(urlService.findAll("example.com")).thenReturn(urls);

		ResponseEntity<List<Url>> response = urlController.getAllUrls("example.com");

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertSame(urls, response.getBody());
		verify(urlService).findAll("example.com");
	}

	@Test
	void getAllUrlsPassesEmptyAndNullPathsThroughToService() {
		when(urlService.findAll("")).thenReturn(List.of());
		when(urlService.findAll(null)).thenReturn(List.of());

		assertEquals(List.of(), urlController.getAllUrls("").getBody());
		assertEquals(List.of(), urlController.getAllUrls(null).getBody());

		verify(urlService).findAll("");
		verify(urlService).findAll(null);
	}

	@Test
	void getAllUrlsPropagatesServiceExceptions() {
		ResponseStatusException failure = new ResponseStatusException(HttpStatus.BAD_REQUEST);
		when(urlService.findAll("bad")).thenThrow(failure);

		assertSame(failure, assertThrows(ResponseStatusException.class,
				() -> urlController.getAllUrls("bad")));
	}

	@Test
	void createShortUrlReturnsGeneratedUrlWithCreatedStatus() {
		Url input = url("https://example.com/page");
		Url generated = url("https://example.com/page");
		generated.setShortUrl("short-code");
		when(urlService.generateShortUrl(input)).thenReturn(generated);

		ResponseEntity<UrlResponse> response = urlController.createShortUrl(input);

		assertEquals(HttpStatus.CREATED, response.getStatusCode());
		assertEquals(UrlResponse.from(generated), response.getBody());
		verify(urlService).generateShortUrl(input);
	}

	@Test
	void createShortUrlPassesNullBodyAndPropagatesServiceExceptions() {
		ResponseStatusException failure = new ResponseStatusException(HttpStatus.BAD_REQUEST);
		when(urlService.generateShortUrl(null)).thenThrow(failure);

		assertSame(failure, assertThrows(ResponseStatusException.class,
				() -> urlController.createShortUrl(null)));
		verify(urlService).generateShortUrl(null);
	}

	@Test
	void redirectToOriginalUrlReturnsFoundLocation() {
		Url url = url("https://example.com/page");
		when(urlService.findByShortUrl("short-code")).thenReturn(url);

		ResponseEntity<Void> response = urlController.redirectToOriginalUrl("short-code");

		assertEquals(HttpStatus.FOUND, response.getStatusCode());
		assertEquals(URI.create("https://example.com/page"), response.getHeaders().getLocation());
		verify(urlService).findByShortUrl("short-code");
	}

	@Test
	void getShortUrlMetricsReturnsCallCountWithOkStatus() {
		when(urlService.getCallCount("short-code")).thenReturn(12L);

		ResponseEntity<Long> response = urlController.getShortUrlMetrics("short-code");

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals(12L, response.getBody());
		verify(urlService).getCallCount("short-code");
	}

	@Test
	void getMostUsedShortUrlReturnsMostUsedUrlWithOkStatus() {
		Url mostUsed = url("https://example.com/popular");
		mostUsed.setShortUrl("popular-code");
		mostUsed.setCallCount(12);
		when(urlService.findMostUsed()).thenReturn(mostUsed);

		ResponseEntity<UrlResponse> response = urlController.getMostUsedShortUrl();

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertEquals(UrlResponse.from(mostUsed), response.getBody());
		verify(urlService).findMostUsed();
	}

	@Test
	void getMostUsedShortUrlPropagatesServiceExceptions() {
		ResponseStatusException failure = new ResponseStatusException(HttpStatus.NOT_FOUND);
		when(urlService.findMostUsed()).thenThrow(failure);

		assertSame(failure, assertThrows(ResponseStatusException.class,
				() -> urlController.getMostUsedShortUrl()));
	}

	@Test
	void originalUrlValidationRejectsBlankAndMalformedValues() {
		try (var factory = Validation.buildDefaultValidatorFactory()) {
			var validator = factory.getValidator();

			assertFalse(validator.validate(url("")).isEmpty());
			assertFalse(validator.validate(url("not a URL")).isEmpty());
			assertEquals(0, validator.validate(url("https://example.com/page")).size());
		}
	}

	private static Url url(String originalUrl) {
		Url url = new Url();
		url.setOriginalUrl(originalUrl);
		return url;
	}
}
