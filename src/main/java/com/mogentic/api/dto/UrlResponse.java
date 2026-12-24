package com.mogentic.api.dto;

import com.mogentic.api.entity.Url;

public record UrlResponse(Long id, String originalUrl, String shortUrl) {

	public static UrlResponse from(Url url) {
		return new UrlResponse(url.getId(), url.getOriginalUrl(), url.getShortUrl());
	}
}
