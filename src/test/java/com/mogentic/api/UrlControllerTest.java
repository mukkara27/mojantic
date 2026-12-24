package com.mogentic.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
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
	void getShirtUrlReturnsGeneratedUrlWithOkStatus() {
		Url input = url("https://example.com/page");
		Url generated = url("https://example.com/page");
		generated.setShortUrl("short-code");
		when(urlService.generateShortUrl(input)).thenReturn(generated);

		ResponseEntity<Url> response = urlController.getShirtUrl(input);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		assertSame(generated, response.getBody());
		verify(urlService).generateShortUrl(input);
	}

	@Test
	void getShirtUrlPassesNullBodyAndPropagatesServiceExceptions() {
		ResponseStatusException failure = new ResponseStatusException(HttpStatus.BAD_REQUEST);
		when(urlService.generateShortUrl(null)).thenThrow(failure);

		assertSame(failure, assertThrows(ResponseStatusException.class,
				() -> urlController.getShirtUrl(null)));
		verify(urlService).generateShortUrl(null);
	}

	private static Url url(String originalUrl) {
		Url url = new Url();
		url.setOriginalUrl(originalUrl);
		return url;
	}
}
