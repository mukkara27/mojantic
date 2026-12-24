package com.mogentic.api;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.mogentic.api.entity.Url;
import com.mogentic.api.service.UrlService;


@RestController
@RequestMapping(path="/api/v1")
public class UrlController {

	private static final Logger logger = LoggerFactory.getLogger(UrlController.class);

	@Autowired(required = true)
	private UrlService urlService;

	@GetMapping(path="/aurls/{path}", produces="application/json")
	public ResponseEntity<List<Url>> getAllUrls(@PathVariable String path) {
		logger.info("Getting URLSs");
		List<Url> urlList = urlService.findAll(path);
		return new ResponseEntity<List<Url>>(urlList, HttpStatus.OK);

	}

	@PostMapping(path="/surl", produces="application/json")
	public ResponseEntity<Url> getShirtUrl(@RequestBody Url url) {
		logger.info("Getting locations");
		Url nUrl = urlService.generateShortUrl(url);
		return new ResponseEntity<Url>(nUrl, HttpStatus.OK);
	}


}
