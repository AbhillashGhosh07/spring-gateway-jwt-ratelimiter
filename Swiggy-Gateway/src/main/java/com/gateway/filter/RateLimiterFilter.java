package com.gateway.filter;

import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractGatewayFilterFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.web.server.ServerWebExchange;

import com.gateway.filter.AuthenticationFilter.Config;
import com.gateway.service.RedisTokenBucketService;

public class RateLimiterFilter extends AbstractGatewayFilterFactory<RateLimiterFilter.Config>{
	
	private final RedisTokenBucketService tokenBucketService;
	public static class Config
	{
		
	}

	public RateLimiterFilter(RedisTokenBucketService tokenBucketService) {
        super(Config.class);
        this.tokenBucketService=tokenBucketService;
    }
	
	@Override
	public GatewayFilter apply(Config config) {
		// TODO Auto-generated method stub
		return ((exchange,chain)->{
			String clientId = extractClientId(exchange); 
			boolean allowed = tokenBucketService.consumeToken(clientId);
			
			if(!allowed)
			{
				exchange.getResponse().setStatusCode(HttpStatus.TOO_MANY_REQUESTS); 
				return exchange.getResponse().setComplete();
			}
			return chain.filter(exchange);
		});
	}

	private String extractClientId(ServerWebExchange exchange) {
		return exchange.getRequest().getRemoteAddress().getAddress().getHostAddress();
	}

}
