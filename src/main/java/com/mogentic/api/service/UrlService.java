package com.mogentic.api.service;



import java.net.URI;
import java.security.SecureRandom;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import com.mogentic.api.entity.Url;
import com.mogentic.api.entity.UrlRepository;

@Service
public class UrlService {

	private static final Logger logger = LoggerFactory.getLogger(UrlService.class);
	UrlRepository urlRepository;
	private static final String ALPHABET="0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
	private final SecureRandom random=new SecureRandom();

	public UrlService(UrlRepository urlRepository) {
		this.urlRepository=urlRepository;
	}
	public Url generateShortUrl(Url originalUrl) {
		if (originalUrl == null || originalUrl.getOriginalUrl() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "HTTP(S) URL required");
		}

		Url existingUrl = urlRepository.findUrlByOriginalUrl(originalUrl.getOriginalUrl());
		if(existingUrl != null) {
			logger.info("RETURNING EXISTING URL:" + originalUrl);
			return existingUrl;
		}
		originalUrl.setShortUrl(constructShortUrl(originalUrl.getOriginalUrl()));
		urlRepository.saveAndFlush(originalUrl);
		return originalUrl;
	}

	public List<Url> findAll(String originalUrl) {
		return urlRepository.findUrlByPath(originalUrl);
	}

	public Url findByShortUrl(String shortUrl) {
		Url url = urlRepository.findByShortUrl(shortUrl)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Short URL not found"));
		url.incrementCallCount();
		urlRepository.saveAndFlush(url);
		return url;
	}

	public long getCallCount(String shortUrl) {
		Url url = urlRepository.findByShortUrl(shortUrl)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Short URL not found"));
		return url.getCallCount();
	}

	public Url findMostUsed() {
		return urlRepository.findMostUsed()
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No short URLs found"));
	}


	protected String constructShortUrl(String originalUrl) {
		logger.info("ORIGINAL URL:" + originalUrl);
		URI uri;
		StringBuilder code=new StringBuilder();
		if (originalUrl == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"HTTP(S) URL required");
		}
		try {uri=URI.create(originalUrl);} 
		catch(IllegalArgumentException e){
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid URL");
		}

		if(uri.getHost()==null || !("https".equalsIgnoreCase(uri.getScheme()) || "http".equalsIgnoreCase(uri.getScheme())) || uri.getUserInfo()!=null || originalUrl.length()>4096)
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"HTTP(S) URL required");
		for(int i=0;i<12;i++)code.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
		logger.info("SHORT URL:" + code.toString());
		return code.toString();
	}


}
