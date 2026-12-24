package com.mogentic.api.dto;

import com.mogentic.api.entity.Url;

public record UrlResponse(Long id, String originalUrl, String shortUrl, long callCount) {

	public UrlResponse(Long id, String originalUrl, String shortUrl) {
		this(id, originalUrl, shortUrl, 0);
	}

	public static UrlResponse from(Url url) {
		return new UrlResponse(url.getId(), url.getOriginalUrl(), url.getShortUrl(), url.getCallCount());
	}
}
