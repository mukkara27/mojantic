package com.mogentic.api;

import java.net.URI;
import java.util.List;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.mogentic.api.dto.UrlResponse;
import com.mogentic.api.entity.Url;
import com.mogentic.api.service.UrlService;


@RestController
@RequestMapping(path="/api/v1")
public class UrlController {

	private static final Logger logger = LoggerFactory.getLogger(UrlController.class);

	private final UrlService urlService;

	public UrlController(UrlService urlService) {
		this.urlService = urlService;
	}

	@GetMapping(path="/aurls/{path}", produces="application/json")
	public ResponseEntity<List<Url>> getAllUrls(@PathVariable String path) {
		logger.info("Getting URLSs");
		List<Url> urlList = urlService.findAll(path);
		return new ResponseEntity<List<Url>>(urlList, HttpStatus.OK);

	}

	@PostMapping(path="/surl", consumes=MediaType.APPLICATION_JSON_VALUE, produces=MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<UrlResponse> createShortUrl(@Valid @RequestBody Url url) {
		logger.info("Getting locations");
		Url nUrl = urlService.generateShortUrl(url);
		return new ResponseEntity<>(UrlResponse.from(nUrl), HttpStatus.CREATED);
	}

	@GetMapping(path="/surl/{shortUrl}")
	public ResponseEntity<Void> redirectToOriginalUrl(@PathVariable String shortUrl) {
		Url url = urlService.findByShortUrl(shortUrl);
		return ResponseEntity.status(HttpStatus.FOUND)
				.location(URI.create(url.getOriginalUrl()))
				.build();
	}

	@GetMapping(path="/surl/{shortUrl}/metrics", produces=MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<Long> getShortUrlMetrics(@PathVariable String shortUrl) {
		return ResponseEntity.ok(urlService.getCallCount(shortUrl));
	}

	@GetMapping(path="/surl/most-used", produces=MediaType.APPLICATION_JSON_VALUE)
	public ResponseEntity<UrlResponse> getMostUsedShortUrl() {
		return ResponseEntity.ok(UrlResponse.from(urlService.findMostUsed()));
	}

}
